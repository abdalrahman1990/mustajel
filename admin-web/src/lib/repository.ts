import fs from "fs/promises";
import path from "path";
import type { RowDataPacket } from "mysql2/promise";
import { getMysqlDatabaseName, getMysqlPool, isMysqlConfigured } from "./mysql";
import { createSeedSnapshot } from "./seed";
import type {
  AccountRecord,
  AdminSessionUser,
  AdminSnapshot,
  AuditLogRecord,
  DisputeRecord,
  DisputeStatus,
  DocumentType,
  DocumentVerificationStatus,
  EscrowHoldRecord,
  OrderRecord,
  OrderStatus,
  PlatformSettings,
  ProviderDocumentRecord,
  ProviderRecord,
  ProviderReviewRecord,
  ProviderStatus,
  ServiceRecord,
} from "./types";

const LOCAL_STORE_PATH = path.join(process.cwd(), ".mostajel-admin-store.json");

async function readLocalStore(): Promise<AdminSnapshot> {
  try {
    const raw = await fs.readFile(LOCAL_STORE_PATH, "utf8");
    const parsed = JSON.parse(raw) as AdminSnapshot;
    if (parsed && Array.isArray(parsed.providers) && Array.isArray(parsed.services)) {
      const seedProviders = createSeedSnapshot().providers;
      const seedDocMap = new Map(seedProviders.map((p) => [p.id, p.documents ?? []]));
      const hydratedProviders = parsed.providers.map((p) =>
        Array.isArray(p.documents)
          ? p
          : {
              ...p,
              documents: seedDocMap.get(p.id) ?? [],
            },
      );
      return {
        ...parsed,
        providers: hydratedProviders,
        reviews: Array.isArray(parsed.reviews)
          ? parsed.reviews
          : createSeedSnapshot().reviews,
        escrowHolds: Array.isArray(parsed.escrowHolds)
          ? parsed.escrowHolds
          : createSeedSnapshot().escrowHolds,
        storageMode: "LOCAL_SCHEMA_ENGINE",
        mysqlDatabase: getMysqlDatabaseName(),
      };
    }
  } catch {
    // Seed fresh store on first access
  }
  const seeded = createSeedSnapshot();
  await writeLocalStore(seeded);
  return seeded;
}

async function writeLocalStore(snapshot: AdminSnapshot): Promise<void> {
  await fs.writeFile(LOCAL_STORE_PATH, JSON.stringify(snapshot, null, 2), "utf8");
}

function nowIso(): string {
  return new Date().toISOString();
}

