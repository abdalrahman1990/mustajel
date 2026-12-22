import { NextRequest, NextResponse } from "next/server";
import { requireAdminSession } from "@/lib/auth";
import { createOrUpdateService, getAdminSnapshot } from "@/lib/repository";

export async function GET() {
  const auth = await requireAdminSession();
  if ("error" in auth) {
    return NextResponse.json({ error: auth.error }, { status: auth.status });
  }
  const snap = await getAdminSnapshot();
  return NextResponse.json({ services: snap.services });
}

export async function POST(req: NextRequest) {
  const auth = await requireAdminSession("services:write");
  if ("error" in auth) {
    return NextResponse.json({ error: auth.error }, { status: auth.status });
  }
  const body = await req.json();
  const slug = String(body?.slug || "").trim();
  const nameAr = String(body?.nameAr || "").trim();
  const nameEn = String(body?.nameEn || "").trim();
  if (!slug || !nameAr || !nameEn) {
    return NextResponse.json({ error: "slug, nameAr, and nameEn are required" }, { status: 400 });
  }

  const service = await createOrUpdateService(auth.user, {
    slug,
    nameAr,
    nameEn,
    iconKey: String(body?.iconKey || "maintenance"),
    isActive: Boolean(body?.isActive ?? true),
    baseInspectionFee: Math.max(0, Number(body?.baseInspectionFee ?? 85)),
    perKmRate: Math.max(0, Number(body?.perKmRate ?? 0)),
    commissionPct: Math.min(50, Math.max(0, Number(body?.commissionPct ?? 15))),
    defaultEtaMins: Math.max(5, Number(body?.defaultEtaMins ?? 15)),
    requiresDropoff: Boolean(body?.requiresDropoff ?? false),
    requiresBeforeAfterPhotos: Boolean(body?.requiresBeforeAfterPhotos ?? false),
    requiresSlotsAndBag: Boolean(body?.requiresSlotsAndBag ?? false),
  });
  return NextResponse.json({ service }, { status: 201 });
}
