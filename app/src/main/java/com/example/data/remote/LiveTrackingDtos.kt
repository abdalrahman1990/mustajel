package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Checks whether a real Google Maps SDK for Android API key was provided
 * via the AI Studio Secrets panel (`.env` -> `BuildConfig.MAPS_API_KEY`).
 */
object GoogleMapsConfig {
  fun apiKey(): String = BuildConfig.MAPS_API_KEY.trim()

  fun isLiveMapsKeyConfigured(): Boolean {
    val key = apiKey()
    if (key.length < 20) return false
    val upper = key.uppercase()
    if (upper.contains("SANDBOX") ||
      upper.contains("PLACEHOLDER") ||
      upper.contains("DEFAULT") ||
      upper.contains("YOUR_") ||
      upper.contains("CHANGE_ME")
    ) {
      return false
    }
    return true
  }
}

@JsonClass(generateAdapter = true)
data class ActiveProviderTelemetryRemoteDto(
  @Json(name = "provider_id") val providerId: Long,
  @Json(name = "display_name_ar") val displayNameAr: String,
  @Json(name = "display_name_en") val displayNameEn: String,
  @Json(name = "provider_type") val providerType: String,
  @Json(name = "phone_e164") val phoneE164: String = "",
  @Json(name = "city") val city: String = "Riyadh",
  @Json(name = "region_hub") val regionHub: String = "RIYADH",
  @Json(name = "approval_status") val approvalStatus: String = "APPROVED",
  @Json(name = "is_online") val isOnline: Boolean = true,
  @Json(name = "operational_status") val operationalStatus: String = "AVAILABLE",
  @Json(name = "lat") val lat: Double,
  @Json(name = "lng") val lng: Double,
  @Json(name = "heading_deg") val headingDeg: Int = 0,
  @Json(name = "location_updated_at_utc") val locationUpdatedAtUtc: String = "",
  @Json(name = "rating_avg") val ratingAvg: Double = 4.9,
  @Json(name = "active_jobs_count") val activeJobsCount: Int = 0,
)

@JsonClass(generateAdapter = true)
data class ActiveProvidersRemoteResponseDto(
  @Json(name = "generated_at_utc") val generatedAtUtc: String = "",
  @Json(name = "total_active_providers") val totalActiveProviders: Int = 0,
  @Json(name = "available_count") val availableCount: Int = 0,
  @Json(name = "on_job_count") val onJobCount: Int = 0,
  @Json(name = "providers") val providers: List<ActiveProviderTelemetryRemoteDto> = emptyList(),
)