export async function getAdminSnapshot(): Promise<AdminSnapshot> {
  const pool = getMysqlPool();
  if (!pool || !isMysqlConfigured()) {
    return readLocalStore();
  }

  try {
    const [providerRows] = await pool.execute<RowDataPacket[]>(
      `SELECT p.id, p.user_id, p.display_name_ar, p.display_name_en, p.provider_type,
              p.status, p.is_online, p.estimated_arrival_mins, p.rating_avg, p.review_notes,
              p.created_at, u.phone_e164, u.city,
              (SELECT COUNT(*) FROM provider_documents pd WHERE pd.provider_id = p.id) AS docs_count,
              (SELECT GROUP_CONCAT(s.slug) FROM provider_services ps JOIN services s ON s.id = ps.service_id WHERE ps.provider_id = p.id AND ps.is_enabled = 1) AS service_slugs,
              (SELECT MIN(COALESCE(ps.custom_base_price, s.base_inspection_fee)) FROM provider_services ps JOIN services s ON s.id = ps.service_id WHERE ps.provider_id = p.id AND ps.is_enabled = 1) AS base_price_sar
       FROM providers p
       JOIN users u ON u.id = p.user_id
       ORDER BY p.created_at DESC`,
    );

    const [docRows] = await pool.execute<RowDataPacket[]>(
      `SELECT id, provider_id, doc_type, file_url, verification_status,
              COALESCE(rejection_note, '') AS rejection_note, uploaded_at
       FROM provider_documents
       ORDER BY uploaded_at DESC`,
    );

    const [serviceRows] = await pool.execute<RowDataPacket[]>(
      `SELECT id, slug, name_ar, name_en, icon_key, is_active, base_inspection_fee,
              per_km_rate, commission_pct, default_eta_mins, requires_dropoff,
              requires_before_after_photos, requires_slots_and_bag, sort_order
       FROM services
       ORDER BY sort_order ASC, id ASC`,
    );

    const [accountRows] = await pool.execute<RowDataPacket[]>(
      `SELECT u.id AS user_id, u.full_name, u.phone_e164, u.email, u.city, u.is_active, u.created_at,
              COALESCE(aa.account_type, IF(u.role = 'PROVIDER', 'PROVIDER', 'CLIENT')) AS account_type,
              COALESCE(aa.can_book_orders, 1) AS can_book_orders,
              COALESCE(aa.can_accept_jobs, 0) AS can_accept_jobs,
              COALESCE(aa.provider_approval_status, 'NONE') AS provider_approval_status,
              COALESCE(aa.authorization_notes, '') AS authorization_notes
       FROM users u
       LEFT JOIN account_authorizations aa ON aa.user_id = u.id
       WHERE u.role IN ('CUSTOMER', 'PROVIDER')
       ORDER BY u.created_at DESC`,
    );

    const [orderRows] = await pool.execute<RowDataPacket[]>(
      `SELECT o.id, o.order_code, s.slug AS service_slug, s.name_ar AS service_name_ar,
              s.name_en AS service_name_en, cu.full_name AS customer_name,
              COALESCE(p.display_name_ar, 'بانتظار التعيين') AS provider_name,
              o.pickup_address_ar, o.pickup_address_en, o.status, o.promised_eta_mins,
              o.sla_late_credit_applied, o.estimated_min, o.estimated_max,
              COALESCE(o.approved_final_total, o.estimated_max) AS final_total_sar,
              o.platform_fee, o.provider_net, o.payment_method, o.payment_status, o.created_at
       FROM orders o
       JOIN services s ON s.id = o.service_id
       JOIN users cu ON cu.id = o.customer_id
       LEFT JOIN providers p ON p.id = o.provider_id
       ORDER BY o.created_at DESC
       LIMIT 100`,
    );

    const [disputeRows] = await pool.execute<RowDataPacket[]>(
      `SELECT d.id, o.order_code, u.full_name AS opened_by_name, d.reason_code,
              d.description, d.status, d.refund_amount_sar, COALESCE(d.resolution_note, '') AS resolution_note,
              d.created_at, d.resolved_at
       FROM disputes d
       JOIN orders o ON o.id = d.order_id
       JOIN users u ON u.id = d.opened_by_user_id
       ORDER BY d.created_at DESC`,
    );

    const [ratingRows] = await pool.execute<RowDataPacket[]>(
      `SELECT r.id, o.order_code, r.provider_id,
              p.display_name_ar AS provider_name_ar, p.display_name_en AS provider_name_en,
              cu.full_name AS customer_name,
              s.name_ar AS service_name_ar, s.name_en AS service_name_en,
              r.stars, COALESCE(r.comment, '') AS comment, r.created_at
       FROM ratings r
       JOIN orders o ON o.id = r.order_id
       JOIN providers p ON p.id = r.provider_id
       JOIN users cu ON cu.id = r.customer_id
       JOIN services s ON s.id = o.service_id
       ORDER BY r.created_at DESC
       LIMIT 150`,
    );

    const [settingRows] = await pool.execute<RowDataPacket[]>(
      `SELECT setting_key, setting_value_json FROM platform_settings`,
    );

    const [auditRows] = await pool.execute<RowDataPacket[]>(
      `SELECT al.id, COALESCE(u.full_name, CONCAT('User #', al.actor_user_id)) AS actor_name,
              al.actor_role, al.action, al.entity_type, al.entity_id, al.created_at
       FROM audit_logs al
       LEFT JOIN users u ON u.id = al.actor_user_id
       ORDER BY al.created_at DESC
       LIMIT 100`,
    );

    const settingsMap: Record<string, number> = {};
    for (const row of settingRows) {
      const parsed =
        typeof row.setting_value_json === "string"
          ? JSON.parse(row.setting_value_json)
          : row.setting_value_json;
      settingsMap[String(row.setting_key)] = Number(parsed?.value ?? 0);
    }

    const docsByProvider = new Map<string, ProviderDocumentRecord[]>();
    for (const d of docRows) {
      const pid = String(d.provider_id);
      const list = docsByProvider.get(pid) ?? [];
      list.push({
        id: String(d.id),
        providerId: pid,
        docType: String(d.doc_type) as DocumentType,
        fileUrl: String(d.file_url || ""),
        verificationStatus: String(d.verification_status) as DocumentVerificationStatus,
        rejectionNote: String(d.rejection_note || ""),
        uploadedAt: new Date(d.uploaded_at).toISOString(),
      });
      docsByProvider.set(pid, list);
    }

    const providers: ProviderRecord[] = providerRows.map((r) => {
      const id = String(r.id);
      const docs = docsByProvider.get(id) ?? [];
      return {
        id,
        userId: String(r.user_id),
        nameAr: String(r.display_name_ar),
        nameEn: String(r.display_name_en),
        phoneE164: String(r.phone_e164),
        providerType: r.provider_type === "COMPANY" ? "COMPANY" : "INDIVIDUAL",
        city: String(r.city || "Riyadh"),
        serviceSlugs: String(r.service_slugs || "")
          .split(",")
          .filter(Boolean),
        basePriceSar: Number(r.base_price_sar || 85),
        estimatedArrivalMins: Number(r.estimated_arrival_mins || 15),
        status: r.status as ProviderStatus,
        isOnline: Boolean(r.is_online),
        docsCount: docs.length || Number(r.docs_count || 0),
        documents: docs,
        ratingAvg: Number(r.rating_avg || 5),
        reviewNotes: String(r.review_notes || ""),
        createdAt: new Date(r.created_at).toISOString(),
      };
    });

    const services: ServiceRecord[] = serviceRows.map((r) => ({
      id: String(r.id),
      slug: String(r.slug),
      nameAr: String(r.name_ar),
      nameEn: String(r.name_en),
      iconKey: String(r.icon_key),
      isActive: Boolean(r.is_active),
      baseInspectionFee: Number(r.base_inspection_fee),
      perKmRate: Number(r.per_km_rate),
      commissionPct: Number(r.commission_pct),
      defaultEtaMins: Number(r.default_eta_mins),
      requiresDropoff: Boolean(r.requires_dropoff),
      requiresBeforeAfterPhotos: Boolean(r.requires_before_after_photos),
      requiresSlotsAndBag: Boolean(r.requires_slots_and_bag),
      sortOrder: Number(r.sort_order),
    }));

    const accounts: AccountRecord[] = accountRows.map((r) => ({
      userId: String(r.user_id),
      accountType: r.account_type === "PROVIDER" ? "PROVIDER" : "CLIENT",
      fullName: String(r.full_name),
      phoneE164: String(r.phone_e164),
      email: String(r.email || ""),
      city: String(r.city || "Riyadh"),
      isActive: Boolean(r.is_active),
      canBookOrders: Boolean(r.can_book_orders),
      canAcceptJobs: Boolean(r.can_accept_jobs),
      providerApprovalStatus: String(r.provider_approval_status || "NONE"),
      authorizationNotes: String(r.authorization_notes || ""),
      createdAt: new Date(r.created_at).toISOString(),
    }));

    const orders: OrderRecord[] = orderRows.map((r) => ({
      id: String(r.id),
      orderCode: String(r.order_code),
      serviceSlug: String(r.service_slug),
      serviceNameAr: String(r.service_name_ar),
      serviceNameEn: String(r.service_name_en),
      customerName: String(r.customer_name),
      providerName: String(r.provider_name),
      addressAr: String(r.pickup_address_ar),
      addressEn: String(r.pickup_address_en),
      status: r.status as OrderStatus,
      promisedEtaMins: Number(r.promised_eta_mins),
      slaLateCreditApplied: Boolean(r.sla_late_credit_applied),
      estimatedRangeSar: `${Number(r.estimated_min)} - ${Number(r.estimated_max)} SAR`,
      finalTotalSar: Number(r.final_total_sar || 0),
      platformFeeSar: Number(r.platform_fee || 0),
      providerNetSar: Number(r.provider_net || 0),
      paymentMethod: r.payment_method,
      paymentStatus: r.payment_status,
      createdAt: new Date(r.created_at).toISOString(),
    }));

    const disputes: DisputeRecord[] = disputeRows.map((r) => ({
      id: String(r.id),
      orderCode: String(r.order_code),
      openedByName: String(r.opened_by_name),
      reasonCode: String(r.reason_code),
      description: String(r.description),
      status: r.status as DisputeStatus,
      refundAmountSar: Number(r.refund_amount_sar || 0),
      resolutionNote: String(r.resolution_note || ""),
      createdAt: new Date(r.created_at).toISOString(),
      resolvedAt: r.resolved_at ? new Date(r.resolved_at).toISOString() : null,
    }));

    const auditLogs: AuditLogRecord[] = auditRows.map((r) => ({
      id: String(r.id),
      actorName: String(r.actor_name),
      actorRole: String(r.actor_role),
      actionAr: String(r.action),
      actionEn: String(r.action),
      entityType: String(r.entity_type),
      entityId: String(r.entity_id),
      createdAt: new Date(r.created_at).toISOString(),
    }));

    const reviews: ProviderReviewRecord[] = ratingRows.map((r) => ({
      id: String(r.id),
      orderCode: String(r.order_code),
      providerId: String(r.provider_id),
      providerNameAr: String(r.provider_name_ar),
      providerNameEn: String(r.provider_name_en),
      customerName: String(r.customer_name),
      serviceNameAr: String(r.service_name_ar),
      serviceNameEn: String(r.service_name_en),
      stars: Number(r.stars || 5),
      tags: [],
      comment: String(r.comment || ""),
      isVerifiedBooking: true,
      createdAt: new Date(r.created_at).toISOString(),
    }));

    let escrowHolds: EscrowHoldRecord[] = [];
    try {
      const [escrowRows] = await pool.execute<RowDataPacket[]>(
        `SELECT id, order_code, service_name_ar, service_name_en, provider_name,
                amount_sar, platform_fee_sar, provider_net_sar, payment_method,
                gateway_ref, status, created_at, settled_at
         FROM escrow_holds
         ORDER BY updated_at DESC
         LIMIT 150`,
      );
      escrowHolds = escrowRows.map((r) => ({
        id: String(r.id),
        orderCode: String(r.order_code),
        serviceNameAr: String(r.service_name_ar),
        serviceNameEn: String(r.service_name_en),
        providerName: String(r.provider_name),
        amountSar: Number(r.amount_sar || 0),
        platformFeeSar: Number(r.platform_fee_sar || 0),
        providerNetSar: Number(r.provider_net_sar || 0),
        paymentMethod: r.payment_method,
        gatewayRef: String(r.gateway_ref || ""),
        status: r.status,
        createdAt: new Date(r.created_at).toISOString(),
        settledAt: r.settled_at ? new Date(r.settled_at).toISOString() : null,
      }));
    } catch {
      escrowHolds = [];
    }

    return {
      storageMode: "MYSQL_LIVE",
      mysqlDatabase: getMysqlDatabaseName(),
      providers,
      services,
      accounts,
      orders,
      disputes,
      reviews,
      escrowHolds,
      settings: {
        defaultCommissionPct: settingsMap.default_commission_pct ?? 15,
        slaLateCreditPct: settingsMap.sla_late_credit_pct ?? 10,
        dispatchWaveSeconds: settingsMap.dispatch_wave_seconds ?? 60,
        vatPct: settingsMap.vat_pct ?? 15,
      },
      auditLogs,
    };
  } catch (err) {
    console.warn("[Mosta'jel Admin] MySQL query fallback to Local Schema Store:", err);
    return readLocalStore();
  }
}

