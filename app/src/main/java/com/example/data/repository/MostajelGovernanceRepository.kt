package com.example.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.example.data.local.AccountType
import com.example.data.local.AuditLogEntity
import com.example.data.local.EscrowHoldEntity
import com.example.data.local.MostajelDatabase
import com.example.data.local.OrderRatingEntity
import com.example.data.local.PlatformSettingsEntity
import com.example.data.local.ProviderApplicationEntity
import com.example.data.local.ServiceCategoryEntity
import com.example.data.local.UserAccountEntity
import com.example.data.local.UserAccountUi
import com.example.data.local.WalletAccountEntity
import com.example.data.local.WalletTxEntity
import com.example.data.remote.AdminDisputeResolveDto
import com.example.data.remote.AdminProviderDecisionDto
import com.example.data.remote.AdminServiceCreateDto
import com.example.data.remote.ApiClientFactory
import com.example.data.remote.ClientRegisterDto
import com.example.data.remote.EscrowHoldRequestDto
import com.example.data.remote.MostajelApiService
import com.example.data.remote.OrderRatingSubmitDto
import com.example.data.remote.PaymentGatewayManager
import com.example.data.remote.PaymentGatewayMethod
import com.example.data.remote.PaymentGatewayValidator
import com.example.data.remote.PlatformSettingsUpdateDto
import com.example.data.remote.ProviderRegisterDto
import com.example.ui.model.AuditLogUi
import com.example.ui.model.DisputeUi
import com.example.ui.model.EscrowHoldUi
import com.example.ui.model.OrderRatingUi
import com.example.ui.model.ProviderApplicationUi
import com.example.ui.model.ProviderStatus
import com.example.ui.model.ServiceCategoryUi
import com.example.ui.model.WalletTxUi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class AdminRbacRole(
  val titleAr: String,
  val titleEn: String,
  val canApproveProviders: Boolean,
  val canManageCatalog: Boolean,
  val canResolveDisputes: Boolean,
  val canUpdateSettings: Boolean,
  val canManageRoles: Boolean,
) {
  SUPER_ADMIN(
    titleAr = "مدير عام (Super Admin)",
    titleEn = "Super Admin",
    canApproveProviders = true,
    canManageCatalog = true,
    canResolveDisputes = true,
    canUpdateSettings = true,
    canManageRoles = true,
  ),
  OPS_REVIEWER(
    titleAr = "مراجع العمليات (Ops)",
    titleEn = "Ops Reviewer",
    canApproveProviders = true,
    canManageCatalog = true,
    canResolveDisputes = true,
    canUpdateSettings = false,
    canManageRoles = false,
  ),
  FINANCE(
    titleAr = "المالية والتسويات (Finance)",
    titleEn = "Finance",
    canApproveProviders = false,
    canManageCatalog = false,
    canResolveDisputes = true,
    canUpdateSettings = true,
    canManageRoles = false,
  ),
  SUPPORT(
    titleAr = "خدمة العملاء (Support)",
    titleEn = "Support",
    canApproveProviders = false,
    canManageCatalog = false,
    canResolveDisputes = false,
    canUpdateSettings = false,
    canManageRoles = false,
  ),
}

data class GovernanceActionResult(
  val success: Boolean,
  val messageAr: String,
  val messageEn: String,
  val syncedRemotely: Boolean = false,
  val account: UserAccountUi? = null,
)

class AuthTokenHolder {
  @Volatile
  var bearerToken: String? = null
}

