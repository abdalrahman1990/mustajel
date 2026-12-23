package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface MostajelApiService {
  // Authentication, Client/Provider Account Registration & MySQL Session Auth
  @POST("auth/otp/request")
  suspend fun requestOtp(@Body body: OtpRequestDto): Response<OtpChallengeResponseDto>

  @POST("auth/otp/verify")
  suspend fun verifyOtp(@Body body: OtpVerifyDto): Response<AuthSessionResponseDto>

  @POST("auth/register/client")
  suspend fun registerClientAccount(@Body body: ClientRegisterDto): Response<AccountAuthSessionDto>

  @POST("auth/register/provider")
  suspend fun registerProviderAccount(@Body body: ProviderRegisterDto): Response<AccountAuthSessionDto>

  @GET("auth/me")
  suspend fun getCurrentSession(): Response<AccountProfileDto>

  @POST("auth/logout")
  suspend fun logoutSession(): Response<Unit>

  @GET("client/profile")
  suspend fun getClientProfile(): Response<AccountProfileDto>

  @PATCH("client/profile")
  suspend fun updateClientProfile(@Body body: ClientProfileUpdateDto): Response<AccountProfileDto>

  @GET("provider/me/authorization")
  suspend fun getMyProviderAuthorization(): Response<AccountProfileDto>

  @PATCH("users/me/fcm-token")
  suspend fun registerPushToken(@Body body: PushTokenRegisterDto): Response<Unit>

  // Public Service Catalog
  @GET("services")
  suspend fun getServices(@Query("active") activeOnly: Boolean? = null): Response<List<ServiceCatalogDto>>

  // Admin Provider Approval Flow (RBAC)
  @POST("admin/providers/{id}/decision")
  suspend fun decideProvider(
    @Path("id") providerId: String,
    @Body body: AdminProviderDecisionDto,
  ): Response<Unit>

  // Admin Dynamic Service Builder
  @POST("admin/services")
  suspend fun createService(@Body body: AdminServiceCreateDto): Response<ServiceCatalogDto>

  @PATCH("admin/services/{slug}")
  suspend fun toggleService(
    @Path("slug") slug: String,
    @Body body: Map<String, Boolean>,
  ): Response<ServiceCatalogDto>

  // Admin Disputes & Settings
  @POST("admin/disputes/{id}/resolve")
  suspend fun resolveDispute(
    @Path("id") disputeId: String,
    @Body body: AdminDisputeResolveDto,
  ): Response<Unit>

  @PATCH("admin/settings")
  suspend fun updatePlatformSettings(@Body body: PlatformSettingsUpdateDto): Response<Unit>

  @GET("admin/audit-logs")
  suspend fun getAuditLogs(): Response<List<AuditLogDto>>

  // Customer Post-Completion Rating & Review
  @POST("orders/{orderCode}/rating")
  suspend fun submitOrderRating(
    @Path("orderCode") orderCode: String,
    @Body body: OrderRatingSubmitDto,
  ): Response<Unit>

  // Saudi Riyal (SAR) Escrow Wallet & Mada / Apple Pay Gateway
  @POST("payments/authorize")
  suspend fun authorizeGatewayPayment(
    @Body body: GatewayAuthorizeRequestDto,
  ): Response<GatewayAuthorizeResponseDto>

  @POST("escrow/holds")
  suspend fun createEscrowHold(
    @Body body: EscrowHoldRequestDto,
  ): Response<EscrowActionResponseDto>

  @POST("escrow/{orderCode}/release")
  suspend fun releaseEscrowHold(
    @Path("orderCode") orderCode: String,
  ): Response<EscrowActionResponseDto>

  @POST("escrow/{orderCode}/refund")
  suspend fun refundEscrowHold(
    @Path("orderCode") orderCode: String,
  ): Response<EscrowActionResponseDto>

  // Real-Time Saudi Fleet Tracking (Rust/Laravel Dispatch Service parity)
  @GET("dispatch/active-providers")
  suspend fun getActiveProvidersTelemetry(
    @Query("region") region: String? = null,
    @Query("status") status: String? = null,
  ): Response<ActiveProvidersRemoteResponseDto>
}

object ApiClientFactory {
  fun configuredBaseUrl(): String = BuildConfig.MOSTAJEL_API_BASE_URL.trim()

  fun isRemoteApiConfigured(): Boolean {
    val url = configuredBaseUrl()
    if (url.startsWith("https://")) return true
    return BuildConfig.DEBUG && (
      url.startsWith("http://10.0.2.2") ||
        url.startsWith("http://localhost") ||
        url.startsWith("http://127.0.0.1")
      )
  }

  fun createServiceOrNull(tokenProvider: () -> String? = { null }): MostajelApiService? {
    if (!isRemoteApiConfigured()) return null
    val rawUrl = configuredBaseUrl()
    val normalizedUrl = if (rawUrl.endsWith("/")) rawUrl else "$rawUrl/"

    val authInterceptor = Interceptor { chain ->
      val builder = chain.request().newBuilder()
        .addHeader("X-Client-Platform", "android")
      tokenProvider()?.takeIf { it.isNotBlank() }?.let { token ->
        builder.addHeader("Authorization", "Bearer $token")
      }
      chain.proceed(builder.build())
    }

    val logging = HttpLoggingInterceptor().apply {
      level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
    }

    val client = OkHttpClient.Builder()
      .addInterceptor(authInterceptor)
      .addInterceptor(logging)
      .connectTimeout(12, TimeUnit.SECONDS)
      .readTimeout(15, TimeUnit.SECONDS)
      .build()

    val moshi = Moshi.Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()

    return Retrofit.Builder()
      .baseUrl(normalizedUrl)
      .client(client)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(MostajelApiService::class.java)
  }
}