export async function decideProvider(
  actor: AdminSessionUser,
  providerId: string,
  decision: "APPROVE" | "REJECT" | "NEEDS_INFO" | "SUSPEND",
  notes: string,
): Promise<ProviderRecord | null> {
  const nextStatus: ProviderStatus =
    decision === "APPROVE"
      ? "APPROVED"
      : decision === "NEEDS_INFO"
        ? "NEEDS_INFO"
        : decision === "SUSPEND"
          ? "SUSPENDED"
          : "REJECTED";
  const canAcceptJobs = nextStatus === "APPROVED";

  const pool = getMysqlPool();
  if (pool && isMysqlConfigured()) {
    await pool.execute(
      `UPDATE providers SET status = ?, review_notes = ?, is_online = IF(? = 'APPROVED', is_online, 0),
              approved_at = IF(? = 'APPROVED', CURRENT_TIMESTAMP(3), approved_at)
       WHERE id = ?`,
      [nextStatus, notes, nextStatus, nextStatus, providerId],
    );
    await pool.execute(
      `UPDATE account_authorizations aa
       JOIN providers p ON p.user_id = aa.user_id
       SET aa.provider_approval_status = ?, aa.can_accept_jobs = ?, aa.authorization_notes = ?, aa.authorized_at = CURRENT_TIMESTAMP(3)
       WHERE p.id = ?`,
      [nextStatus, canAcceptJobs ? 1 : 0, notes, providerId],
    );
    await pool.execute(
      `INSERT INTO audit_logs (actor_user_id, actor_role, action, entity_type, entity_id, after_json)
       VALUES (?, ?, ?, 'PROVIDER', ?, ?)`,
      [1, actor.rbacRole, `Provider ${decision}: ${notes}`, providerId, JSON.stringify({ status: nextStatus, canAcceptJobs })],
    );
    const snap = await getAdminSnapshot();
    return snap.providers.find((p) => p.id === providerId) || null;
  }

  const store = await readLocalStore();
  const idx = store.providers.findIndex((p) => p.id === providerId);
  if (idx === -1) return null;
  const target = store.providers[idx];
  const updated: ProviderRecord = {
    ...target,
    status: nextStatus,
    isOnline: nextStatus === "APPROVED" ? target.isOnline : false,
    reviewNotes: notes || target.reviewNotes,
  };
  store.providers[idx] = updated;
  store.accounts = store.accounts.map((acc) =>
    acc.userId === target.userId
      ? {
          ...acc,
          canAcceptJobs,
          providerApprovalStatus: nextStatus,
          authorizationNotes: notes || acc.authorizationNotes,
        }
      : acc,
  );
  store.auditLogs.unshift({
    id: `aud_${Date.now()}`,
    actorName: actor.fullName,
    actorRole: actor.rbacRole,
    actionAr: `تحديث حالة المزود (${updated.nameAr}) إلى ${nextStatus}: ${notes}`,
    actionEn: `Updated provider (${updated.nameEn}) to ${nextStatus}: ${notes}`,
    entityType: "PROVIDER",
    entityId: providerId,
    createdAt: nowIso(),
  });
  await writeLocalStore(store);
  return updated;
}

