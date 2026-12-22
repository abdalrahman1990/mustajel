package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ui.model.AuditLogUi
import com.example.ui.model.DisputeUi
import com.example.ui.model.EscrowHoldUi
import com.example.ui.model.EscrowStatus
import com.example.ui.model.OrderRatingUi
import com.example.ui.model.ProviderApplicationUi
import com.example.ui.model.ProviderStatus
import com.example.ui.model.ServiceCategoryUi
import com.example.ui.model.WalletTxUi

@Entity(tableName = "service_categories")
data class ServiceCategoryEntity(
  @PrimaryKey val id: String,
  val slug: String,
  val nameAr: String,
  val nameEn: String,
  val baseFeeSar: Int,
  val perKmSar: Int,
  val etaMins: Int,
  val commissionPct: Int,
  val isActive: Boolean,
  val requiresDropoff: Boolean,
  val requiresPhotos: Boolean,
  val requiresLaundryBag: Boolean,
  val sortOrder: Int,
) {
  fun toUi() = ServiceCategoryUi(
    id = id,
    slug = slug,
    nameAr = nameAr,
    nameEn = nameEn,
    baseFeeSar = baseFeeSar,
    perKmSar = perKmSar,
    etaMins = etaMins,
    commissionPct = commissionPct,
    isActive = isActive,
    requiresDropoff = requiresDropoff,
    requiresPhotos = requiresPhotos,
    requiresLaundryBag = requiresLaundryBag,
  )

  companion object {
    fun fromUi(ui: ServiceCategoryUi, sortOrder: Int) = ServiceCategoryEntity(
      id = ui.id,
      slug = ui.slug,
      nameAr = ui.nameAr,
      nameEn = ui.nameEn,
      baseFeeSar = ui.baseFeeSar,
      perKmSar = ui.perKmSar,
      etaMins = ui.etaMins,
      commissionPct = ui.commissionPct,
      isActive = ui.isActive,
      requiresDropoff = ui.requiresDropoff,
      requiresPhotos = ui.requiresPhotos,
      requiresLaundryBag = ui.requiresLaundryBag,
      sortOrder = sortOrder,
    )
  }
}

@Entity(tableName = "provider_applications")
data class ProviderApplicationEntity(
  @PrimaryKey val id: String,
  val nameAr: String,
  val nameEn: String,
  val typeLabelAr: String,
  val typeLabelEn: String,
  val servicesAr: String,
  val servicesEn: String,
  val serviceSlugsCsv: String,
  val distanceKm: Double,
  val estimatedArrivalMins: Int,
  val basePriceSar: Int,
  val isOnline: Boolean,
  val docsCount: Int,
  val rating: Double,
  val statusName: String,
  val note: String,
  val updatedAtMillis: Long,
  val lat: Double = 24.7180,
  val lng: Double = 46.6780,
  val districtAr: String = "حي العليا، الرياض",
  val districtEn: String = "Al Olaya, Riyadh",
) {
  fun toUi() = ProviderApplicationUi(
    id = id,
    nameAr = nameAr,
    nameEn = nameEn,
    typeLabelAr = typeLabelAr,
    typeLabelEn = typeLabelEn,
    servicesAr = servicesAr,
    servicesEn = servicesEn,
    serviceSlugs = serviceSlugsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    distanceKm = distanceKm,
    estimatedArrivalMins = estimatedArrivalMins,
    basePriceSar = basePriceSar,
    isOnline = isOnline,
    docsCount = docsCount,
    rating = rating,
    status = ProviderStatus.entries.firstOrNull { it.name == statusName } ?: ProviderStatus.DRAFT,
    note = note,
    lat = lat,
    lng = lng,
    districtAr = districtAr,
    districtEn = districtEn,
  )

  companion object {
    fun fromUi(ui: ProviderApplicationUi, updatedAtMillis: Long = System.currentTimeMillis()) =
      ProviderApplicationEntity(
        id = ui.id,
        nameAr = ui.nameAr,
        nameEn = ui.nameEn,
        typeLabelAr = ui.typeLabelAr,
        typeLabelEn = ui.typeLabelEn,
        servicesAr = ui.servicesAr,
        servicesEn = ui.servicesEn,
        serviceSlugsCsv = ui.serviceSlugs.joinToString(","),
        distanceKm = ui.distanceKm,
        estimatedArrivalMins = ui.estimatedArrivalMins,
        basePriceSar = ui.basePriceSar,
        isOnline = ui.isOnline,
        docsCount = ui.docsCount,
        rating = ui.rating,
        statusName = ui.status.name,
        note = ui.note,
        updatedAtMillis = updatedAtMillis,
        lat = ui.lat,
        lng = ui.lng,
        districtAr = ui.districtAr,
        districtEn = ui.districtEn,
      )
  }
}

