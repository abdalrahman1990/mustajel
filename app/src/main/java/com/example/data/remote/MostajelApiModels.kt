package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OtpRequestDto(
  @Json(name = "phone_e164") val phoneE164: String,
)

@JsonClass(generateAdapter = true)
data class OtpChallengeResponseDto(
  @Json(name = "challenge_id") val challengeId: String,
  @Json(name = "ttl_sec") val ttlSec: Int,
  @Json(name = "retry_after_sec") val retryAfterSec: Int,
  @Json(name = "remaining_requests") val remainingRequests: Int,
)

@JsonClass(generateAdapter = true)
data class OtpVerifyDto(
  @Json(name = "challenge_id") val challengeId: String,
  @Json(name = "phone_e164") val phoneE164: String,
  @Json(name = "otp_code") val otpCode: String,
)

@JsonClass(generateAdapter = true)
data class AuthSessionResponseDto(
  @Json(name = "access_token") val accessToken: String,
  @Json(name = "refresh_token") val refreshToken: String,
  @Json(name = "role") val role: String,
  @Json(name = "provider_status") val providerStatus: String? = null,
)

@JsonClass(generateAdapter = true)
data class ServiceCatalogDto(
  @Json(name = "id") val id: String,
  @Json(name = "slug") val slug: String,
  @Json(name = "name_ar") val nameAr: String,
  @Json(name = "name_en") val nameEn: String,
  @Json(name = "base_inspection_fee") val baseInspectionFee: Int,
  @Json(name = "per_km_rate") val perKmRate: Int,
  @Json(name = "default_eta_mins") val defaultEtaMins: Int,
  @Json(name = "commission_pct") val commissionPct: Int,
  @Json(name = "is_active") val isActive: Boolean,
  @Json(name = "requires_dropoff") val requiresDropoff: Boolean = false,
  @Json(name = "requires_before_after_photos") val requiresPhotos: Boolean = false,
  @Json(name = "requires_slots_and_bag") val requiresLaundryBag: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class AdminServiceCreateDto(
  @Json(name = "slug") val slug: String,
  @Json(name = "name_ar") val nameAr: String,
  @Json(name = "name_en") val nameEn: String,
  @Json(name = "base_inspection_fee") val baseInspectionFee: Int,
  @Json(name = "per_km_rate") val perKmRate: Int,
  @Json(name = "commission_pct") val commissionPct: Int,
  @Json(name = "default_eta_mins") val defaultEtaMins: Int,
  @Json(name = "is_active") val isActive: Boolean = true,
  @Json(name = "requires_dropoff") val requiresDropoff: Boolean = false,
  @Json(name = "requires_before_after_photos") val requiresPhotos: Boolean = false,
  @Json(name = "requires_slots_and_bag") val requiresLaundryBag: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class AdminProviderDecisionDto(
  @Json(name = "decision") val decision: String, // APPROVE | REJECT | NEEDS_INFO | SUSPEND
  @Json(name = "notes") val notes: String,
)

@JsonClass(generateAdapter = true)
data class AdminDisputeResolveDto(
  @Json(name = "refund_amount_sar") val refundAmountSar: Int,
  @Json(name = "resolution_note") val resolutionNote: String,
)

@JsonClass(generateAdapter = true)
data class PlatformSettingsUpdateDto(
  @Json(name = "default_commission_pct") val defaultCommissionPct: Int,
  @Json(name = "sla_late_credit_pct") val slaLateCreditPct: Int,
  @Json(name = "dispatch_wave_seconds") val dispatchWaveSeconds: Int,
)

@JsonClass(generateAdapter = true)
data class AuditLogDto(
  @Json(name = "id") val id: String,
  @Json(name = "actor") val actor: String,
  @Json(name = "role") val role: String,
  @Json(name = "action_ar") val actionAr: String,
  @Json(name = "action_en") val actionEn: String,
  @Json(name = "created_at") val createdAt: String,
)

@JsonClass(generateAdapter = true)
data class PushTokenRegisterDto(
  @Json(name = "fcm_token") val fcmToken: String,
  @Json(name = "platform") val platform: String = "android",
  @Json(name = "preferred_lang") val preferredLang: String = "ar",
)

@JsonClass(generateAdapter = true)
data class ClientRegisterDto(
  @Json(name = "full_name") val fullName: String,
  @Json(name = "phone_e164") val phoneE164: String,
  @Json(name = "email") val email: String? = null,
  @Json(name = "city") val city: String = "Riyadh",
  @Json(name = "preferred_lang") val preferredLang: String = "ar",
  @Json(name = "otp_code") val otpCode: String,
)

@JsonClass(generateAdapter = true)
data class ProviderRegisterDto(
  @Json(name = "full_name") val fullName: String,
  @Json(name = "display_name_ar") val displayNameAr: String,
  @Json(name = "display_name_en") val displayNameEn: String,
  @Json(name = "phone_e164") val phoneE164: String,
  @Json(name = "provider_type") val providerType: String = "INDIVIDUAL", // INDIVIDUAL | COMPANY
  @Json(name = "city") val city: String = "Riyadh",
  @Json(name = "service_slugs") val serviceSlugs: List<String>,
  @Json(name = "base_price_sar") val basePriceSar: Int,
  @Json(name = "estimated_arrival_mins") val estimatedArrivalMins: Int,
  @Json(name = "commercial_reg_no") val commercialRegNo: String? = null,
  @Json(name = "kyc_doc_refs") val kycDocRefs: List<String> = emptyList(),
  @Json(name = "otp_code") val otpCode: String,
)

@JsonClass(generateAdapter = true)
data class AccountProfileDto(
  @Json(name = "user_id") val userId: String,
  @Json(name = "account_type") val accountType: String, // CLIENT | PROVIDER | ADMIN
  @Json(name = "full_name") val fullName: String,
  @Json(name = "phone_e164") val phoneE164: String,
  @Json(name = "email") val email: String? = null,
  @Json(name = "city") val city: String = "Riyadh",
  @Json(name = "can_book_orders") val canBookOrders: Boolean = true,
  @Json(name = "can_accept_jobs") val canAcceptJobs: Boolean = false,
  @Json(name = "provider_id") val providerId: String? = null,
  @Json(name = "provider_status") val providerStatus: String? = null,
  @Json(name = "authorization_notes") val authorizationNotes: String? = null,
)

@JsonClass(generateAdapter = true)
data class AccountAuthSessionDto(
  @Json(name = "access_token") val accessToken: String,
  @Json(name = "refresh_token") val refreshToken: String,
  @Json(name = "expires_at") val expiresAt: String? = null,
  @Json(name = "account") val account: AccountProfileDto,
)

@JsonClass(generateAdapter = true)
data class ClientProfileUpdateDto(
  @Json(name = "full_name") val fullName: String,
  @Json(name = "email") val email: String? = null,
  @Json(name = "city") val city: String,
  @Json(name = "default_address_ar") val defaultAddressAr: String? = null,
  @Json(name = "default_address_en") val defaultAddressEn: String? = null,
)

@JsonClass(generateAdapter = true)
data class OrderRatingSubmitDto(
  @Json(name = "stars") val stars: Int,
  @Json(name = "tags") val tags: List<String> = emptyList(),
  @Json(name = "comment") val comment: String = "",
)

@JsonClass(generateAdapter = true)
data class GatewayAuthorizeRequestDto(
  @Json(name = "amount_sar") val amountSar: Double,
  @Json(name = "currency") val currency: String = "SAR",
  @Json(name = "payment_method") val paymentMethod: String,
  @Json(name = "masked_instrument") val maskedInstrument: String,
  @Json(name = "card_network") val cardNetwork: String = "MADA",
  @Json(name = "apple_pay_merchant_id") val applePayMerchantId: String? = null,
  @Json(name = "idempotency_key") val idempotencyKey: String,
)

@JsonClass(generateAdapter = true)
data class GatewayAuthorizeResponseDto(
  @Json(name = "authorized") val authorized: Boolean,
  @Json(name = "gateway_ref") val gatewayRef: String,
  @Json(name = "status") val status: String = "AUTHORIZED",
  @Json(name = "message") val message: String? = null,
)

@JsonClass(generateAdapter = true)
data class EscrowHoldRequestDto(
  @Json(name = "order_code") val orderCode: String,
  @Json(name = "amount_sar") val amountSar: Double,
  @Json(name = "platform_fee_sar") val platformFeeSar: Double,
  @Json(name = "provider_net_sar") val providerNetSar: Double,
  @Json(name = "payment_method") val paymentMethod: String,
  @Json(name = "gateway_ref") val gatewayRef: String,
)

@JsonClass(generateAdapter = true)
data class EscrowActionResponseDto(
  @Json(name = "order_code") val orderCode: String,
  @Json(name = "status") val status: String,
  @Json(name = "gateway_ref") val gatewayRef: String? = null,
)