export async function reviewProviderDocument(
  actor: AdminSessionUser,
  providerId: string,
  documentId: string,
  verificationStatus: DocumentVerificationStatus,
  rejectionNote: string,
): Promise<ProviderDocumentRecord | null> {
  const cleanNote = verificationStatus === "REJECTED" ? rejectionNote.trim() : "";

  const pool = getMysqlPool();
  if (pool && isMysqlConfigured()) {
    const [result] = await pool.execute(
      `UPDATE provider_documents
       SET verification_status = ?, rejection_note = ?
       WHERE id = ? AND provider_id = ?`,
      [verificationStatus, cleanNote || null, documentId, providerId],
    );
    const affected = (result as { affectedRows?: number }).affectedRows ?? 0;
    if (affected === 0) return null;

    if (verificationStatus === "REJECTED") {
      await pool.execute(
        `UPDATE providers
         SET status = 'NEEDS_INFO', review_notes = ?
         WHERE id = ? AND status IN ('UNDER_REVIEW', 'DRAFT')`,
        [`Document #${documentId} rejected: ${cleanNote}`, providerId],
      );
    }

    await pool.execute(
      `INSERT INTO audit_logs (actor_user_id, actor_role, action, entity_type, entity_id, after_json)
       VALUES (?, ?, ?, 'PROVIDER_DOCUMENT', ?, ?)`,
      [
        1,
        actor.rbacRole,
        `Document ${documentId} -> ${verificationStatus}${cleanNote ? `: ${cleanNote}` : ""}`,
        documentId,
        JSON.stringify({ providerId, verificationStatus, rejectionNote: cleanNote }),
      ],
    );

    const snap = await getAdminSnapshot();
    const prov = snap.providers.find((p) => p.id === providerId);
    return prov?.documents?.find((d) => d.id === documentId) ?? null;
  }

  const store = await readLocalStore();
  const pIdx = store.providers.findIndex((p) => p.id === providerId);
  if (pIdx === -1) return null;
  const prov = store.providers[pIdx];
  const docs = [...(prov.documents ?? [])];
  const dIdx = docs.findIndex((d) => d.id === documentId);
  if (dIdx === -1) return null;

  const updatedDoc: ProviderDocumentRecord = {
    ...docs[dIdx],
    verificationStatus,
    rejectionNote: cleanNote,
  };
  docs[dIdx] = updatedDoc;

  const nextProvider: ProviderRecord = {
    ...prov,
    documents: docs,
    docsCount: docs.length,
    status:
      verificationStatus === "REJECTED" &&
      (prov.status === "UNDER_REVIEW" || prov.status === "DRAFT")
        ? "NEEDS_INFO"
        : prov.status,
    reviewNotes:
      verificationStatus === "REJECTED" && cleanNote
        ? `Document ${updatedDoc.docType} rejected: ${cleanNote}`
        : prov.reviewNotes,
  };
  store.providers[pIdx] = nextProvider;

  store.auditLogs.unshift({
    id: `aud_${Date.now()}`,
    actorName: actor.fullName,
    actorRole: actor.rbacRole,
    actionAr: `مراجعة مستند (${updatedDoc.docType}) للمزود (${prov.nameAr}) → ${verificationStatus}${cleanNote ? `: ${cleanNote}` : ""}`,
    actionEn: `Reviewed document (${updatedDoc.docType}) for ${prov.nameEn} → ${verificationStatus}${cleanNote ? `: ${cleanNote}` : ""}`,
    entityType: "PROVIDER_DOCUMENT",
    entityId: documentId,
    createdAt: nowIso(),
  });
  await writeLocalStore(store);
  return updatedDoc;
}