@Entity(tableName = "disputes")
data class DisputeEntity(
  @PrimaryKey val id: String,
  val orderCode: String,
  val customerName: String,
  val providerName: String,
  val reasonAr: String,
  val reasonEn: String,
  val amountSar: Int,
  val isResolved: Boolean,
  val resolutionNote: String = "",
) {
  fun toUi() = DisputeUi(
    id = id,
    orderCode = orderCode,
    customerName = customerName,
    providerName = providerName,
    reasonAr = reasonAr,
    reasonEn = reasonEn,
    amountSar = amountSar,
    isResolved = isResolved,
  )
}

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
  @PrimaryKey val id: String,
  val actor: String,
  val role: String,
  val actionAr: String,
  val actionEn: String,
  val timestampLabel: String,
  val createdAtMillis: Long,
) {
  fun toUi() = AuditLogUi(
    id = id,
    actor = actor,
    role = role,
    actionAr = actionAr,
    actionEn = actionEn,
    timestamp = timestampLabel,
  )
}

@Entity(tableName = "platform_settings")
data class PlatformSettingsEntity(
  @PrimaryKey val id: Int = 1,
  val commissionPct: Int,
  val slaLateCreditPct: Int,
  val dispatchWaveSeconds: Int,
  val vatPct: Int,
)

@Entity(tableName = "wallet_account")
data class WalletAccountEntity(
  @PrimaryKey val id: Int = 1,
  val balanceSar: Double,
  val escrowHeldSar: Double = 0.0,
  val providerAvailableSar: Double = 0.0,
  val totalReleasedSar: Double = 0.0,
  val totalRefundedSar: Double = 0.0,
)

@Entity(tableName = "wallet_transactions")
data class WalletTxEntity(
  @PrimaryKey val id: String,
  val titleAr: String,
  val titleEn: String,
  val amountSar: String,
  val isCredit: Boolean,
  val dateLabel: String,
  val createdAtMillis: Long,
  val txCategory: String = "GENERAL", // TOPUP | ESCROW_HOLD | ESCROW_RELEASE | REFUND | SLA_CREDIT | PAYMENT
  val gateway: String = "WALLET", // MADA | APPLE_PAY | CARD | WALLET | CASH
  val gatewayRef: String = "",
  val orderCode: String? = null,
  val escrowStatus: String? = null, // HELD | RELEASED | REFUNDED | DISPUTED
) {
  fun toUi() = WalletTxUi(
    id = id,
    titleAr = titleAr,
    titleEn = titleEn,
    amountSar = amountSar,
    isCredit = isCredit,
    dateLabel = dateLabel,
    txCategory = txCategory,
    gateway = gateway,
    gatewayRef = gatewayRef,
    orderCode = orderCode,
    escrowStatus = escrowStatus?.let { name ->
      EscrowStatus.entries.firstOrNull { it.name == name }
    },
  )
}