class MostajelGovernanceRepository(
  private val db: MostajelDatabase,
  private val tokenHolder: AuthTokenHolder = AuthTokenHolder(),
  private val api: MostajelApiService? = ApiClientFactory.createServiceOrNull { tokenHolder.bearerToken },
) {
  private var inMemoryBearerToken: String?
    get() = tokenHolder.bearerToken
    set(value) {
      tokenHolder.bearerToken = value
    }

  val servicesFlow: Flow<List<ServiceCategoryUi>> =
    db.serviceDao().observeAll().map { list -> list.map { it.toUi() } }

  val providersFlow: Flow<List<ProviderApplicationUi>> =
    db.providerDao().observeAll().map { list -> list.map { it.toUi() } }

  val disputesFlow: Flow<List<DisputeUi>> =
    db.disputeDao().observeAll().map { list -> list.map { it.toUi() } }

  val auditLogsFlow: Flow<List<AuditLogUi>> =
    db.auditLogDao().observeAll().map { list -> list.map { it.toUi() } }

  val platformSettingsFlow: Flow<PlatformSettingsEntity?> =
    db.platformSettingsDao().observe()

  private val paymentGateway = PaymentGatewayManager(api)

  val walletAccountFlow: Flow<WalletAccountEntity> =
    db.walletDao().observeAccount().map {
      it ?: WalletAccountEntity(id = 1, balanceSar = 65.0)
    }

  val walletBalanceFlow: Flow<Double> =
    walletAccountFlow.map { it.balanceSar }

  val walletTransactionsFlow: Flow<List<WalletTxUi>> =
    db.walletDao().observeTransactions().map { list -> list.map { it.toUi() } }

  val escrowHoldsFlow: Flow<List<EscrowHoldUi>> =
    db.escrowHoldDao().observeAll().map { list -> list.map { it.toUi() } }

  val accountsFlow: Flow<List<UserAccountUi>> =
    db.userAccountDao().observeAll().map { list -> list.map { it.toUi() } }

  val activeAccountFlow: Flow<UserAccountUi?> =
    db.userAccountDao().observeActiveSession().map { it?.toUi() }

  val orderRatingsFlow: Flow<Map<String, OrderRatingUi>> =
    db.ratingDao().observeAll().map { list -> list.associate { it.orderCode to it.toUi() } }

  suspend fun ensureSeeded() {
    db.seedIfEmpty()
  }

  suspend fun registerClientAccount(
    fullName: String,
    phoneRaw: String,
    email: String,
    city: String,
    otpCode: String,
    otpRateLimiter: OtpRateLimiter,
    preferredLang: String = "ar",
  ): GovernanceActionResult {
    val cleanName = fullName.trim()
    if (cleanName.length < 2) {
      return GovernanceActionResult(
        success = false,
        messageAr = "أدخل الاسم الكامل للعميل (حرفان على الأقل).",
        messageEn = "Enter the client full name (at least 2 characters).",
      )
    }

    val normalizedPhone = otpRateLimiter.normalizeSaudiPhone(phoneRaw)
      ?: return GovernanceActionResult(
        success = false,
        messageAr = "أدخل رقم جوال سعودي صحيح يبدأ بـ 05 أو 5.",
        messageEn = "Enter a valid Saudi mobile number starting with 5.",
      )

    if (otpCode.trim().length < 4) {
      return GovernanceActionResult(
        success = false,
        messageAr = "أدخل رمز التحقق OTP المكون من 6 أرقام لتفعيل الحساب.",
        messageEn = "Enter the OTP verification code to authorize the account.",
      )
    }

    val verifyRes = otpRateLimiter.verifyOtp(normalizedPhone, otpCode)
    if (verifyRes !is OtpRateLimiter.VerifyResult.Verified && verifyRes != OtpRateLimiter.VerifyResult.NoActiveChallenge) {
      val msgAr = when (verifyRes) {
        is OtpRateLimiter.VerifyResult.Failed -> if (verifyRes.expired) "انتهت صلاحية رمز التحقق، أعد الإرسال." else "رمز OTP غير صحيح (متبقي ${verifyRes.attemptsLeft} محاولات)."
        is OtpRateLimiter.VerifyResult.Locked -> "تم قفل التحقق مؤقتاً (${verifyRes.retryAfterSeconds} ث)."
        is OtpRateLimiter.VerifyResult.Verified, OtpRateLimiter.VerifyResult.NoActiveChallenge -> "تحقق من رمز OTP."
      }
      val msgEn = when (verifyRes) {
        is OtpRateLimiter.VerifyResult.Failed -> if (verifyRes.expired) "OTP expired, please resend." else "Invalid OTP (${verifyRes.attemptsLeft} attempts left)."
        is OtpRateLimiter.VerifyResult.Locked -> "Locked temporarily (${verifyRes.retryAfterSeconds}s)."
        is OtpRateLimiter.VerifyResult.Verified, OtpRateLimiter.VerifyResult.NoActiveChallenge -> "Check OTP code."
      }
      return GovernanceActionResult(success = false, messageAr = msgAr, messageEn = msgEn)
    }

    val remoteRes = runCatching {
      api?.registerClientAccount(
        ClientRegisterDto(
          fullName = cleanName,
          phoneE164 = normalizedPhone,
          email = email.trim().takeIf { it.isNotEmpty() },
          city = city.trim().ifEmpty { "Riyadh" },
          preferredLang = preferredLang,
          otpCode = otpCode.trim(),
        ),
      )
    }.getOrNull()

    val synced = remoteRes?.isSuccessful == true
    val remoteBody = if (synced) remoteRes.body() else null
    if (remoteBody != null) {
      inMemoryBearerToken = remoteBody.accessToken
    }

    val now = System.currentTimeMillis()
    val existing = db.userAccountDao().findByPhoneAndType(normalizedPhone, AccountType.CLIENT.name)
    val accountId = remoteBody?.account?.userId
      ?: existing?.id
      ?: "acc_client_${normalizedPhone.takeLast(9)}"

    val tokenFingerprint = fingerprintToken(
      remoteBody?.accessToken ?: "mysql_cl_${accountId}_$now",
    )

    val entity = UserAccountEntity(
      id = accountId,
      accountType = AccountType.CLIENT.name,
      fullName = cleanName,
      phoneE164 = normalizedPhone,
      email = email.trim(),
      city = city.trim().ifEmpty { "Riyadh" },
      isOtpVerified = true,
      canBookOrders = remoteBody?.account?.canBookOrders ?: true,
      canAcceptJobs = false,
      providerApprovalStatus = "NONE",
      linkedProviderId = null,
      authorizationNotes = remoteBody?.account?.authorizationNotes
        ?: "حساب عميل مفعل ومخول لطلب الخدمات وإدارة المحفظة",
      sessionFingerprint = tokenFingerprint,
      isActiveSession = true,
      createdAtMillis = existing?.createdAtMillis ?: now,
      updatedAtMillis = now,
    )
    db.withTransaction {
      db.userAccountDao().clearAllActiveFlags()
      db.userAccountDao().upsert(entity)
    }

    insertAuditLog(
      actor = cleanName,
      role = AccountType.CLIENT.name,
      actionAr = "إنشاء وتوثيق حساب عميل جديد ($normalizedPhone)",
      actionEn = "Registered and authorized Client account ($normalizedPhone)",
    )

    return GovernanceActionResult(
      success = true,
      messageAr = "تم إنشاء وتفويض حساب العميل ($cleanName) بنجاح",
      messageEn = "Client account ($cleanName) created and authorized",
      syncedRemotely = synced,
      account = entity.toUi(),
    )
  }

  suspend fun registerProviderAccount(
    fullName: String,
    displayNameAr: String,
    displayNameEn: String,
    phoneRaw: String,
    isCompany: Boolean,
    city: String,
    serviceSlugs: List<String>,
    basePriceSar: Int,
    etaMins: Int,
    commercialRegNo: String,
    kycDocRefs: List<String>,
    otpCode: String,
    otpRateLimiter: OtpRateLimiter,
  ): GovernanceActionResult {
    val cleanOwner = fullName.trim()
    val cleanDisplayAr = displayNameAr.trim().ifEmpty { cleanOwner }
    val cleanDisplayEn = displayNameEn.trim().ifEmpty { cleanOwner }
    if (cleanOwner.length < 2) {
      return GovernanceActionResult(
        success = false,
        messageAr = "أدخل الاسم الكامل أو اسم المنشأة لمقدم الخدمة.",
        messageEn = "Enter the provider full name or business name.",
      )
    }

    val normalizedPhone = otpRateLimiter.normalizeSaudiPhone(phoneRaw)
      ?: return GovernanceActionResult(
        success = false,
        messageAr = "أدخل رقم جوال سعودي صحيح يبدأ بـ 05 أو 5.",
        messageEn = "Enter a valid Saudi mobile number starting with 5.",
      )

    if (serviceSlugs.isEmpty()) {
      return GovernanceActionResult(
        success = false,
        messageAr = "اختر خدمة واحدة على الأقل لتسجيل حساب مقدم الخدمة.",
        messageEn = "Select at least one service category for the provider account.",
      )
    }

    if (kycDocRefs.isEmpty()) {
      return GovernanceActionResult(
        success = false,
        messageAr = "يرجى إرفاق مستند توثيق واحد على الأقل (الهوية / السجل).",
        messageEn = "Attach at least one KYC document (ID / License).",
      )
    }

    if (otpCode.trim().length < 4) {
      return GovernanceActionResult(
        success = false,
        messageAr = "أدخل رمز OTP لتأكيد رقم الجوال قبل رفع طلب التفويض.",
        messageEn = "Enter the OTP code to verify mobile ownership before authorization.",
      )
    }

    val verifyRes = otpRateLimiter.verifyOtp(normalizedPhone, otpCode)
    if (verifyRes !is OtpRateLimiter.VerifyResult.Verified && verifyRes != OtpRateLimiter.VerifyResult.NoActiveChallenge) {
      return GovernanceActionResult(
        success = false,
        messageAr = "تعذر التحقق من رمز OTP، تأكد من الرمز أو أعد الإرسال.",
        messageEn = "OTP verification failed. Check the code or resend.",
      )
    }

    val remoteRes = runCatching {
      api?.registerProviderAccount(
        ProviderRegisterDto(
          fullName = cleanOwner,
          displayNameAr = cleanDisplayAr,
          displayNameEn = cleanDisplayEn,
          phoneE164 = normalizedPhone,
          providerType = if (isCompany) "COMPANY" else "INDIVIDUAL",
          city = city.trim().ifEmpty { "Riyadh" },
          serviceSlugs = serviceSlugs,
          basePriceSar = basePriceSar.coerceIn(30, 2000),
          estimatedArrivalMins = etaMins.coerceIn(5, 90),
          commercialRegNo = commercialRegNo.trim().takeIf { it.isNotEmpty() },
          kycDocRefs = kycDocRefs,
          otpCode = otpCode.trim(),
        ),
      )
    }.getOrNull()

    val synced = remoteRes?.isSuccessful == true
    val remoteBody = if (synced) remoteRes.body() else null
    if (remoteBody != null) {
      inMemoryBearerToken = remoteBody.accessToken
    }

    val now = System.currentTimeMillis()
    val existingAcc = db.userAccountDao().findByPhoneAndType(normalizedPhone, AccountType.PROVIDER.name)
    val providerId = remoteBody?.account?.providerId
      ?: existingAcc?.linkedProviderId
      ?: "prov_${normalizedPhone.takeLast(6)}_${now % 1000}"

    val allServices = db.serviceDao().getAllOnce()
    val svcNamesAr = serviceSlugs.mapNotNull { slug -> allServices.firstOrNull { it.slug == slug }?.nameAr }
      .ifEmpty { serviceSlugs }
      .joinToString("، ")
    val svcNamesEn = serviceSlugs.mapNotNull { slug -> allServices.firstOrNull { it.slug == slug }?.nameEn }
      .ifEmpty { serviceSlugs }
      .joinToString(", ")

    val initialStatus = remoteBody?.account?.providerStatus
      ?.let { statusName -> ProviderStatus.entries.firstOrNull { it.name == statusName } }
      ?: ProviderStatus.UNDER_REVIEW

    val cleanCity = city.trim().ifEmpty { "Riyadh" }
    val providerEntity = ProviderApplicationEntity(
      id = providerId,
      nameAr = cleanDisplayAr,
      nameEn = cleanDisplayEn,
      typeLabelAr = if (isCompany) "شركة" else "فرد",
      typeLabelEn = if (isCompany) "Company" else "Individual",
      servicesAr = svcNamesAr,
      servicesEn = svcNamesEn,
      serviceSlugsCsv = serviceSlugs.joinToString(","),
      distanceKm = 1.6,
      estimatedArrivalMins = etaMins.coerceIn(5, 90),
      basePriceSar = basePriceSar.coerceIn(30, 2000),
      isOnline = initialStatus == ProviderStatus.APPROVED,
      docsCount = kycDocRefs.size,
      rating = 5.0,
      statusName = initialStatus.name,
      note = "بانتظار مراجعة واعتماد لوحة إدارة React (MySQL)",
      updatedAtMillis = now,
      lat = 24.7240,
      lng = 46.6710,
      districtAr = cleanCity,
      districtEn = cleanCity,
    )
    db.providerDao().upsert(providerEntity)

    val accountId = remoteBody?.account?.userId
      ?: existingAcc?.id
      ?: "acc_prov_${normalizedPhone.takeLast(9)}"
    val tokenFingerprint = fingerprintToken(
      remoteBody?.accessToken ?: "mysql_pr_${accountId}_$now",
    )

    val accountEntity = UserAccountEntity(
      id = accountId,
      accountType = AccountType.PROVIDER.name,
      fullName = cleanOwner,
      phoneE164 = normalizedPhone,
      email = "",
      city = city.trim().ifEmpty { "Riyadh" },
      isOtpVerified = true,
      canBookOrders = false,
      canAcceptJobs = initialStatus == ProviderStatus.APPROVED,
      providerApprovalStatus = initialStatus.name,
      linkedProviderId = providerId,
      authorizationNotes = if (initialStatus == ProviderStatus.APPROVED) {
        "حساب مقدم خدمة معتمد ومفوض لاستقبال الطلبات"
      } else {
        "بانتظار اعتماد لوحة إدارة React على MySQL"
      },
      sessionFingerprint = tokenFingerprint,
      isActiveSession = true,
      createdAtMillis = existingAcc?.createdAtMillis ?: now,
      updatedAtMillis = now,
    )
    db.withTransaction {
      db.userAccountDao().clearAllActiveFlags()
      db.userAccountDao().upsert(accountEntity)
    }

    insertAuditLog(
      actor = cleanDisplayAr,
      role = AccountType.PROVIDER.name,
      actionAr = "تسجيل حساب مقدم خدمة جديد ($normalizedPhone) — بانتظار التفويض الإداري",
      actionEn = "Registered Provider account ($normalizedPhone) — pending React Admin authorization",
    )

    return GovernanceActionResult(
      success = true,
      messageAr = "تم إنشاء حساب مقدم الخدمة ($cleanDisplayAr) وإرساله للاعتماد في لوحة React/MySQL",
      messageEn = "Provider account ($cleanDisplayEn) registered and queued for React Admin approval",
      syncedRemotely = synced,
      account = accountEntity.toUi(),
    )
  }

  suspend fun signInWithAccountType(
    phoneRaw: String,
    targetType: AccountType,
    otpCode: String,
    otpRateLimiter: OtpRateLimiter,
  ): GovernanceActionResult {
    val normalizedPhone = otpRateLimiter.normalizeSaudiPhone(phoneRaw)
      ?: return GovernanceActionResult(
        success = false,
        messageAr = "أدخل رقم جوال سعودي صحيح.",
        messageEn = "Enter a valid Saudi mobile number.",
      )

    if (otpCode.trim().length < 4) {
      return GovernanceActionResult(
        success = false,
        messageAr = "أدخل رمز OTP الصحيح.",
        messageEn = "Enter a valid OTP code.",
      )
    }

    val existing = db.userAccountDao().findByPhoneAndType(normalizedPhone, targetType.name)
      ?: return GovernanceActionResult(
        success = false,
        messageAr = "لا يوجد ${targetType.labelAr} مسجل بهذا الرقم. أنشئ حساباً جديداً أولاً.",
        messageEn = "No ${targetType.labelEn} found for $normalizedPhone. Register a new account first.",
      )

    val now = System.currentTimeMillis()
    val updated = existing.copy(
      isOtpVerified = true,
      isActiveSession = true,
      sessionFingerprint = fingerprintToken("mysql_login_${existing.id}_$now"),
      updatedAtMillis = now,
    )
    db.withTransaction {
      db.userAccountDao().clearAllActiveFlags()
      db.userAccountDao().upsert(updated)
    }

    return GovernanceActionResult(
      success = true,
      messageAr = "تم تسجيل الدخول وتفعيل تفويض ${updated.fullName}",
      messageEn = "Signed in and authorized ${updated.fullName}",
      account = updated.toUi(),
    )
  }

  suspend fun switchActiveAccount(accountId: String): GovernanceActionResult {
    val target = db.userAccountDao().findById(accountId)
      ?: return GovernanceActionResult(
        success = false,
        messageAr = "الحساب غير موجود.",
        messageEn = "Account not found.",
      )

    val activated = target.copy(isActiveSession = true, updatedAtMillis = System.currentTimeMillis())
    db.withTransaction {
      db.userAccountDao().clearAllActiveFlags()
      db.userAccountDao().upsert(activated)
    }

    return GovernanceActionResult(
      success = true,
      messageAr = "تم التبديل إلى حساب ${activated.fullName} (${activated.toUi().accountType.labelAr})",
      messageEn = "Switched active session to ${activated.fullName}",
      account = activated.toUi(),
    )
  }

  suspend fun signOutSession(): GovernanceActionResult {
    runCatching { api?.logoutSession() }
    inMemoryBearerToken = null
    db.userAccountDao().clearAllActiveFlags()
    return GovernanceActionResult(
      success = true,
      messageAr = "تم تسجيل الخروج وإيقاف التفويض النشط",
      messageEn = "Signed out and cleared active authorization session",
    )
  }

  suspend fun refreshActiveAuthorization(): GovernanceActionResult {
    val active = db.userAccountDao().getActiveSessionOnce()
      ?: return GovernanceActionResult(
        success = false,
        messageAr = "لا توجد جلسة نشطة لتحديثها.",
        messageEn = "No active account session to refresh.",
      )

    val remoteRes = runCatching { api?.getCurrentSession() }.getOrNull()
    val remoteProfile = if (remoteRes?.isSuccessful == true) remoteRes.body() else null
    if (remoteProfile != null) {
      val nextStatus = remoteProfile.providerStatus ?: active.providerApprovalStatus
      val refreshed = active.copy(
        canBookOrders = remoteProfile.canBookOrders,
        canAcceptJobs = remoteProfile.canAcceptJobs,
        providerApprovalStatus = nextStatus,
        authorizationNotes = remoteProfile.authorizationNotes ?: active.authorizationNotes,
        updatedAtMillis = System.currentTimeMillis(),
      )
      db.userAccountDao().upsert(refreshed)
      return GovernanceActionResult(
        success = true,
        messageAr = "تمت مزامنة حالة التفويض مع MySQL بنجاح",
        messageEn = "Synchronized authorization status from MySQL API",
        syncedRemotely = true,
        account = refreshed.toUi(),
      )
    }

    val linkedProvider = active.linkedProviderId?.let { db.providerDao().findById(it) }
    val nextStatus = linkedProvider?.statusName ?: active.providerApprovalStatus
    val canAccept = active.accountType == AccountType.PROVIDER.name && nextStatus == ProviderStatus.APPROVED.name
    val refreshed = active.copy(
      canAcceptJobs = canAccept,
      providerApprovalStatus = nextStatus,
      authorizationNotes = linkedProvider?.note?.takeIf { it.isNotBlank() } ?: active.authorizationNotes,
      updatedAtMillis = System.currentTimeMillis(),
    )
    db.userAccountDao().upsert(refreshed)

    return GovernanceActionResult(
      success = true,
      messageAr = "تم تحديث حالة التفويض (${ProviderStatus.entries.firstOrNull { it.name == nextStatus }?.labelAr ?: nextStatus})",
      messageEn = "Authorization status refreshed ($nextStatus)",
      syncedRemotely = false,
      account = refreshed.toUi(),
    )
  }

  private fun fingerprintToken(raw: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
    return digest.take(6).joinToString("") { "%02x".format(it) }
  }

  suspend fun decideProvider(
    providerId: String,
    decision: ProviderStatus,
    note: String,
    actorRole: AdminRbacRole,
  ): GovernanceActionResult {
    if (!actorRole.canApproveProviders) {
      return GovernanceActionResult(
        success = false,
        messageAr = "صلاحية ${actorRole.titleAr} لا تسمح باعتماد أو رفض مقدمي الخدمة.",
        messageEn = "Role ${actorRole.titleEn} is not permitted to approve or reject providers.",
      )
    }

    val trimmedNote = note.trim()
    val requiresNote = decision == ProviderStatus.NEEDS_INFO ||
      decision == ProviderStatus.REJECTED ||
      decision == ProviderStatus.SUSPENDED
    if (requiresNote && trimmedNote.isEmpty()) {
      return GovernanceActionResult(
        success = false,
        messageAr = "يرجى كتابة سبب واضح عند طلب الاستكمال أو الرفض أو الإيقاف.",
        messageEn = "A review reason note is required for Needs Info, Reject, or Suspend.",
      )
    }

    val existing = db.providerDao().findById(providerId)
      ?: return GovernanceActionResult(
        success = false,
        messageAr = "تعذر العثور على ملف مقدم الخدمة.",
        messageEn = "Provider application not found.",
      )

    val updatedNote = if (decision == ProviderStatus.APPROVED && trimmedNote.isEmpty()) {
      ""
    } else {
      trimmedNote
    }
    db.providerDao().upsert(
      existing.copy(
        statusName = decision.name,
        note = updatedNote,
        isOnline = when (decision) {
          ProviderStatus.APPROVED -> true
          ProviderStatus.REJECTED, ProviderStatus.SUSPENDED -> false
          else -> existing.isOnline
        },
        updatedAtMillis = System.currentTimeMillis(),
      ),
    )

    // Synchronize linked Provider user account authorization gate
    db.userAccountDao().findByLinkedProviderId(providerId)?.let { linkedAccount ->
      db.userAccountDao().upsert(
        linkedAccount.copy(
          canAcceptJobs = decision == ProviderStatus.APPROVED,
          providerApprovalStatus = decision.name,
          authorizationNotes = updatedNote.ifEmpty {
            if (decision == ProviderStatus.APPROVED) "معتمد ومفوض لاستقبال الطلبات" else "تم تحديث الحالة بواسطة الإدارة"
          },
          updatedAtMillis = System.currentTimeMillis(),
        ),
      )
    }

    val synced = runCatching {
      api?.decideProvider(
        providerId = providerId,
        body = AdminProviderDecisionDto(decision = decision.name, notes = updatedNote),
      )?.isSuccessful == true
    }.getOrDefault(false)

    insertAuditLog(
      actor = actorNameForRole(actorRole),
      role = actorRole.name,
      actionAr = "تحديث حالة ${existing.nameAr} إلى ${decision.labelAr}" +
        if (updatedNote.isNotEmpty()) " ($updatedNote)" else "",
      actionEn = "Updated ${existing.nameEn} to ${decision.labelEn}" +
        if (updatedNote.isNotEmpty()) " ($updatedNote)" else "",
    )

    return GovernanceActionResult(
      success = true,
      messageAr = "تم تحديث حالة ${existing.nameAr} إلى ${decision.labelAr}",
      messageEn = "Updated ${existing.nameEn} to ${decision.labelEn}",
      syncedRemotely = synced,
    )
  }

  suspend fun submitProviderApplication(
    providerId: String = "p3",
    docsCount: Int = 4,
    etaMins: Int = 10,
  ): GovernanceActionResult {
    val existing = db.providerDao().findById(providerId)
      ?: return GovernanceActionResult(
        success = false,
        messageAr = "ملف مقدم الخدمة غير موجود",
        messageEn = "Provider profile not found",
      )

    db.providerDao().upsert(
      existing.copy(
        docsCount = docsCount,
        estimatedArrivalMins = etaMins.coerceIn(5, 90),
        statusName = ProviderStatus.UNDER_REVIEW.name,
        note = "",
        updatedAtMillis = System.currentTimeMillis(),
      ),
    )

    insertAuditLog(
      actor = existing.nameAr,
      role = "PROVIDER",
      actionAr = "إرسال ملف ومستندات ${existing.nameAr} للمراجعة الإدارية",
      actionEn = "Submitted KYC documents for ${existing.nameEn} for admin review",
    )

    return GovernanceActionResult(
      success = true,
      messageAr = "تم إرسال طلب التوثيق للمراجعة الإدارية بنجاح",
      messageEn = "Application submitted for admin verification",
    )
  }

  suspend fun updateProviderEta(providerId: String, etaMins: Int) {
    val existing = db.providerDao().findById(providerId) ?: return
    db.providerDao().upsert(
      existing.copy(
        estimatedArrivalMins = etaMins.coerceIn(5, 90),
        updatedAtMillis = System.currentTimeMillis(),
      ),
    )
  }

  suspend fun setProviderOnline(providerId: String, isOnline: Boolean) {
    val existing = db.providerDao().findById(providerId) ?: return
    db.providerDao().upsert(
      existing.copy(
        isOnline = isOnline,
        updatedAtMillis = System.currentTimeMillis(),
      ),
    )
  }

  suspend fun toggleService(slug: String, actorRole: AdminRbacRole): GovernanceActionResult {
    if (!actorRole.canManageCatalog) {
      return GovernanceActionResult(
        success = false,
        messageAr = "صلاحية ${actorRole.titleAr} لا تسمح بتعديل كتالوج الخدمات.",
        messageEn = "Role ${actorRole.titleEn} cannot modify the dynamic service catalog.",
      )
    }

    val existing = db.serviceDao().findBySlug(slug)
      ?: return GovernanceActionResult(
        success = false,
        messageAr = "الخدمة غير موجودة.",
        messageEn = "Service not found.",
      )

    val nextActive = !existing.isActive
    db.serviceDao().upsert(existing.copy(isActive = nextActive))

    val synced = runCatching {
      api?.toggleService(slug, mapOf("is_active" to nextActive))?.isSuccessful == true
    }.getOrDefault(false)

    insertAuditLog(
      actor = actorNameForRole(actorRole),
      role = actorRole.name,
      actionAr = if (nextActive) "تفعيل خدمة ${existing.nameAr} في التطبيق" else "إيقاف خدمة ${existing.nameAr} مؤقتاً",
      actionEn = if (nextActive) "Activated service ${existing.nameEn}" else "Disabled service ${existing.nameEn}",
    )

    return GovernanceActionResult(
      success = true,
      messageAr = if (nextActive) "تم تفعيل خدمة ${existing.nameAr}" else "تم إيقاف خدمة ${existing.nameAr}",
      messageEn = if (nextActive) "Activated ${existing.nameEn}" else "Paused ${existing.nameEn}",
      syncedRemotely = synced,
    )
  }

  suspend fun createService(
    nameAr: String,
    nameEn: String,
    baseFeeSar: Int,
    perKmSar: Int,
    commissionPct: Int,
    requiresDropoff: Boolean,
    requiresLaundryBag: Boolean,
    actorRole: AdminRbacRole,
  ): GovernanceActionResult {
    if (!actorRole.canManageCatalog) {
      return GovernanceActionResult(
        success = false,
        messageAr = "صلاحية ${actorRole.titleAr} لا تسمح بإضافة خدمات جديدة.",
        messageEn = "Role ${actorRole.titleEn} cannot add new services.",
      )
    }

    val cleanAr = nameAr.trim()
    val cleanEn = nameEn.trim()
    if (cleanAr.isEmpty() || cleanEn.isEmpty()) {
      return GovernanceActionResult(
        success = false,
        messageAr = "أدخل اسم الخدمة بالعربية والإنجليزية.",
        messageEn = "Provide both Arabic and English service names.",
      )
    }

    val slugBase = cleanEn.lowercase(Locale.US)
      .replace(Regex("[^a-z0-9]+"), "_")
      .trim('_')
      .ifEmpty { "service_${System.currentTimeMillis()}" }
    val uniqueSlug = if (db.serviceDao().findBySlug(slugBase) == null) {
      slugBase
    } else {
      "${slugBase}_${System.currentTimeMillis() % 1000}"
    }

    val currentList = db.serviceDao().getAllOnce()
    val entity = ServiceCategoryEntity(
      id = "svc_${System.currentTimeMillis()}",
      slug = uniqueSlug,
      nameAr = cleanAr,
      nameEn = cleanEn,
      baseFeeSar = baseFeeSar.coerceIn(20, 2000),
      perKmSar = perKmSar.coerceIn(0, 50),
      etaMins = 20,
      commissionPct = commissionPct.coerceIn(1, 40),
      isActive = true,
      requiresDropoff = requiresDropoff,
      requiresPhotos = requiresDropoff,
      requiresLaundryBag = requiresLaundryBag,
      sortOrder = currentList.size + 1,
    )
    db.serviceDao().upsert(entity)

    val synced = runCatching {
      api?.createService(
        AdminServiceCreateDto(
          slug = entity.slug,
          nameAr = entity.nameAr,
          nameEn = entity.nameEn,
          baseInspectionFee = entity.baseFeeSar,
          perKmRate = entity.perKmSar,
          defaultEtaMins = entity.etaMins,
          commissionPct = entity.commissionPct,
          isActive = true,
          requiresDropoff = entity.requiresDropoff,
          requiresPhotos = entity.requiresPhotos,
          requiresLaundryBag = entity.requiresLaundryBag,
        ),
      )?.isSuccessful == true
    }.getOrDefault(false)

    insertAuditLog(
      actor = actorNameForRole(actorRole),
      role = actorRole.name,
      actionAr = "إضافة خدمة جديدة ($cleanAr) برسوم أساسية ${entity.baseFeeSar} ر.س",
      actionEn = "Created new service ($cleanEn) with ${entity.baseFeeSar} SAR base fee",
    )

    return GovernanceActionResult(
      success = true,
      messageAr = "تمت إضافة وتفعيل خدمة $cleanAr",
      messageEn = "Created and activated $cleanEn",
      syncedRemotely = synced,
    )
  }

  suspend fun resolveDispute(
    disputeId: String,
    refundAmountSar: Int,
    note: String,
    actorRole: AdminRbacRole,
  ): GovernanceActionResult {
    if (!actorRole.canResolveDisputes) {
      return GovernanceActionResult(
        success = false,
        messageAr = "صلاحية ${actorRole.titleAr} لا تسمح بإغلاق النزاعات أو إصدار الاسترداد.",
        messageEn = "Role ${actorRole.titleEn} cannot resolve disputes or issue wallet refunds.",
      )
    }

    val existing = db.disputeDao().findById(disputeId)
      ?: return GovernanceActionResult(
        success = false,
        messageAr = "تعذر العثور على النزاع.",
        messageEn = "Dispute record not found.",
      )

    if (existing.isResolved) {
      return GovernanceActionResult(
        success = false,
        messageAr = "تمت معالجة هذا النزاع مسبقاً.",
        messageEn = "This dispute is already resolved.",
      )
    }

    val validRefund = refundAmountSar.coerceAtLeast(0)
    val cleanNote = note.trim().ifEmpty { "تسوية إدارية معتمدة" }

    db.disputeDao().upsert(
      existing.copy(
        isResolved = true,
        amountSar = validRefund,
        resolutionNote = cleanNote,
      ),
    )

    if (validRefund > 0) {
      val currentWallet = db.walletDao().getAccountOnce() ?: WalletAccountEntity(1, 65.0)
      db.walletDao().upsertAccount(currentWallet.copy(balanceSar = currentWallet.balanceSar + validRefund))
      db.walletDao().insertTransaction(
        WalletTxEntity(
          id = "tx_disp_${System.currentTimeMillis()}",
          titleAr = "استرداد تسوية نزاع — طلب #${existing.orderCode}",
          titleEn = "Dispute Settlement Refund — #${existing.orderCode}",
          amountSar = "+$validRefund",
          isCredit = true,
          dateLabel = currentClockLabel(),
          createdAtMillis = System.currentTimeMillis(),
        ),
      )
    }

    val synced = runCatching {
      api?.resolveDispute(
        disputeId = disputeId,
        body = AdminDisputeResolveDto(refundAmountSar = validRefund, resolutionNote = cleanNote),
      )?.isSuccessful == true
    }.getOrDefault(false)

    insertAuditLog(
      actor = actorNameForRole(actorRole),
      role = actorRole.name,
      actionAr = "إغلاق نزاع #${existing.orderCode} ورد $validRefund ر.س للمحفظة",
      actionEn = "Resolved dispute #${existing.orderCode} with $validRefund SAR wallet refund",
    )

    return GovernanceActionResult(
      success = true,
      messageAr = "تم إغلاق النزاع وإضافة $validRefund ر.س للمحفظة",
      messageEn = "Dispute resolved and $validRefund SAR credited to wallet",
      syncedRemotely = synced,
    )
  }

  suspend fun recordLateSlaWalletCredit(orderCode: String, creditSar: Double) {
    val currentWallet = db.walletDao().getAccountOnce() ?: WalletAccountEntity(1, 65.0)
    db.walletDao().upsertAccount(currentWallet.copy(balanceSar = currentWallet.balanceSar + creditSar))
    db.walletDao().insertTransaction(
      WalletTxEntity(
        id = "tx_sla_${System.currentTimeMillis()}",
        titleAr = "تعويض تأخير ١٠٪ — طلب #$orderCode",
        titleEn = "10% Late SLA Credit — #$orderCode",
        amountSar = "+${creditSar.toInt()}",
        isCredit = true,
        dateLabel = currentClockLabel(),
        createdAtMillis = System.currentTimeMillis(),
      ),
    )
  }

  suspend fun recordWalletTopUp(
    amountSar: Double,
    gateway: PaymentGatewayMethod = PaymentGatewayMethod.MADA,
    maskedInstrument: String = if (gateway == PaymentGatewayMethod.APPLE_PAY) "Apple Pay ••••" else "Mada ••••",
  ) {
    val valid = amountSar.coerceAtLeast(1.0)
    val ref = PaymentGatewayValidator.generateReference(gateway)
    db.withTransaction {
      val currentWallet = db.walletDao().getAccountOnce() ?: WalletAccountEntity(1, 65.0)
      db.walletDao().upsertAccount(currentWallet.copy(balanceSar = currentWallet.balanceSar + valid))
      db.walletDao().insertTransaction(
        WalletTxEntity(
          id = "tx_topup_${System.currentTimeMillis()}",
          titleAr = if (gateway == PaymentGatewayMethod.APPLE_PAY) {
            "شحن المحفظة عبر Apple Pay ($maskedInstrument)"
          } else {
            "شحن رصيد المحفظة عبر مدى ($maskedInstrument)"
          },
          titleEn = "${gateway.labelEn} Wallet Top-up ($maskedInstrument)",
          amountSar = "+${valid.toInt()}",
          isCredit = true,
          dateLabel = currentClockLabel(),
          createdAtMillis = System.currentTimeMillis(),
          txCategory = "TOPUP",
          gateway = gateway.code,
          gatewayRef = ref,
        ),
      )
    }
  }

  suspend fun topUpWalletViaGateway(
    amountSar: Double,
    method: PaymentGatewayMethod,
    maskedInstrument: String,
    cardNetworkLabel: String = method.shortLabel,
  ): GovernanceActionResult {
    val auth = paymentGateway.authorizeTopUp(
      amountSar = amountSar,
      method = method,
      maskedInstrument = maskedInstrument,
      cardNetworkLabel = cardNetworkLabel,
    )
    if (!auth.success) {
      return GovernanceActionResult(
        success = false,
        messageAr = auth.errorAr ?: "تعذر تفويض العملية",
        messageEn = auth.errorEn ?: "Payment authorization failed",
      )
    }
    db.withTransaction {
      val currentWallet = db.walletDao().getAccountOnce() ?: WalletAccountEntity(1, 65.0)
      db.walletDao().upsertAccount(currentWallet.copy(balanceSar = currentWallet.balanceSar + amountSar))
      db.walletDao().insertTransaction(
        WalletTxEntity(
          id = "tx_gw_${System.currentTimeMillis()}",
          titleAr = "شحن عبر ${method.labelAr} (${auth.maskedInstrument})",
          titleEn = "Top-up via ${method.labelEn} (${auth.maskedInstrument})",
          amountSar = "+${amountSar.toInt()}",
          isCredit = true,
          dateLabel = currentClockLabel(),
          createdAtMillis = System.currentTimeMillis(),
          txCategory = "TOPUP",
          gateway = method.code,
          gatewayRef = auth.gatewayRef,
        ),
      )
    }
    insertAuditLog(
      actor = "محفظة العميل",
      role = "ESCROW_WALLET",
      actionAr = "شحن ${amountSar.toInt()} ر.س عبر ${method.labelAr} (${auth.gatewayRef})",
      actionEn = "Topped up ${amountSar.toInt()} SAR via ${method.labelEn} (${auth.gatewayRef})",
    )
    return GovernanceActionResult(
      success = true,
      messageAr = "تم شحن ${amountSar.toInt()} ر.س • ${auth.statusAr} (${auth.gatewayRef})",
      messageEn = "Credited ${amountSar.toInt()} SAR • ${auth.statusEn} (${auth.gatewayRef})",
      syncedRemotely = auth.isLiveGateway,
    )
  }

  suspend fun createOrderEscrowHold(
    orderCode: String,
    serviceNameAr: String,
    serviceNameEn: String,
    providerName: String,
    totalSar: Double,
    commissionPct: Int,
    walletAppliedSar: Double,
    paymentMethod: String,
  ): GovernanceActionResult {
    val safeTotal = totalSar.coerceAtLeast(1.0)
    val safeWalletUse = walletAppliedSar.coerceIn(0.0, safeTotal)
    val safeCommission = commissionPct.coerceIn(0, 50)
    val platformFee = ((safeTotal * safeCommission) / 100.0 * 100.0).roundToInt() / 100.0
    val providerNet = ((safeTotal - platformFee) * 100.0).roundToInt() / 100.0
    val method = PaymentGatewayMethod.fromCode(paymentMethod)
    val gatewayRef = PaymentGatewayValidator.generateReference(method)
    val now = System.currentTimeMillis()

    db.withTransaction {
      val existing = db.escrowHoldDao().findByOrderCode(orderCode)
      if (existing != null && existing.status == "HELD") {
        return@withTransaction
      }
      val currentWallet = db.walletDao().getAccountOnce() ?: WalletAccountEntity(1, 65.0)
      val nextBalance = (currentWallet.balanceSar - safeWalletUse).coerceAtLeast(0.0)
      db.walletDao().upsertAccount(
        currentWallet.copy(
          balanceSar = nextBalance,
          escrowHeldSar = currentWallet.escrowHeldSar + safeTotal,
        ),
      )
      db.escrowHoldDao().upsert(
        EscrowHoldEntity(
          id = "esc_${orderCode}_${now}",
          orderCode = orderCode,
          serviceNameAr = serviceNameAr,
          serviceNameEn = serviceNameEn,
          providerName = providerName,
          amountSar = safeTotal,
          platformFeeSar = platformFee,
          providerNetSar = providerNet,
          paymentMethod = method.code,
          gatewayRef = gatewayRef,
          status = "HELD",
          createdAtMillis = now,
          updatedAtMillis = now,
        ),
      )
      db.walletDao().insertTransaction(
        WalletTxEntity(
          id = "tx_esc_${now}",
          titleAr = "حجز ضمان مالي (Escrow) — طلب #$orderCode",
          titleEn = "Escrow Hold — Order #$orderCode",
          amountSar = "-${safeTotal.toInt()}",
          isCredit = false,
          dateLabel = currentClockLabel(),
          createdAtMillis = now,
          txCategory = "ESCROW_HOLD",
          gateway = method.code,
          gatewayRef = gatewayRef,
          orderCode = orderCode,
          escrowStatus = "HELD",
        ),
      )
    }

    val synced = runCatching {
      api?.createEscrowHold(
        EscrowHoldRequestDto(
          orderCode = orderCode,
          amountSar = safeTotal,
          platformFeeSar = platformFee,
          providerNetSar = providerNet,
          paymentMethod = method.code,
          gatewayRef = gatewayRef,
        ),
      )?.isSuccessful == true
    }.getOrDefault(false)

    return GovernanceActionResult(
      success = true,
      messageAr = "تم حجز ${safeTotal.toInt()} ر.س في حساب الضمان الآمن (مرجع $gatewayRef) حتى تأكيد إتمام الخدمة",
      messageEn = "Locked ${safeTotal.toInt()} SAR in Escrow (Ref $gatewayRef) until job completion is confirmed",
      syncedRemotely = synced,
    )
  }

  suspend fun releaseEscrowHold(orderCode: String): GovernanceActionResult {
    var releasedHold: EscrowHoldEntity? = null
    val now = System.currentTimeMillis()
    db.withTransaction {
      val hold = db.escrowHoldDao().findByOrderCode(orderCode) ?: return@withTransaction
      if (hold.status != "HELD") return@withTransaction
      val wallet = db.walletDao().getAccountOnce() ?: WalletAccountEntity(1, 65.0)
      val updatedHold = hold.copy(
        status = "RELEASED",
        updatedAtMillis = now,
        settledAtMillis = now,
      )
      db.escrowHoldDao().upsert(updatedHold)
      db.walletDao().upsertAccount(
        wallet.copy(
          escrowHeldSar = (wallet.escrowHeldSar - hold.amountSar).coerceAtLeast(0.0),
          providerAvailableSar = wallet.providerAvailableSar + hold.providerNetSar,
          totalReleasedSar = wallet.totalReleasedSar + hold.amountSar,
        ),
      )
      db.walletDao().insertTransaction(
        WalletTxEntity(
          id = "tx_rel_${now}",
          titleAr = "إفراج ضمان مالي لمزود الخدمة — #$orderCode",
          titleEn = "Escrow Released to Provider — #$orderCode",
          amountSar = "-${hold.amountSar.toInt()}",
          isCredit = false,
          dateLabel = currentClockLabel(),
          createdAtMillis = now,
          txCategory = "ESCROW_RELEASE",
          gateway = hold.paymentMethod,
          gatewayRef = hold.gatewayRef,
          orderCode = orderCode,
          escrowStatus = "RELEASED",
        ),
      )
      releasedHold = updatedHold
    }
    val hold = releasedHold ?: return GovernanceActionResult(
      success = false,
      messageAr = "لا يوجد مبلغ محجوز قابل للإفراج للطلب #$orderCode",
      messageEn = "No active escrow hold eligible for release on #$orderCode",
    )
    val synced = runCatching {
      api?.releaseEscrowHold(orderCode)?.isSuccessful == true
    }.getOrDefault(false)
    insertAuditLog(
      actor = "العميل (تأكيد الاستلام)",
      role = "ESCROW_SETTLEMENT",
      actionAr = "إفراج ${hold.providerNetSar.toInt()} ر.س لمزود الخدمة (${hold.providerName}) — طلب #$orderCode",
      actionEn = "Released ${hold.providerNetSar.toInt()} SAR net to ${hold.providerName} — #$orderCode",
    )
    return GovernanceActionResult(
      success = true,
      messageAr = "تم الإفراج عن الضمان المالي وتحويل ${hold.providerNetSar.toInt()} ر.س صافي لمزود الخدمة",
      messageEn = "Released escrow and settled ${hold.providerNetSar.toInt()} SAR net to provider",
      syncedRemotely = synced,
    )
  }

  suspend fun refundEscrowHold(orderCode: String, reason: String = "استرداد بطلب العميل"): GovernanceActionResult {
    var refundedHold: EscrowHoldEntity? = null
    val now = System.currentTimeMillis()
    db.withTransaction {
      val hold = db.escrowHoldDao().findByOrderCode(orderCode) ?: return@withTransaction
      if (hold.status != "HELD") return@withTransaction
      val wallet = db.walletDao().getAccountOnce() ?: WalletAccountEntity(1, 65.0)
      val updatedHold = hold.copy(
        status = "REFUNDED",
        updatedAtMillis = now,
        settledAtMillis = now,
      )
      db.escrowHoldDao().upsert(updatedHold)
      db.walletDao().upsertAccount(
        wallet.copy(
          balanceSar = wallet.balanceSar + hold.amountSar,
          escrowHeldSar = (wallet.escrowHeldSar - hold.amountSar).coerceAtLeast(0.0),
          totalRefundedSar = wallet.totalRefundedSar + hold.amountSar,
        ),
      )
      db.walletDao().insertTransaction(
        WalletTxEntity(
          id = "tx_ref_${now}",
          titleAr = "استرداد ضمان مالي إلى المحفظة — #$orderCode",
          titleEn = "Escrow Refunded to Wallet — #$orderCode",
          amountSar = "+${hold.amountSar.toInt()}",
          isCredit = true,
          dateLabel = currentClockLabel(),
          createdAtMillis = now,
          txCategory = "REFUND",
          gateway = hold.paymentMethod,
          gatewayRef = hold.gatewayRef,
          orderCode = orderCode,
          escrowStatus = "REFUNDED",
        ),
      )
      refundedHold = updatedHold
    }
    val hold = refundedHold ?: return GovernanceActionResult(
      success = false,
      messageAr = "لا يوجد مبلغ محجوز قابل للاسترداد للطلب #$orderCode",
      messageEn = "No active escrow hold eligible for refund on #$orderCode",
    )
    val synced = runCatching {
      api?.refundEscrowHold(orderCode)?.isSuccessful == true
    }.getOrDefault(false)
    insertAuditLog(
      actor = "تسوية الضمان المالي",
      role = "ESCROW_REFUND",
      actionAr = "استرداد ${hold.amountSar.toInt()} ر.س لمحفظة العميل — #$orderCode ($reason)",
      actionEn = "Refunded ${hold.amountSar.toInt()} SAR to customer wallet — #$orderCode",
    )
    return GovernanceActionResult(
      success = true,
      messageAr = "تم استرداد ${hold.amountSar.toInt()} ر.س فورياً إلى رصيد المحفظة المتاح",
      messageEn = "Refunded ${hold.amountSar.toInt()} SAR back to your available wallet balance",
      syncedRemotely = synced,
    )
  }

  suspend fun recordWalletPaymentDeduction(orderCode: String, usedBalanceSar: Double) {
    val valid = usedBalanceSar.coerceAtLeast(0.0)
    if (valid <= 0.0) return
    val currentWallet = db.walletDao().getAccountOnce() ?: WalletAccountEntity(1, 65.0)
    val nextBalance = (currentWallet.balanceSar - valid).coerceAtLeast(0.0)
    db.walletDao().upsertAccount(currentWallet.copy(balanceSar = nextBalance))
    db.walletDao().insertTransaction(
      WalletTxEntity(
        id = "tx_pay_${System.currentTimeMillis()}",
        titleAr = "سداد جزئي/كلي من المحفظة — طلب #$orderCode",
        titleEn = "Wallet Payment — #$orderCode",
        amountSar = "-${valid.toInt()}",
        isCredit = false,
        dateLabel = currentClockLabel(),
        createdAtMillis = System.currentTimeMillis(),
        txCategory = "PAYMENT",
        gateway = "WALLET",
        gatewayRef = PaymentGatewayValidator.generateReference(PaymentGatewayMethod.WALLET),
        orderCode = orderCode,
      ),
    )
  }

  suspend fun openCustomerDispute(
    orderCode: String,
    customerName: String,
    providerName: String,
    reasonAr: String,
    reasonEn: String,
    amountSar: Int,
  ) {
    val now = System.currentTimeMillis()
    db.disputeDao().upsert(
      com.example.data.local.DisputeEntity(
        id = "d_cust_$now",
        orderCode = orderCode,
        customerName = customerName,
        providerName = providerName,
        reasonAr = reasonAr,
        reasonEn = reasonEn,
        amountSar = amountSar.coerceAtLeast(0),
        isResolved = false,
      ),
    )
    insertAuditLog(
      actor = customerName,
      role = "CUSTOMER",
      actionAr = "فتح نزاع على التسعيرة للطلب #$orderCode",
      actionEn = "Opened quote dispute for order #$orderCode",
    )
  }

  suspend fun submitOrderRating(
    orderCode: String,
    providerName: String,
    serviceSlug: String,
    stars: Int,
    selectedTags: List<String>,
    comment: String,
    customerName: String,
  ): GovernanceActionResult {
    if (stars !in 1..5) {
      return GovernanceActionResult(
        success = false,
        messageAr = "يرجى اختيار تقييم من 1 إلى 5 نجوم.",
        messageEn = "Please select a rating between 1 and 5 stars.",
      )
    }

    val cleanCode = orderCode.trim()
    if (cleanCode.isEmpty()) {
      return GovernanceActionResult(
        success = false,
        messageAr = "رمز الطلب غير صالح.",
        messageEn = "Invalid order code.",
      )
    }

    val cleanComment = comment.trim().take(300)
    val cleanTags = selectedTags.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    val now = System.currentTimeMillis()

    val matchedProvider = db.providerDao().getAllOnce().firstOrNull { p ->
      providerName.contains(p.nameAr, ignoreCase = true) ||
        providerName.contains(p.nameEn, ignoreCase = true) ||
        p.nameAr.contains(providerName, ignoreCase = true)
    }

    val isUpdate = db.withTransaction {
      val previous = db.ratingDao().findByOrderCode(cleanCode)

      db.ratingDao().upsert(
        OrderRatingEntity(
          orderCode = cleanCode,
          providerId = matchedProvider?.id,
          providerName = providerName,
          serviceSlug = serviceSlug,
          stars = stars,
          tagsCsv = cleanTags.joinToString("|"),
          comment = cleanComment,
          createdAtMillis = now,
        ),
      )

      if (matchedProvider != null) {
        val rawUpdated = if (previous == null) {
          ((matchedProvider.rating * 10.0) + stars) / 11.0
        } else {
          ((matchedProvider.rating * 11.0) - previous.stars + stars) / 11.0
        }
        val roundedRating = ((rawUpdated.coerceIn(1.0, 5.0)) * 10.0).roundToInt() / 10.0
        db.providerDao().upsert(
          matchedProvider.copy(
            rating = roundedRating,
            updatedAtMillis = now,
          ),
        )
      }
      previous != null
    }

    val synced = runCatching {
      api?.submitOrderRating(
        orderCode = cleanCode,
        body = OrderRatingSubmitDto(stars = stars, tags = cleanTags, comment = cleanComment),
      )?.isSuccessful == true
    }.getOrDefault(false)

    insertAuditLog(
      actor = customerName.ifBlank { "عميل مستعجل" },
      role = "CUSTOMER",
      actionAr = if (isUpdate) {
        "تحديث تقييم الطلب #$cleanCode إلى $stars نجوم ($providerName)"
      } else {
        "تقييم الطلب #$cleanCode بـ $stars نجوم ($providerName)"
      },
      actionEn = if (isUpdate) {
        "Updated rating for #$cleanCode to $stars★ ($providerName)"
      } else {
        "Submitted $stars★ review for #$cleanCode ($providerName)"
      },
    )

    return GovernanceActionResult(
      success = true,
      messageAr = if (isUpdate) {
        "تم تحديث تقييمك للطلب #$cleanCode ($stars نجوم)"
      } else {
        "شكراً لتقييمك! تم حفظ تقييم الطلب #$cleanCode ($stars نجوم)"
      },
      messageEn = if (isUpdate) {
        "Updated your $stars★ review for #$cleanCode"
      } else {
        "Thank you! Your $stars★ review for #$cleanCode was saved"
      },
      syncedRemotely = synced,
    )
  }

  suspend fun updatePlatformSettings(
    commissionPct: Int,
    slaLateCreditPct: Int,
    dispatchWaveSeconds: Int,
    actorRole: AdminRbacRole,
  ): GovernanceActionResult {
    if (!actorRole.canUpdateSettings) {
      return GovernanceActionResult(
        success = false,
        messageAr = "صلاحية ${actorRole.titleAr} لا تسمح بتعديل إعدادات العمولات والمؤقت.",
        messageEn = "Role ${actorRole.titleEn} cannot modify commission or SLA settings.",
      )
    }

    val current = db.platformSettingsDao().getOnce()
      ?: PlatformSettingsEntity(1, 15, 10, 60, 15)
    val next = current.copy(
      commissionPct = commissionPct.coerceIn(1, 40),
      slaLateCreditPct = slaLateCreditPct.coerceIn(0, 50),
      dispatchWaveSeconds = dispatchWaveSeconds.coerceIn(15, 180),
    )
    db.platformSettingsDao().upsert(next)

    val synced = runCatching {
      api?.updatePlatformSettings(
        PlatformSettingsUpdateDto(
          defaultCommissionPct = next.commissionPct,
          slaLateCreditPct = next.slaLateCreditPct,
          dispatchWaveSeconds = next.dispatchWaveSeconds,
        ),
      )?.isSuccessful == true
    }.getOrDefault(false)

    insertAuditLog(
      actor = actorNameForRole(actorRole),
      role = actorRole.name,
      actionAr = "تحديث الإعدادات: العمولة ${next.commissionPct}% • تعويض التأخير ${next.slaLateCreditPct}% • الموجة ${next.dispatchWaveSeconds}ث",
      actionEn = "Updated settings: commission ${next.commissionPct}% • SLA credit ${next.slaLateCreditPct}% • wave ${next.dispatchWaveSeconds}s",
    )

    return GovernanceActionResult(
      success = true,
      messageAr = "تم حفظ إعدادات المنصة بنجاح",
      messageEn = "Platform settings saved",
      syncedRemotely = synced,
    )
  }

  private suspend fun insertAuditLog(
    actor: String,
    role: String,
    actionAr: String,
    actionEn: String,
  ) {
    val now = System.currentTimeMillis()
    db.auditLogDao().insert(
      AuditLogEntity(
        id = "aud_$now",
        actor = actor,
        role = role,
        actionAr = actionAr,
        actionEn = actionEn,
        timestampLabel = currentClockLabel(),
        createdAtMillis = now,
      ),
    )
  }

  private fun actorNameForRole(role: AdminRbacRole): String = when (role) {
    AdminRbacRole.SUPER_ADMIN -> "سارة (Super Admin)"
    AdminRbacRole.OPS_REVIEWER -> "فيصل (Ops)"
    AdminRbacRole.FINANCE -> "ريم (Finance)"
    AdminRbacRole.SUPPORT -> "طلال (Support)"
  }

  private fun currentClockLabel(): String {
    val fmt = SimpleDateFormat("HH:mm", Locale.US)
    return "الآن ${fmt.format(Date())}"
  }

  companion object {
    fun loadMysqlSchemaPreview(context: Context): String {
      return runCatching {
        context.assets.open("mysql/V1__mostajel_mysql_schema.sql").bufferedReader().use { it.readText() }
      }.getOrElse { "-- Unable to load MySQL schema preview: ${it.message}" }
    }
  }
}