export async function verifyAllProviderDocuments(
  actor: AdminSessionUser,
  providerId: string,
): Promise<number> {
  const pool = getMysqlPool();
  if (pool && isMysqlConfigured()) {
    const [result] = await pool.execute(
      `UPDATE provider_documents
       SET verification_status = 'VERIFIED', rejection_note = NULL
       WHERE provider_id = ? AND verification_status != 'VERIFIED'`,
      [providerId],
    );
    const affected = (result as { affectedRows?: number }).affectedRows ?? 0;
    if (affected > 0) {
      await pool.execute(
        `INSERT INTO audit_logs (actor_user_id, actor_role, action, entity_type, entity_id, after_json)
         VALUES (?, ?, ?, 'PROVIDER', ?, ?)`,
        [
          1,
          actor.rbacRole,
          `Bulk verified ${affected} document(s)`,
          providerId,
          JSON.stringify({ verifiedCount: affected }),
        ],
      );
    }
    return affected;
  }

  const store = await readLocalStore();
  const pIdx = store.providers.findIndex((p) => p.id === providerId);
  if (pIdx === -1) return 0;
  const prov = store.providers[pIdx];
  let count = 0;
  const docs = (prov.documents ?? []).map((doc) => {
    if (doc.verificationStatus !== "VERIFIED") {
      count += 1;
      return { ...doc, verificationStatus: "VERIFIED" as const, rejectionNote: "" };
    }
    return doc;
  });

  if (count > 0) {
    store.providers[pIdx] = { ...prov, documents: docs, docsCount: docs.length };
    store.auditLogs.unshift({
      id: `aud_${Date.now()}`,
      actorName: actor.fullName,
      actorRole: actor.rbacRole,
      actionAr: `اعتماد جميع مستندات المزود (${prov.nameAr}) — ${count} مستندات`,
      actionEn: `Bulk verified ${count} document(s) for ${prov.nameEn}`,
      entityType: "PROVIDER",
      entityId: providerId,
      createdAt: nowIso(),
    });
    await writeLocalStore(store);
  }
  return count;
}