@Entity(tableName = "escrow_holds")
data class EscrowHoldEntity(
  @PrimaryKey val id: String,
  val orderCode: String,
  val serviceNameAr: String,
  val serviceNameEn: String,
  val providerName: String,
  val amountSar: Double,
  val platformFeeSar: Double,
  val providerNetSar: Double,
  val paymentMethod: String, // MADA | APPLE_PAY | CARD | WALLET
  val gatewayRef: String,
  val status: String, // HELD | RELEASED | REFUNDED | DISPUTED
  val createdAtMillis: Long,
  val updatedAtMillis: Long,
  val settledAtMillis: Long? = null,
) {
  fun toUi() = EscrowHoldUi(
    id = id,
    orderCode = orderCode,
    serviceNameAr = serviceNameAr,
    serviceNameEn = serviceNameEn,
    providerName = providerName,
    amountSar = amountSar,
    platformFeeSar = platformFeeSar,
    providerNetSar = providerNetSar,
    paymentMethod = paymentMethod,
    gatewayRef = gatewayRef,
    status = EscrowStatus.entries.firstOrNull { it.name == status } ?: EscrowStatus.HELD,
    createdAtMillis = createdAtMillis,
    settledAtMillis = settledAtMillis,
  )
}

enum class AccountType(val labelAr: String, val labelEn: String) {
  CLIENT("حساب عميل", "Client Account"),
  PROVIDER("حساب مقدم خدمة", "Provider Account"),
  ADMIN("حساب إداري", "Admin Account"),
}

data class UserAccountUi(
  val id: String,
  val accountType: AccountType,
  val fullName: String,
  val phoneE164: String,
  val email: String = "",
  val city: String = "Riyadh",
  val isOtpVerified: Boolean = false,
  val canBookOrders: Boolean = true,
  val canAcceptJobs: Boolean = false,
  val providerApprovalStatus: ProviderStatus? = null,
  val linkedProviderId: String? = null,
  val authorizationNotes: String = "",
  val sessionFingerprint: String = "",
  val isActiveSession: Boolean = false,
)

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
  @PrimaryKey val id: String,
  val accountType: String, // CLIENT | PROVIDER | ADMIN
  val fullName: String,
  val phoneE164: String,
  val email: String,
  val city: String,
  val isOtpVerified: Boolean,
  val canBookOrders: Boolean,
  val canAcceptJobs: Boolean,
  val providerApprovalStatus: String, // NONE | DRAFT | UNDER_REVIEW | NEEDS_INFO | APPROVED | REJECTED | SUSPENDED
  val linkedProviderId: String?,
  val authorizationNotes: String,
  val sessionFingerprint: String,
  val isActiveSession: Boolean,
  val createdAtMillis: Long,
  val updatedAtMillis: Long,
) {
  fun toUi(): UserAccountUi {
    val parsedType = AccountType.entries.firstOrNull { it.name == accountType } ?: AccountType.CLIENT
    val parsedStatus = ProviderStatus.entries.firstOrNull { it.name == providerApprovalStatus }
    return UserAccountUi(
      id = id,
      accountType = parsedType,
      fullName = fullName,
      phoneE164 = phoneE164,
      email = email,
      city = city,
      isOtpVerified = isOtpVerified,
      canBookOrders = canBookOrders,
      canAcceptJobs = canAcceptJobs,
      providerApprovalStatus = parsedStatus,
      linkedProviderId = linkedProviderId,
      authorizationNotes = authorizationNotes,
      sessionFingerprint = sessionFingerprint,
      isActiveSession = isActiveSession,
    )
  }
}

@Entity(tableName = "order_ratings")
data class OrderRatingEntity(
  @PrimaryKey val orderCode: String,
  val providerId: String?,
  val providerName: String,
  val serviceSlug: String,
  val stars: Int,
  val tagsCsv: String,
  val comment: String,
  val createdAtMillis: Long,
) {
  fun toUi() = OrderRatingUi(
    orderCode = orderCode,
    providerId = providerId,
    providerName = providerName,
    serviceSlug = serviceSlug,
    stars = stars,
    tags = tagsCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() },
    comment = comment,
    createdAtMillis = createdAtMillis,
  )
}