export async function toggleAccountAuthorization(
  actor: AdminSessionUser,
  userId: string,
  patch: { canBookOrders?: boolean; canAcceptJobs?: boolean; isActive?: boolean; notes?: string },
): Promise<AccountRecord | null> {
  const pool = getMysqlPool();
  if (pool && isMysqlConfigured()) {
    if (typeof patch.isActive === "boolean") {
      await pool.execute(`UPDATE users SET is_active = ? WHERE id = ?`, [patch.isActive ? 1 : 0, userId]);
    }
    await pool.execute(
      `INSERT INTO account_authorizations (user_id, account_type, can_book_orders, can_accept_jobs, authorization_notes)
       VALUES (?, 'CLIENT', ?, ?, ?)
       ON DUPLICATE KEY UPDATE
         can_book_orders = COALESCE(?, can_book_orders),
         can_accept_jobs = COALESCE(?, can_accept_jobs),
         authorization_notes = COALESCE(?, authorization_notes)`,
      [
        userId,
        patch.canBookOrders ?? true ? 1 : 0,
        patch.canAcceptJobs ?? false ? 1 : 0,
        patch.notes ?? "",
        typeof patch.canBookOrders === "boolean" ? (patch.canBookOrders ? 1 : 0) : null,
        typeof patch.canAcceptJobs === "boolean" ? (patch.canAcceptJobs ? 1 : 0) : null,
        patch.notes ?? null,
      ],
    );
    await pool.execute(
      `INSERT INTO audit_logs (actor_user_id, actor_role, action, entity_type, entity_id, after_json)
       VALUES (?, ?, ?, 'ACCOUNT_AUTH', ?, ?)`,
      [1, actor.rbacRole, `Updated account permissions`, userId, JSON.stringify(patch)],
    );
    const snap = await getAdminSnapshot();
    return snap.accounts.find((a) => a.userId === userId) || null;
  }

  const store = await readLocalStore();
  const idx = store.accounts.findIndex((a) => a.userId === userId);
  if (idx === -1) return null;
  const current = store.accounts[idx];
  const updated: AccountRecord = {
    ...current,
    isActive: patch.isActive ?? current.isActive,
    canBookOrders: patch.canBookOrders ?? current.canBookOrders,
    canAcceptJobs: patch.canAcceptJobs ?? current.canAcceptJobs,
    authorizationNotes: patch.notes ?? current.authorizationNotes,
  };
  store.accounts[idx] = updated;
  store.auditLogs.unshift({
    id: `aud_${Date.now()}`,
    actorName: actor.fullName,
    actorRole: actor.rbacRole,
    actionAr: `تعديل صلاحيات حساب (${updated.fullName}) — حجز: ${updated.canBookOrders ? "نعم" : "لا"} • استقبال طلبات: ${updated.canAcceptJobs ? "نعم" : "لا"}`,
    actionEn: `Updated account (${updated.fullName}) — book: ${updated.canBookOrders}, dispatch: ${updated.canAcceptJobs}`,
    entityType: "ACCOUNT_AUTH",
    entityId: userId,
    createdAt: nowIso(),
  });
  await writeLocalStore(store);
  return updated;
}

export async function createOrUpdateService(
  actor: AdminSessionUser,
  input: Omit<ServiceRecord, "id" | "sortOrder">,
): Promise<ServiceRecord> {
  const cleanSlug = input.slug.trim().toLowerCase().replace(/[^a-z0-9_-]/g, "");
  const pool = getMysqlPool();
  if (pool && isMysqlConfigured()) {
    await pool.execute(
      `INSERT INTO services (slug, name_ar, name_en, icon_key, is_active, base_inspection_fee, per_km_rate, commission_pct, default_eta_mins, requires_dropoff, requires_before_after_photos, requires_slots_and_bag)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
       ON DUPLICATE KEY UPDATE
         name_ar = VALUES(name_ar),
         name_en = VALUES(name_en),
         is_active = VALUES(is_active),
         base_inspection_fee = VALUES(base_inspection_fee),
         per_km_rate = VALUES(per_km_rate),
         commission_pct = VALUES(commission_pct),
         default_eta_mins = VALUES(default_eta_mins)`,
      [
        cleanSlug,
        input.nameAr,
        input.nameEn,
        input.iconKey || "maintenance",
        input.isActive ? 1 : 0,
        input.baseInspectionFee,
        input.perKmRate,
        input.commissionPct,
        input.defaultEtaMins,
        input.requiresDropoff ? 1 : 0,
        input.requiresBeforeAfterPhotos ? 1 : 0,
        input.requiresSlotsAndBag ? 1 : 0,
      ],
    );
    await pool.execute(
      `INSERT INTO audit_logs (actor_user_id, actor_role, action, entity_type, entity_id)
       VALUES (?, ?, ?, 'SERVICE', ?)`,
      [1, actor.rbacRole, `Created/Updated service ${cleanSlug}`, cleanSlug],
    );
    const snap = await getAdminSnapshot();
    return snap.services.find((s) => s.slug === cleanSlug)!;
  }

  const store = await readLocalStore();
  const existingIdx = store.services.findIndex((s) => s.slug === cleanSlug);
  const record: ServiceRecord = {
    ...input,
    id: existingIdx >= 0 ? store.services[existingIdx].id : `svc_${Date.now()}`,
    slug: cleanSlug,
    sortOrder: existingIdx >= 0 ? store.services[existingIdx].sortOrder : store.services.length + 1,
  };
  if (existingIdx >= 0) {
    store.services[existingIdx] = record;
  } else {
    store.services.push(record);
  }
  store.auditLogs.unshift({
    id: `aud_${Date.now()}`,
    actorName: actor.fullName,
    actorRole: actor.rbacRole,
    actionAr: `حفظ إعدادات خدمة (${record.nameAr}) — رسوم الفحص ${record.baseInspectionFee} ر.س`,
    actionEn: `Saved service (${record.nameEn}) — Base fee ${record.baseInspectionFee} SAR`,
    entityType: "SERVICE",
    entityId: cleanSlug,
    createdAt: nowIso(),
  });
  await writeLocalStore(store);
  return record;
}

export async function patchServiceBySlug(
  actor: AdminSessionUser,
  slug: string,
  patch: Partial<Pick<ServiceRecord, "isActive" | "baseInspectionFee" | "perKmRate" | "commissionPct" | "defaultEtaMins">>,
): Promise<ServiceRecord | null> {
  const pool = getMysqlPool();
  if (pool && isMysqlConfigured()) {
    await pool.execute(
      `UPDATE services
       SET is_active = COALESCE(?, is_active),
           base_inspection_fee = COALESCE(?, base_inspection_fee),
           per_km_rate = COALESCE(?, per_km_rate),
           commission_pct = COALESCE(?, commission_pct),
           default_eta_mins = COALESCE(?, default_eta_mins)
       WHERE slug = ?`,
      [
        typeof patch.isActive === "boolean" ? (patch.isActive ? 1 : 0) : null,
        patch.baseInspectionFee ?? null,
        patch.perKmRate ?? null,
        patch.commissionPct ?? null,
        patch.defaultEtaMins ?? null,
        slug,
      ],
    );
    await pool.execute(
      `INSERT INTO audit_logs (actor_user_id, actor_role, action, entity_type, entity_id, after_json)
       VALUES (?, ?, ?, 'SERVICE', ?, ?)`,
      [1, actor.rbacRole, `Updated service ${slug}`, slug, JSON.stringify(patch)],
    );
    const snap = await getAdminSnapshot();
    return snap.services.find((s) => s.slug === slug) || null;
  }

  const store = await readLocalStore();
  const idx = store.services.findIndex((s) => s.slug === slug);
  if (idx === -1) return null;
  const updated: ServiceRecord = { ...store.services[idx], ...patch };
  store.services[idx] = updated;
  store.auditLogs.unshift({
    id: `aud_${Date.now()}`,
    actorName: actor.fullName,
    actorRole: actor.rbacRole,
    actionAr: `تحديث خدمة (${updated.nameAr}) — ${updated.isActive ? "مفعلة" : "قريباً"}`,
    actionEn: `Updated service (${updated.nameEn}) — ${updated.isActive ? "Active" : "Coming Soon"}`,
    entityType: "SERVICE",
    entityId: slug,
    createdAt: nowIso(),
  });
  await writeLocalStore(store);
  return updated;
}

export async function updateOrderStatus(
  actor: AdminSessionUser,
  orderCode: string,
  status: OrderStatus,
): Promise<OrderRecord | null> {
  const pool = getMysqlPool();
  if (pool && isMysqlConfigured()) {
    await pool.execute(`UPDATE orders SET status = ? WHERE order_code = ?`, [status, orderCode]);
    await pool.execute(
      `INSERT INTO audit_logs (actor_user_id, actor_role, action, entity_type, entity_id)
       VALUES (?, ?, ?, 'ORDER', ?)`,
      [1, actor.rbacRole, `Order ${orderCode} status -> ${status}`, orderCode],
    );
    const snap = await getAdminSnapshot();
    return snap.orders.find((o) => o.orderCode === orderCode) || null;
  }

  const store = await readLocalStore();
  const idx = store.orders.findIndex((o) => o.orderCode === orderCode);
  if (idx === -1) return null;
  const updated: OrderRecord = { ...store.orders[idx], status };
  store.orders[idx] = updated;
  store.auditLogs.unshift({
    id: `aud_${Date.now()}`,
    actorName: actor.fullName,
    actorRole: actor.rbacRole,
    actionAr: `تغيير حالة الطلب ${orderCode} إلى ${status}`,
    actionEn: `Changed order ${orderCode} status to ${status}`,
    entityType: "ORDER",
    entityId: orderCode,
    createdAt: nowIso(),
  });
  await writeLocalStore(store);
  return updated;
}

export async function resolveDispute(
  actor: AdminSessionUser,
  disputeId: string,
  refundAmountSar: number,
  resolutionNote: string,
): Promise<DisputeRecord | null> {
  const nextStatus: DisputeStatus = refundAmountSar > 0 ? "RESOLVED_REFUND" : "RESOLVED_NO_REFUND";
  const pool = getMysqlPool();
  if (pool && isMysqlConfigured()) {
    await pool.execute(
      `UPDATE disputes SET status = ?, refund_amount_sar = ?, resolution_note = ?, resolved_at = CURRENT_TIMESTAMP(3) WHERE id = ?`,
      [nextStatus, refundAmountSar, resolutionNote, disputeId],
    );
    await pool.execute(
      `INSERT INTO audit_logs (actor_user_id, actor_role, action, entity_type, entity_id, after_json)
       VALUES (?, ?, ?, 'DISPUTE', ?, ?)`,
      [1, actor.rbacRole, `Resolved dispute ${disputeId}: refund ${refundAmountSar} SAR`, disputeId, JSON.stringify({ nextStatus, refundAmountSar })],
    );
    const snap = await getAdminSnapshot();
    return snap.disputes.find((d) => d.id === disputeId) || null;
  }

  const store = await readLocalStore();
  const idx = store.disputes.findIndex((d) => d.id === disputeId);
  if (idx === -1) return null;
  const updated: DisputeRecord = {
    ...store.disputes[idx],
    status: nextStatus,
    refundAmountSar,
    resolutionNote,
    resolvedAt: nowIso(),
  };
  store.disputes[idx] = updated;
  store.auditLogs.unshift({
    id: `aud_${Date.now()}`,
    actorName: actor.fullName,
    actorRole: actor.rbacRole,
    actionAr: `إغلاق نزاع الطلب ${updated.orderCode} — تعويض ${refundAmountSar} ر.س`,
    actionEn: `Resolved dispute for ${updated.orderCode} — Refund ${refundAmountSar} SAR`,
    entityType: "DISPUTE",
    entityId: disputeId,
    createdAt: nowIso(),
  });
  await writeLocalStore(store);
  return updated;
}

export async function updatePlatformSettings(
  actor: AdminSessionUser,
  nextSettings: PlatformSettings,
): Promise<PlatformSettings> {
  const pool = getMysqlPool();
  if (pool && isMysqlConfigured()) {
    const entries: Array<[string, number]> = [
      ["default_commission_pct", nextSettings.defaultCommissionPct],
      ["sla_late_credit_pct", nextSettings.slaLateCreditPct],
      ["dispatch_wave_seconds", nextSettings.dispatchWaveSeconds],
      ["vat_pct", nextSettings.vatPct],
    ];
    for (const [key, val] of entries) {
      await pool.execute(
        `INSERT INTO platform_settings (setting_key, setting_value_json)
         VALUES (?, JSON_OBJECT('value', ?))
         ON DUPLICATE KEY UPDATE setting_value_json = JSON_OBJECT('value', ?)`,
        [key, val, val],
      );
    }
    await pool.execute(
      `INSERT INTO audit_logs (actor_user_id, actor_role, action, entity_type, entity_id, after_json)
       VALUES (?, ?, 'Updated platform settings', 'SETTINGS', 'global', ?)`,
      [1, actor.rbacRole, JSON.stringify(nextSettings)],
    );
    return nextSettings;
  }

  const store = await readLocalStore();
  store.settings = nextSettings;
  store.auditLogs.unshift({
    id: `aud_${Date.now()}`,
    actorName: actor.fullName,
    actorRole: actor.rbacRole,
    actionAr: `تحديث إعدادات المنصة: عمولة ${nextSettings.defaultCommissionPct}% • تعويض التأخير ${nextSettings.slaLateCreditPct}%`,
    actionEn: `Updated platform settings: Commission ${nextSettings.defaultCommissionPct}% • Late SLA ${nextSettings.slaLateCreditPct}%`,
    entityType: "SETTINGS",
    entityId: "global",
    createdAt: nowIso(),
  });
  await writeLocalStore(store);
  return store.settings;
}

export async function settleEscrowHold(
  actor: AdminSessionUser,
  orderCode: string,
  action: "RELEASE" | "REFUND",
): Promise<EscrowHoldRecord | null> {
  const nextStatus = action === "RELEASE" ? "RELEASED" : "REFUNDED";
  const pool = getMysqlPool();
  if (pool && isMysqlConfigured()) {
    const [result] = await pool.execute(
      `UPDATE escrow_holds
       SET status = ?, settled_at = CURRENT_TIMESTAMP(3)
       WHERE order_code = ? AND status = 'HELD'`,
      [nextStatus, orderCode],
    );
    const affected = (result as { affectedRows?: number }).affectedRows ?? 0;
    if (affected === 0) return null;
    await pool.execute(
      `INSERT INTO audit_logs (actor_user_id, actor_role, action, entity_type, entity_id, after_json)
       VALUES (?, ?, ?, 'ESCROW_HOLD', ?, ?)`,
      [1, actor.rbacRole, `Escrow ${orderCode} -> ${nextStatus}`, orderCode, JSON.stringify({ status: nextStatus })],
    );
    const snap = await getAdminSnapshot();
    return snap.escrowHolds.find((h) => h.orderCode === orderCode) || null;
  }

  const store = await readLocalStore();
  const idx = store.escrowHolds.findIndex((h) => h.orderCode === orderCode);
  if (idx === -1 || store.escrowHolds[idx].status !== "HELD") return null;
  const updated: EscrowHoldRecord = {
    ...store.escrowHolds[idx],
    status: nextStatus,
    settledAt: nowIso(),
  };
  store.escrowHolds[idx] = updated;
  store.auditLogs.unshift({
    id: `aud_${Date.now()}`,
    actorName: actor.fullName,
    actorRole: actor.rbacRole,
    actionAr:
      action === "RELEASE"
        ? `إفراج ضمان مالي للطلب #${orderCode} (${updated.providerNetSar} ر.س صافي)`
        : `استرداد ضمان مالي للطلب #${orderCode} (${updated.amountSar} ر.س)`,
    actionEn:
      action === "RELEASE"
        ? `Released escrow hold #${orderCode} (${updated.providerNetSar} SAR net)`
        : `Refunded escrow hold #${orderCode} (${updated.amountSar} SAR)`,
    entityType: "ESCROW_HOLD",
    entityId: orderCode,
    createdAt: nowIso(),
  });
  await writeLocalStore(store);
  return updated;
}

