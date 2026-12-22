package com.example.ui.model

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AccountType
import com.example.data.local.MostajelDatabase
import com.example.data.local.OnboardingPreferences
import com.example.data.local.UserAccountUi
import com.example.data.remote.ApiClientFactory
import com.example.data.repository.AdminRbacRole
import com.example.data.repository.MostajelGovernanceRepository
import com.example.data.repository.OtpRateLimiter
import com.example.domain.DemandZoneCategory
import com.example.domain.GeoCalculator
import com.example.domain.OrderLifecycleEngine
import com.example.domain.RiyadhPlace
import com.example.domain.RiyadhPlacesCatalog
import com.example.domain.SaudiDemandHeatmapCatalog
import com.example.notifications.MostajelNotificationHelper
import com.example.notifications.MostajelPushEvent
import com.example.notifications.MostajelPushEventBus
import com.example.notifications.PushPayloadParser
import com.example.ui.i18n.AppLang
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppRole { CUSTOMER, PROVIDER }

enum class ProviderStatus(val labelAr: String, val labelEn: String) {
  DRAFT("مسودة", "Draft"),
  UNDER_REVIEW("قيد المراجعة", "Under Review"),
  NEEDS_INFO("مطلوب استكمال", "Needs Info"),
  APPROVED("معتمد", "Approved"),
  REJECTED("مرفوض", "Rejected"),
  SUSPENDED("موقوف", "Suspended"),
}

enum class OrderStatus(val labelAr: String, val labelEn: String) {
  NEW("جديد", "New"),
  ACCEPTED("مقبول", "Accepted"),
  ON_THE_WAY("في الطريق", "On the Way"),
  INSPECTING("جاري الفحص", "Inspecting"),
  AWAITING_PRICE_APPROVAL("بانتظار اعتماد السعر", "Awaiting Price Approval"),
  IN_PROGRESS("قيد التنفيذ", "In Progress"),
  COMPLETED("مكتمل", "Completed"),
  CANCELLED("ملغي", "Cancelled"),
  DISPUTED("نزاع", "Disputed"),
}

enum class UiPreviewMode { CONTENT, LOADING, EMPTY, ERROR }

data class OtpUiStatus(
  val isError: Boolean = false,
  val isVerified: Boolean = false,
  val normalizedPhoneE164: String? = null,
  val messageAr: String = "",
  val messageEn: String = "",
)

data class ServiceCategoryUi(
  val id: String,
  val slug: String,
  val nameAr: String,
  val nameEn: String,
  val baseFeeSar: Int,
  val perKmSar: Int = 0,
  val etaMins: Int,
  val commissionPct: Int,
  val isActive: Boolean,
  val requiresDropoff: Boolean = false,
  val requiresPhotos: Boolean = false,
  val requiresLaundryBag: Boolean = false,
)

data class ProviderApplicationUi(
  val id: String,
  val nameAr: String,
  val nameEn: String,
  val typeLabelAr: String,
  val typeLabelEn: String,
  val servicesAr: String,
  val servicesEn: String,
  val serviceSlugs: List<String>,
  val distanceKm: Double,
  val estimatedArrivalMins: Int,
  val basePriceSar: Int,
  val isOnline: Boolean,
  val docsCount: Int,
  val rating: Double,
  val status: ProviderStatus,
  val note: String = "",
  val lat: Double = 24.7180,
  val lng: Double = 46.6780,
  val districtAr: String = "حي العليا، الرياض",
  val districtEn: String = "Al Olaya, Riyadh",
)

data class QuoteLineItemUi(
  val titleAr: String,
  val titleEn: String,
  val amountSar: Int,
)

data class OrderSummaryUi(
  val code: String,
  val serviceSlug: String,
  val serviceNameAr: String,
  val serviceNameEn: String,
  val customerName: String,
  val providerName: String,
  val addressAr: String,
  val addressEn: String,
  val dropoffAr: String? = null,
  val dropoffEn: String? = null,
  val distanceKm: Double? = null,
  val status: OrderStatus,
  val etaMins: Int,
  val radiusKm: Int,
  val estimatedRangeSar: String,
  val finalTotalSar: Int,
  val lateSlaTriggered: Boolean,
  val slaCreditSar: Double,
  val beforePhotosCount: Int = 0,
  val afterPhotosCount: Int = 0,
)

enum class EscrowStatus(val labelAr: String, val labelEn: String) {
  HELD("محجوز بالضمان", "Held in Escrow"),
  RELEASED("تم الإفراج للمزود", "Released to Provider"),
  REFUNDED("مسترد للمحفظة", "Refunded to Wallet"),
  DISPUTED("مجمّد لنزاع", "Frozen for Dispute"),
}

data class EscrowHoldUi(
  val id: String,
  val orderCode: String,
  val serviceNameAr: String,
  val serviceNameEn: String,
  val providerName: String,
  val amountSar: Double,
  val platformFeeSar: Double,
  val providerNetSar: Double,
  val paymentMethod: String,
  val gatewayRef: String,
  val status: EscrowStatus,
  val createdAtMillis: Long = 0L,
  val settledAtMillis: Long? = null,
)

data class WalletTxUi(
  val id: String,
  val titleAr: String,
  val titleEn: String,
  val amountSar: String,
  val isCredit: Boolean,
  val dateLabel: String,
  val txCategory: String = "GENERAL",
  val gateway: String = "WALLET",
  val gatewayRef: String = "",
  val orderCode: String? = null,
  val escrowStatus: EscrowStatus? = null,
)

data class ChatMessageUi(
  val id: String,
  val fromCustomer: Boolean,
  val senderName: String,
  val text: String,
  val time: String,
  val attachmentLabel: String? = null,
)

data class NotificationUi(
  val id: String,
  val titleAr: String,
  val titleEn: String,
  val bodyAr: String,
  val bodyEn: String,
  val time: String,
  val isHighlight: Boolean = false,
  val channelId: String = MostajelNotificationHelper.CHANNEL_ORDER_UPDATES,
  val isEmergency: Boolean = false,
)

data class AuditLogUi(
  val id: String,
  val actor: String,
  val role: String,
  val actionAr: String,
  val actionEn: String,
  val timestamp: String,
)

data class DisputeUi(
  val id: String,
  val orderCode: String,
  val customerName: String,
  val providerName: String,
  val reasonAr: String,
  val reasonEn: String,
  val amountSar: Int,
  val isResolved: Boolean = false,
)

data class OrderRatingUi(
  val orderCode: String,
  val providerId: String? = null,
  val providerName: String,
  val serviceSlug: String,
  val stars: Int,
  val tags: List<String> = emptyList(),
  val comment: String = "",
  val createdAtMillis: Long = 0L,
)

enum class ProviderSearchMethod(val labelAr: String, val labelEn: String) {
  MAP("على الخريطة", "Map Search"),
  LIST("القائمة والفرز", "List & Sort"),
  NAME_AREA("بحث بالاسم", "Name & Area"),
  SMART_MATCH("أسرع مطابقة", "Smart Match"),
}

enum class ProviderSortMode(val labelAr: String, val labelEn: String) {
  NEAREST_AND_FASTEST("الأقرب والأسرع", "Nearest & Fastest"),
  SHORTEST_ETA("أسرع وصول", "Fastest Arrival"),
  HIGHEST_RATING("الأعلى تقييماً", "Highest Rating"),
  LOWEST_PRICE("الأقل سعراً", "Lowest Price"),
}

enum class ProviderTypeFilter(val labelAr: String, val labelEn: String) {
  ALL("الكل", "All"),
  INDIVIDUAL("أفراد", "Individual"),
  COMPANY("شركات", "Company"),
}

enum class MapScopeMode(val labelAr: String, val labelEn: String) {
  LOCAL("نطاق موقعي", "Local Area"),
  SAUDI_ARABIA("مدن السعودية", "Saudi Arabia"),
}

data class MostajelPhase2State(
  val lang: AppLang = AppLang.AR,
  val darkMode: Boolean = false,
  val role: AppRole = AppRole.CUSTOMER,
  val previewMode: UiPreviewMode = UiPreviewMode.CONTENT,
  val phoneInput: String = "55 123 4567",
  val otpInput: String = "482910",
  val otpSent: Boolean = false,
  val otpStatus: OtpUiStatus = OtpUiStatus(),
  val selectedServiceSlug: String = "plumbing",
  val selectedProviderId: String? = null,
  val providerSearchMethod: ProviderSearchMethod = ProviderSearchMethod.MAP,
  val providerSearchQuery: String = "",
  val providerSearchRadiusKm: Int = 10,
  val heatmapEnabled: Boolean = true,
  val heatmapCategory: DemandZoneCategory = DemandZoneCategory.ALL,
  val mapScopeMode: MapScopeMode = MapScopeMode.LOCAL,
  val selectedHotspotId: String? = "riyadh_olaya",
  val providerSortMode: ProviderSortMode = ProviderSortMode.NEAREST_AND_FASTEST,
  val providerTypeFilter: ProviderTypeFilter = ProviderTypeFilter.ALL,
  val filterMinRating48: Boolean = false,
  val filterUnder15Mins: Boolean = false,
  val pickupAddressAr: String = "حي العليا، طريق الملك فهد، الرياض",
  val pickupAddressEn: String = "Al Olaya, King Fahd Rd, Riyadh",
  val pickupLat: Double = 24.7136,
  val pickupLng: Double = 46.6753,
  val dropoffAddressAr: String = "ورشة الشمال لصيانة السيارات، طريق أنس بن مالك",
  val dropoffAddressEn: String = "North Auto Workshop, Anas Bin Malik Rd",
  val dropoffLat: Double = 24.7985,
  val dropoffLng: Double = 46.6250,
  val gpsStatusAr: String? = null,
  val gpsStatusEn: String? = null,
  val laundryPickupSlot: String = "16:00 - 18:00",
  val laundryDeliverySlot: String = "20:00 - 22:00",
  val laundryItemCount: Int = 6,
  val laundryBagCode: String = "BAG-402",
  val services: List<ServiceCategoryUi> = initialServices(),
  val activeOrder: OrderSummaryUi = initialActiveOrder(),
  val orderHistory: List<OrderSummaryUi> = initialOrderHistory(),
  val quoteItems: List<QuoteLineItemUi> = initialQuoteItems(),
  val priceApproved: Boolean = false,
  val beforePhotoUris: List<String> = emptyList(),
  val afterPhotoUris: List<String> = emptyList(),
  val uploadedKycDocs: List<String> = listOf("national_id.jpg", "trade_license.pdf", "vehicle_reg.jpg", "pricing_sheet.pdf"),
  val jobGateErrorAr: String? = null,
  val jobGateErrorEn: String? = null,
  val walletBalanceSar: Double = 65.0,
  val escrowHeldSar: Double = 230.0,
  val providerAvailableSar: Double = 1_190.0,
  val totalEscrowReleasedSar: Double = 1_400.0,
  val totalEscrowRefundedSar: Double = 45.0,
  val escrowHolds: List<EscrowHoldUi> = emptyList(),
  val walletTransactions: List<WalletTxUi> = initialWalletTxs(),
  val useWalletInCheckout: Boolean = true,
  val selectedPaymentMethod: String = "MADA",
  val walletGatewayMethod: String = "MADA",
  val walletGatewayBusy: Boolean = false,
  val walletFeedbackAr: String? = null,
  val walletFeedbackEn: String? = null,
  val walletFeedbackIsError: Boolean = false,
  val selectedRating: Int = 5,
  val orderRatings: Map<String, OrderRatingUi> = emptyMap(),
  val justCompletedOrderCode: String? = null,
  val ratingFeedbackAr: String? = null,
  val ratingFeedbackEn: String? = null,
  val providerWeeklyGrossSar: Int = 3400,
  val chatMessages: List<ChatMessageUi> = initialChat(),
  val notifications: List<NotificationUi> = initialNotifications(),
  val providerOnline: Boolean = true,
  val myProviderStatus: ProviderStatus = ProviderStatus.APPROVED,
  val myProviderEtaMins: Int = 10,
  val incomingOfferVisible: Boolean = true,
  val matchingSecondsRemaining: Int = 60,
  val matchingWave: Int = 1,
  val providerApplications: List<ProviderApplicationUi> = initialProviders(),
  val disputes: List<DisputeUi> = initialDisputes(),
  val auditLogs: List<AuditLogUi> = initialAuditLogs(),
  val globalCommissionPct: Int = 15,
  val slaLateCreditPct: Int = 10,
  val dispatchWaveSeconds: Int = 60,
  val vatPct: Int = 15,
  val activeAdminRole: AdminRbacRole = AdminRbacRole.SUPER_ADMIN,
  val adminFeedbackAr: String? = null,
  val adminFeedbackEn: String? = null,
  val adminFeedbackIsError: Boolean = false,
  val backendConnectedMode: Boolean = ApiClientFactory.isRemoteApiConfigured(),
  val fcmToken: String? = null,
  val firebasePushConfigured: Boolean = false,
  val pushPermissionGranted: Boolean = false,
  val notificationChannels: List<MostajelNotificationHelper.NotificationChannelStatus> = emptyList(),
  val hasCompletedOnboarding: Boolean = true,
  val accounts: List<UserAccountUi> = emptyList(),
  val activeAccount: UserAccountUi? = UserAccountUi(
    id = "acc_client_default",
    accountType = AccountType.CLIENT,
    fullName = "خالد العتيبي",
    phoneE164 = "+966551234567",
    email = "khaled@mostajel.sa",
    city = "Riyadh",
    isOtpVerified = true,
    canBookOrders = true,
    canAcceptJobs = false,
    providerApprovalStatus = null,
    linkedProviderId = null,
    authorizationNotes = "حساب عميل موثق وجاهز للطلب والدفع",
    sessionFingerprint = "msj_cl_96655123",
    isActiveSession = true,
  ),
  val authFeedbackAr: String? = null,
  val authFeedbackEn: String? = null,
  val authFeedbackIsError: Boolean = false,
) {
  val hasActiveProviderFilters: Boolean
    get() = providerTypeFilter != ProviderTypeFilter.ALL ||
      filterMinRating48 ||
      filterUnder15Mins ||
      providerSearchQuery.isNotBlank() ||
      providerSearchRadiusKm != 10

  val isClientAuthorized: Boolean
    get() = activeAccount?.let { it.isOtpVerified && it.canBookOrders } ?: false

  val isProviderAuthorizedForDispatch: Boolean
    get() {
      val acc = activeAccount
      if (acc == null) return false
      return if (acc.accountType == AccountType.PROVIDER) {
        acc.isOtpVerified && acc.canAcceptJobs && myProviderStatus == ProviderStatus.APPROVED
      } else {
        myProviderStatus == ProviderStatus.APPROVED
      }
    }

  /**
   * Computes live distance (Haversine km) and expected arrival ETA (minutes)
   * from the customer's selected pickup coordinates to [provider].
   */
  fun providerWithDynamicGeo(provider: ProviderApplicationUi): ProviderApplicationUi {
    val liveDistKm = GeoCalculator.haversineKm(pickupLat, pickupLng, provider.lat, provider.lng)
    val liveEtaMins = GeoCalculator.estimateArrivalMinutes(liveDistKm)
    return provider.copy(
      distanceKm = liveDistKm,
      estimatedArrivalMins = liveEtaMins,
    )
  }

  /**
   * Returns all APPROVED, online providers offering [selectedServiceSlug] with
   * live distance/ETA relative to pickup, filtered by search query, radius,
   * [providerTypeFilter], [filterMinRating48], and [filterUnder15Mins],
   * then ordered according to [providerSortMode].
   */
  fun sortedProvidersForSelectedService(): List<ProviderApplicationUi> {
    val query = providerSearchQuery.trim().lowercase()
    val eligible = providerApplications
      .asSequence()
      .filter { provider ->
        provider.status == ProviderStatus.APPROVED &&
          provider.isOnline &&
          provider.serviceSlugs.contains(selectedServiceSlug)
      }
      .map { providerWithDynamicGeo(it) }
      .filter { provider ->
        val typeMatches = when (providerTypeFilter) {
          ProviderTypeFilter.ALL -> true
          ProviderTypeFilter.INDIVIDUAL -> provider.typeLabelEn == "Individual"
          ProviderTypeFilter.COMPANY -> provider.typeLabelEn == "Company"
        }
        val ratingMatches = !filterMinRating48 || provider.rating >= 4.8
        val etaMatches = !filterUnder15Mins || provider.estimatedArrivalMins <= 15
        val radiusMatches = providerSearchRadiusKm >= 25 || provider.distanceKm <= providerSearchRadiusKm.toDouble()
        val queryMatches = query.isEmpty() ||
          provider.nameAr.contains(query) ||
          provider.nameEn.lowercase().contains(query) ||
          provider.districtAr.contains(query) ||
          provider.districtEn.lowercase().contains(query) ||
          provider.servicesAr.contains(query) ||
          provider.servicesEn.lowercase().contains(query)

        typeMatches && ratingMatches && etaMatches && radiusMatches && queryMatches
      }
      .toList()

    val comparator = when (providerSortMode) {
      ProviderSortMode.NEAREST_AND_FASTEST ->
        compareBy<ProviderApplicationUi> { (it.distanceKm * 3.0) + it.estimatedArrivalMins }
          .thenBy { it.distanceKm }
          .thenBy { it.estimatedArrivalMins }
      ProviderSortMode.SHORTEST_ETA ->
        compareBy<ProviderApplicationUi> { it.estimatedArrivalMins }
          .thenBy { it.distanceKm }
      ProviderSortMode.HIGHEST_RATING ->
        compareByDescending<ProviderApplicationUi> { it.rating }
          .thenBy { it.estimatedArrivalMins }
      ProviderSortMode.LOWEST_PRICE ->
        compareBy<ProviderApplicationUi> { it.basePriceSar }
          .thenBy { it.estimatedArrivalMins }
    }
    return eligible.sortedWith(comparator)
  }
}

class MostajelPhase2ViewModel(application: Application) : AndroidViewModel(application) {
  private val db = MostajelDatabase.getInstance(application)
  private val repository = MostajelGovernanceRepository(db)
  private val otpRateLimiter = OtpRateLimiter()

  private val _state = MutableStateFlow(
    MostajelPhase2State(
      hasCompletedOnboarding = OnboardingPreferences.isOnboardingCompleted(application),
    ),
  )
  val state: StateFlow<MostajelPhase2State> = _state.asStateFlow()

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
      launch {
        repository.accountsFlow.collect { list ->
          _state.update { it.copy(accounts = list) }
        }
      }
      launch {
        repository.activeAccountFlow.collect { active ->
          _state.update { current ->
            val updatedOrder = if (active != null && active.accountType == AccountType.CLIENT) {
              current.activeOrder.copy(customerName = active.fullName)
            } else {
              current.activeOrder
            }
            val linkedProvider = active?.linkedProviderId?.let { pid ->
              current.providerApplications.firstOrNull { it.id == pid }
            }
            val syncedRole = when (active?.accountType) {
              AccountType.PROVIDER -> AppRole.PROVIDER
              AccountType.CLIENT -> AppRole.CUSTOMER
              AccountType.ADMIN, null -> current.role
            }
            current.copy(
              role = syncedRole,
              activeAccount = active,
              activeOrder = updatedOrder,
              myProviderStatus = linkedProvider?.status ?: active?.providerApprovalStatus ?: current.myProviderStatus,
            )
          }
        }
      }
    }
    viewModelScope.launch {
      repository.servicesFlow.collect { list ->
        if (list.isNotEmpty()) {
          _state.update { it.copy(services = list) }
        }
      }
    }
    viewModelScope.launch {
      repository.providersFlow.collect { list ->
        if (list.isNotEmpty()) {
          _state.update { current ->
            val activeProvId = current.activeAccount?.linkedProviderId ?: "p3"
            val myProvider = list.firstOrNull { it.id == activeProvId } ?: list.firstOrNull { it.id == "p3" }
            current.copy(
              providerApplications = list,
              myProviderStatus = myProvider?.status ?: current.myProviderStatus,
              myProviderEtaMins = myProvider?.estimatedArrivalMins ?: current.myProviderEtaMins,
              providerOnline = myProvider?.isOnline ?: current.providerOnline,
            )
          }
        }
      }
    }
    viewModelScope.launch {
      repository.disputesFlow.collect { list ->
        if (list.isNotEmpty()) {
          _state.update { it.copy(disputes = list) }
        }
      }
    }
    viewModelScope.launch {
      repository.auditLogsFlow.collect { list ->
        if (list.isNotEmpty()) {
          _state.update { it.copy(auditLogs = list) }
        }
      }
    }
    viewModelScope.launch {
      repository.platformSettingsFlow.collect { settings ->
        if (settings != null) {
          _state.update {
            it.copy(
              globalCommissionPct = settings.commissionPct,
              slaLateCreditPct = settings.slaLateCreditPct,
              dispatchWaveSeconds = settings.dispatchWaveSeconds,
              vatPct = settings.vatPct,
              matchingSecondsRemaining = settings.dispatchWaveSeconds,
            )
          }
        }
      }
    }
    viewModelScope.launch {
      repository.walletAccountFlow.collect { acct ->
        _state.update {
          it.copy(
            walletBalanceSar = acct.balanceSar,
            escrowHeldSar = acct.escrowHeldSar,
            providerAvailableSar = acct.providerAvailableSar,
            totalEscrowReleasedSar = acct.totalReleasedSar,
            totalEscrowRefundedSar = acct.totalRefundedSar,
          )
        }
      }
    }
    viewModelScope.launch {
      repository.escrowHoldsFlow.collect { holds ->
        _state.update { it.copy(escrowHolds = holds) }
      }
    }
    viewModelScope.launch {
      repository.walletTransactionsFlow.collect { txs ->
        if (txs.isNotEmpty()) {
          _state.update { it.copy(walletTransactions = txs) }
        }
      }
    }
    viewModelScope.launch {
      repository.orderRatingsFlow.collect { ratingsMap ->
        _state.update { it.copy(orderRatings = ratingsMap) }
      }
    }
    MostajelNotificationHelper.ensureNotificationChannels(application)
    refreshPushPermissionStatus()
    MostajelNotificationHelper.syncFcmTokenSafely(application)
    viewModelScope.launch {
      MostajelPushEventBus.firebaseConfigured.collect { configured ->
        _state.update { it.copy(firebasePushConfigured = configured) }
      }
    }
    viewModelScope.launch {
      MostajelPushEventBus.fcmToken.collect { token ->
        _state.update { it.copy(fcmToken = token) }
      }
    }
    viewModelScope.launch {
      MostajelPushEventBus.events.collect { event ->
        applyIncomingPushEvent(event)
      }
    }
  }

  fun refreshPushPermissionStatus() {
    val context = getApplication<Application>()
    val granted = MostajelNotificationHelper.hasPostNotificationPermission(context)
    val channels = MostajelNotificationHelper.readChannelStatuses(context)
    _state.update {
      it.copy(
        pushPermissionGranted = granted,
        notificationChannels = channels,
      )
    }
  }

  fun syncFcmToken() {
    val langCode = if (_state.value.lang == AppLang.AR) "ar" else "en"
    MostajelNotificationHelper.syncFcmTokenSafely(getApplication(), langCode)
  }

  fun simulateIncomingOrderPush() {
    val current = _state.value
    val nextStatus = when (current.activeOrder.status) {
      OrderStatus.NEW -> OrderStatus.ACCEPTED
      OrderStatus.ACCEPTED -> OrderStatus.ON_THE_WAY
      OrderStatus.ON_THE_WAY -> OrderStatus.INSPECTING
      else -> OrderStatus.AWAITING_PRICE_APPROVAL
    }
    val payload = mapOf(
      "type" to "order_status",
      "channel_id" to MostajelNotificationHelper.CHANNEL_ORDER_UPDATES,
      "order_code" to current.activeOrder.code,
      "status" to nextStatus.name,
      "title_ar" to "تحديث فوري للطلب #${current.activeOrder.code}",
      "title_en" to "Live Push: Order #${current.activeOrder.code}",
      "body_ar" to "حالة الطلب الآن: ${nextStatus.labelAr} • ${current.activeOrder.providerName}",
      "body_en" to "Status is now ${nextStatus.labelEn} • ${current.activeOrder.providerName}",
    )
    val event = PushPayloadParser.parse(payload) ?: return
    MostajelPushEventBus.emit(event)
    MostajelNotificationHelper.showPushNotification(
      context = getApplication(),
      event = event,
      isArabic = current.lang == AppLang.AR,
    )
  }

  fun simulateEmergencyDispatchPush() {
    val current = _state.value
    val nextWave = (current.matchingWave + 1).coerceIn(1, 3)
    val nextRadius = when (nextWave) {
      1 -> 5
      2 -> 12
      else -> 20
    }
    val payload = mapOf(
      "type" to "emergency_dispatch",
      "channel_id" to MostajelNotificationHelper.CHANNEL_EMERGENCY_DISPATCH,
      "order_code" to current.activeOrder.code,
      "dispatch_id" to "sos_${nextWave}_${System.currentTimeMillis() % 10000}",
      "severity" to "CRITICAL",
      "service_slug" to "towing",
      "radius_km" to nextRadius.toString(),
      "wave_number" to nextWave.toString(),
      "pickup_summary_ar" to current.pickupAddressAr,
      "pickup_summary_en" to current.pickupAddressEn,
      "title_ar" to "تنبيه طوارئ عاجل #${current.activeOrder.code}",
      "title_en" to "Emergency Dispatch Alert #${current.activeOrder.code}",
      "body_ar" to "طلب إنقاذ عاجل (موجة #$nextWave • نطاق ${nextRadius} كم) — ${current.pickupAddressAr}",
      "body_en" to "Urgent SOS dispatch (Wave #$nextWave • ${nextRadius} km radius) — ${current.pickupAddressEn}",
      "target_route" to "pr_radar",
    )
    val event = PushPayloadParser.parse(payload) ?: return
    MostajelPushEventBus.emit(event)
    MostajelNotificationHelper.showPushNotification(
      context = getApplication(),
      event = event,
      isArabic = current.lang == AppLang.AR,
    )
  }

  fun simulateIncomingChatPush() {
    val current = _state.value
    val payload = mapOf(
      "type" to "chat_message",
      "channel_id" to MostajelNotificationHelper.CHANNEL_CHAT_MESSAGES,
      "order_code" to current.activeOrder.code,
      "sender_name" to current.activeOrder.providerName.substringBefore(" —"),
      "from_customer" to "false",
      "message" to if (current.lang == AppLang.AR) {
        "أنا عند البوابة الرئيسية الآن، سأبدأ الفحص فوراً."
      } else {
        "I am at the main gate now, starting inspection."
      },
    )
    val event = PushPayloadParser.parse(payload) ?: return
    MostajelPushEventBus.emit(event)
    MostajelNotificationHelper.showPushNotification(
      context = getApplication(),
      event = event,
      isArabic = current.lang == AppLang.AR,
    )
  }

  private var fcmEventSeq = 0L

  private fun nextFcmId(prefix: String): String {
    fcmEventSeq += 1L
    return "${prefix}_${System.nanoTime()}_$fcmEventSeq"
  }

  private fun applyIncomingPushEvent(event: MostajelPushEvent) {
    when (event) {
      is MostajelPushEvent.OrderStatusUpdated -> {
        _state.update { current ->
          val notif = NotificationUi(
            id = nextFcmId("fcm_order"),
            titleAr = event.titleAr,
            titleEn = event.titleEn,
            bodyAr = event.bodyAr,
            bodyEn = event.bodyEn,
            time = if (current.lang == AppLang.AR) "الآن • FCM" else "Now • FCM",
            isHighlight = true,
            channelId = event.channelId,
            isEmergency = event.isEmergency,
          )
          val updatedOrder = if (event.orderCode == current.activeOrder.code) {
            current.activeOrder.copy(
              status = event.newStatus,
              lateSlaTriggered = current.activeOrder.lateSlaTriggered || event.slaCreditSar > 0.0,
              slaCreditSar = if (event.slaCreditSar > 0.0) event.slaCreditSar else current.activeOrder.slaCreditSar,
            )
          } else {
            current.activeOrder
          }
          current.copy(
            activeOrder = updatedOrder,
            notifications = listOf(notif) + current.notifications,
          )
        }
      }
      is MostajelPushEvent.EmergencyDispatchAlert -> {
        _state.update { current ->
          val notif = NotificationUi(
            id = nextFcmId("fcm_sos"),
            titleAr = event.titleAr,
            titleEn = event.titleEn,
            bodyAr = event.bodyAr,
            bodyEn = event.bodyEn,
            time = if (current.lang == AppLang.AR) "طوارئ • الآن" else "SOS • Now",
            isHighlight = true,
            channelId = event.channelId,
            isEmergency = true,
          )
          val updatedOrder = if (event.orderCode == current.activeOrder.code) {
            current.activeOrder.copy(radiusKm = event.radiusKm)
          } else {
            current.activeOrder
          }
          current.copy(
            activeOrder = updatedOrder,
            incomingOfferVisible = true,
            matchingWave = event.waveNumber,
            notifications = listOf(notif) + current.notifications,
          )
        }
      }
      is MostajelPushEvent.ChatMessageReceived -> {
        _state.update { current ->
          val msg = ChatMessageUi(
            id = nextFcmId("m_fcm"),
            fromCustomer = event.fromCustomer,
            senderName = event.senderName,
            text = event.text,
            time = if (current.lang == AppLang.AR) "الآن" else "Now",
            attachmentLabel = event.attachmentLabel,
          )
          val notif = NotificationUi(
            id = nextFcmId("fcm_chat"),
            titleAr = event.titleAr,
            titleEn = event.titleEn,
            bodyAr = event.text,
            bodyEn = event.text,
            time = if (current.lang == AppLang.AR) "الآن • محادثة FCM" else "Now • FCM Chat",
            isHighlight = true,
            channelId = event.channelId,
            isEmergency = false,
          )
          current.copy(
            chatMessages = current.chatMessages + msg,
            notifications = listOf(notif) + current.notifications,
          )
        }
      }
    }
  }

  fun completeFirstInstallOnboarding() {
    OnboardingPreferences.setOnboardingCompleted(getApplication(), true)
    _state.update { it.copy(hasCompletedOnboarding = true) }
  }

  fun toggleLang() {
    _state.update { it.copy(lang = if (it.lang == AppLang.AR) AppLang.EN else AppLang.AR) }
  }

  fun toggleDarkMode() {
    _state.update { it.copy(darkMode = !it.darkMode) }
  }

  fun switchRole(role: AppRole) {
    _state.update { it.copy(role = role) }
  }

  fun setPreviewMode(mode: UiPreviewMode) {
    _state.update { it.copy(previewMode = mode) }
  }

  fun updatePhone(phone: String) {
    _state.update { it.copy(phoneInput = phone) }
  }

  fun sendOtp() {
    when (val res = otpRateLimiter.requestOtp(_state.value.phoneInput)) {
      is OtpRateLimiter.SendResult.Sent -> {
        _state.update {
          it.copy(
            otpSent = true,
            otpInput = res.devPreviewCode,
            otpStatus = OtpUiStatus(
              isError = false,
              normalizedPhoneE164 = res.phoneE164,
              messageAr = "تم إرسال الرمز إلى ${res.phoneE164} • المتبقي ${res.remainingInWindow}/3 خلال ١٠ دقائق",
              messageEn = "OTP sent to ${res.phoneE164} • ${res.remainingInWindow}/3 requests left in 10m window",
            ),
          )
        }
      }
      is OtpRateLimiter.SendResult.RateLimited -> {
        _state.update {
          it.copy(
            otpStatus = OtpUiStatus(
              isError = true,
              messageAr = "تم تجاوز الحد المسموح (٣ محاولات / ١٠ دقائق). حاول بعد ${res.retryAfterSeconds} ثانية.",
              messageEn = "Rate limit reached (3 requests / 10 mins). Retry in ${res.retryAfterSeconds}s.",
            ),
          )
        }
      }
      is OtpRateLimiter.SendResult.InvalidPhone -> {
        _state.update {
          it.copy(
            otpStatus = OtpUiStatus(
              isError = true,
              messageAr = res.reasonAr,
              messageEn = res.reasonEn,
            ),
          )
        }
      }
    }
  }

  fun updateOtp(otp: String) {
    _state.update { it.copy(otpInput = otp) }
  }

  fun verifyOtp(onSuccess: () -> Unit) {
    val current = _state.value
    when (val res = otpRateLimiter.verifyOtp(current.phoneInput, current.otpInput)) {
      is OtpRateLimiter.VerifyResult.Verified -> {
        _state.update {
          it.copy(
            otpStatus = OtpUiStatus(
              isError = false,
              isVerified = true,
              normalizedPhoneE164 = res.phoneE164,
              messageAr = "تم التحقق بنجاح للرقم ${res.phoneE164}",
              messageEn = "Verified ${res.phoneE164}",
            ),
          )
        }
        onSuccess()
      }
      is OtpRateLimiter.VerifyResult.Failed -> {
        _state.update {
          it.copy(
            otpStatus = OtpUiStatus(
              isError = true,
              messageAr = if (res.expired) "انتهت صلاحية الرمز، أعد الإرسال." else "رمز غير صحيح. متبقي ${res.attemptsLeft} محاولات.",
              messageEn = if (res.expired) "OTP expired, please resend." else "Invalid code. ${res.attemptsLeft} attempts remaining.",
            ),
          )
        }
      }
      is OtpRateLimiter.VerifyResult.Locked -> {
        _state.update {
          it.copy(
            otpStatus = OtpUiStatus(
              isError = true,
              messageAr = "تم قفل التحقق مؤقتاً بعد ٥ محاولات خاطئة (${res.retryAfterSeconds} ث).",
              messageEn = "Temporarily locked after 5 failed attempts (${res.retryAfterSeconds}s).",
            ),
          )
        }
      }
      OtpRateLimiter.VerifyResult.NoActiveChallenge -> {
        _state.update {
          it.copy(
            otpStatus = OtpUiStatus(
              isError = true,
              messageAr = "أرسل رمز التحقق أولاً.",
              messageEn = "Request an OTP code first.",
            ),
          )
        }
      }
    }
  }

  fun dismissAuthFeedback() {
    _state.update { it.copy(authFeedbackAr = null, authFeedbackEn = null, authFeedbackIsError = false) }
  }

  fun setAuthRequiredFeedback(isProviderGate: Boolean = false) {
    _state.update {
      it.copy(
        authFeedbackAr = if (isProviderGate) {
          "مطلوب حساب مقدم خدمة معتمد ومفوّض لاستقبال أو قبول الطلبات."
        } else {
          "يرجى تسجيل الدخول أو إنشاء حساب عميل وتوثيقه برمز OTP قبل تأكيد الطلب."
        },
        authFeedbackEn = if (isProviderGate) {
          "An authorized and approved Provider account is required to receive or accept dispatches."
        } else {
          "Sign in or create an OTP-verified Client account before confirming an order."
        },
        authFeedbackIsError = true,
      )
    }
  }

  fun registerClientAccount(
    fullName: String,
    phoneRaw: String,
    email: String,
    city: String,
    otpCode: String,
    onSuccess: () -> Unit = {},
  ) {
    val langCode = if (_state.value.lang == AppLang.AR) "ar" else "en"
    viewModelScope.launch {
      val result = repository.registerClientAccount(
        fullName = fullName,
        phoneRaw = phoneRaw,
        email = email,
        city = city,
        otpCode = otpCode,
        otpRateLimiter = otpRateLimiter,
        preferredLang = langCode,
      )
      _state.update {
        it.copy(
          role = if (result.success) AppRole.CUSTOMER else it.role,
          authFeedbackAr = result.messageAr,
          authFeedbackEn = result.messageEn,
          authFeedbackIsError = !result.success,
        )
      }
      if (result.success) onSuccess()
    }
  }

  fun registerProviderAccount(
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
    onSuccess: () -> Unit = {},
  ) {
    viewModelScope.launch {
      val result = repository.registerProviderAccount(
        fullName = fullName,
        displayNameAr = displayNameAr,
        displayNameEn = displayNameEn,
        phoneRaw = phoneRaw,
        isCompany = isCompany,
        city = city,
        serviceSlugs = serviceSlugs,
        basePriceSar = basePriceSar,
        etaMins = etaMins,
        commercialRegNo = commercialRegNo,
        kycDocRefs = kycDocRefs,
        otpCode = otpCode,
        otpRateLimiter = otpRateLimiter,
      )
      _state.update {
        it.copy(
          role = if (result.success) AppRole.PROVIDER else it.role,
          providerOnline = if (result.success) false else it.providerOnline,
          authFeedbackAr = result.messageAr,
          authFeedbackEn = result.messageEn,
          authFeedbackIsError = !result.success,
        )
      }
      if (result.success) onSuccess()
    }
  }

  fun signInAccount(
    phoneRaw: String,
    targetType: AccountType,
    otpCode: String,
    onSuccess: (AccountType) -> Unit = {},
  ) {
    viewModelScope.launch {
      val result = repository.signInWithAccountType(
        phoneRaw = phoneRaw,
        targetType = targetType,
        otpCode = otpCode,
        otpRateLimiter = otpRateLimiter,
      )
      val acc = result.account
      _state.update {
        it.copy(
          activeAccount = if (result.success && acc != null) acc else it.activeAccount,
          role = if (result.success) {
            when (targetType) {
              AccountType.PROVIDER -> AppRole.PROVIDER
              AccountType.CLIENT, AccountType.ADMIN -> AppRole.CUSTOMER
            }
          } else it.role,
          authFeedbackAr = result.messageAr,
          authFeedbackEn = result.messageEn,
          authFeedbackIsError = !result.success,
        )
      }
      if (result.success) onSuccess(targetType)
    }
  }

  fun switchActiveAccount(accountId: String, onSwitched: (AccountType) -> Unit = {}) {
    viewModelScope.launch {
      val result = repository.switchActiveAccount(accountId)
      val acc = result.account
      _state.update {
        it.copy(
          activeAccount = if (result.success && acc != null) acc else it.activeAccount,
          role = when (acc?.accountType) {
            AccountType.PROVIDER -> AppRole.PROVIDER
            AccountType.CLIENT, AccountType.ADMIN -> AppRole.CUSTOMER
            null -> it.role
          },
          authFeedbackAr = result.messageAr,
          authFeedbackEn = result.messageEn,
          authFeedbackIsError = !result.success,
        )
      }
      if (result.success && acc != null) onSwitched(acc.accountType)
    }
  }

  fun signOutAccount() {
    viewModelScope.launch {
      val result = repository.signOutSession()
      _state.update {
        it.copy(
          activeAccount = null,
          otpSent = false,
          authFeedbackAr = result.messageAr,
          authFeedbackEn = result.messageEn,
          authFeedbackIsError = false,
        )
      }
    }
  }

  fun refreshAuthorizationStatus() {
    viewModelScope.launch {
      val result = repository.refreshActiveAuthorization()
      _state.update {
        it.copy(
          authFeedbackAr = result.messageAr,
          authFeedbackEn = result.messageEn,
          authFeedbackIsError = !result.success,
        )
      }
    }
  }

  fun selectService(slug: String) {
    _state.update { current ->
      val svc = current.services.firstOrNull { it.slug == slug }
      val isTowing = svc?.requiresDropoff == true || slug == "towing"
      val ranked = current.copy(selectedServiceSlug = slug).sortedProvidersForSelectedService()
      val bestProvider = ranked.firstOrNull()
      val towingDistKm = if (isTowing) {
        GeoCalculator.haversineKm(current.pickupLat, current.pickupLng, current.dropoffLat, current.dropoffLng)
      } else null
      val estRange = if (isTowing && towingDistKm != null) {
        val (minSar, maxSar) = GeoCalculator.calculateTowingRangeSar(
          baseFeeSar = svc?.baseFeeSar ?: 140,
          perKmSar = (svc?.perKmSar ?: 6).coerceAtLeast(1),
          distanceKm = towingDistKm,
        )
        "$minSar - $maxSar"
      } else {
        val base = bestProvider?.basePriceSar ?: svc?.baseFeeSar ?: 90
        "$base - ${base + 75}"
      }
      val fallbackProviderLabel = if (current.lang == AppLang.AR) "أقرب فني معتمد" else "Nearest Verified Pro"
      current.copy(
        selectedServiceSlug = slug,
        selectedProviderId = bestProvider?.id,
        activeOrder = current.activeOrder.copy(
          serviceSlug = slug,
          serviceNameAr = svc?.nameAr ?: "سباكة",
          serviceNameEn = svc?.nameEn ?: "Plumbing",
          providerName = bestProvider?.let {
            if (current.lang == AppLang.AR) it.nameAr else it.nameEn
          } ?: fallbackProviderLabel,
          etaMins = bestProvider?.estimatedArrivalMins ?: (svc?.etaMins ?: 14),
          distanceKm = towingDistKm,
          dropoffAr = if (isTowing) current.dropoffAddressAr else null,
          dropoffEn = if (isTowing) current.dropoffAddressEn else null,
          estimatedRangeSar = estRange,
          finalTotalSar = bestProvider?.basePriceSar ?: svc?.baseFeeSar ?: 90,
        ),
      )
    }
  }

  fun selectPickupPlace(place: RiyadhPlace) {
    _state.update { current ->
      val svc = current.services.firstOrNull { it.slug == current.selectedServiceSlug }
      val isTowing = svc?.requiresDropoff == true || current.selectedServiceSlug == "towing"
      val distKm = if (isTowing) {
        GeoCalculator.haversineKm(place.lat, place.lng, current.dropoffLat, current.dropoffLng)
      } else null
      val estRange = if (isTowing && distKm != null) {
        val (minSar, maxSar) = GeoCalculator.calculateTowingRangeSar(
          baseFeeSar = svc?.baseFeeSar ?: 140,
          perKmSar = (svc?.perKmSar ?: 6).coerceAtLeast(1),
          distanceKm = distKm,
        )
        "$minSar - $maxSar"
      } else current.activeOrder.estimatedRangeSar

      val previewState = current.copy(pickupLat = place.lat, pickupLng = place.lng)
      val ranked = previewState.sortedProvidersForSelectedService()
      val selectedProvider = ranked.firstOrNull { it.id == current.selectedProviderId } ?: ranked.firstOrNull()

      current.copy(
        pickupAddressAr = place.addressAr,
        pickupAddressEn = place.addressEn,
        pickupLat = place.lat,
        pickupLng = place.lng,
        selectedProviderId = selectedProvider?.id ?: current.selectedProviderId,
        gpsStatusAr = "تم تثبيت الموقع: ${place.labelAr}",
        gpsStatusEn = "Pin updated: ${place.labelEn}",
        activeOrder = current.activeOrder.copy(
          addressAr = place.addressAr,
          addressEn = place.addressEn,
          providerName = selectedProvider?.let {
            if (current.lang == AppLang.AR) it.nameAr else it.nameEn
          } ?: current.activeOrder.providerName,
          etaMins = selectedProvider?.estimatedArrivalMins ?: current.activeOrder.etaMins,
          distanceKm = distKm,
          estimatedRangeSar = estRange,
        ),
      )
    }
  }

  fun updatePickupFromGps(lat: Double, lng: Double) {
    _state.update { current ->
      val formatted = String.format(java.util.Locale.US, "%.4f°N, %.4f°E", lat, lng)
      val svc = current.services.firstOrNull { it.slug == current.selectedServiceSlug }
      val isTowing = svc?.requiresDropoff == true || current.selectedServiceSlug == "towing"
      val distKm = if (isTowing) {
        GeoCalculator.haversineKm(lat, lng, current.dropoffLat, current.dropoffLng)
      } else null
      val estRange = if (isTowing && distKm != null) {
        val (minSar, maxSar) = GeoCalculator.calculateTowingRangeSar(
          baseFeeSar = svc?.baseFeeSar ?: 140,
          perKmSar = (svc?.perKmSar ?: 6).coerceAtLeast(1),
          distanceKm = distKm,
        )
        "$minSar - $maxSar"
      } else current.activeOrder.estimatedRangeSar

      val previewState = current.copy(pickupLat = lat, pickupLng = lng)
      val ranked = previewState.sortedProvidersForSelectedService()
      val selectedProvider = ranked.firstOrNull { it.id == current.selectedProviderId } ?: ranked.firstOrNull()

      current.copy(
        pickupAddressAr = "موقعي الحالي GPS ($formatted)",
        pickupAddressEn = "Current GPS Pin ($formatted)",
        pickupLat = lat,
        pickupLng = lng,
        selectedProviderId = selectedProvider?.id ?: current.selectedProviderId,
        gpsStatusAr = "تم تحديد إحداثيات GPS بدقة ($formatted)",
        gpsStatusEn = "GPS location locked ($formatted)",
        activeOrder = current.activeOrder.copy(
          addressAr = "موقعي الحالي GPS ($formatted)",
          addressEn = "Current GPS Pin ($formatted)",
          providerName = selectedProvider?.let {
            if (current.lang == AppLang.AR) it.nameAr else it.nameEn
          } ?: current.activeOrder.providerName,
          etaMins = selectedProvider?.estimatedArrivalMins ?: current.activeOrder.etaMins,
          distanceKm = distKm,
          estimatedRangeSar = estRange,
        ),
      )
    }
  }

  fun selectDropoffWorkshop(place: RiyadhPlace) {
    _state.update { current ->
      val svc = current.services.firstOrNull { it.slug == "towing" }
      val distKm = GeoCalculator.haversineKm(current.pickupLat, current.pickupLng, place.lat, place.lng)
      val (minSar, maxSar) = GeoCalculator.calculateTowingRangeSar(
        baseFeeSar = svc?.baseFeeSar ?: 140,
        perKmSar = (svc?.perKmSar ?: 6).coerceAtLeast(1),
        distanceKm = distKm,
      )
      current.copy(
        dropoffAddressAr = place.addressAr,
        dropoffAddressEn = place.addressEn,
        dropoffLat = place.lat,
        dropoffLng = place.lng,
        activeOrder = current.activeOrder.copy(
          dropoffAr = place.addressAr,
          dropoffEn = place.addressEn,
          distanceKm = distKm,
          estimatedRangeSar = "$minSar - $maxSar",
        ),
      )
    }
  }

  fun updateLaundryDetails(
    pickupSlot: String,
    deliverySlot: String,
    itemCount: Int,
    bagCode: String,
  ) {
    _state.update {
      it.copy(
        laundryPickupSlot = pickupSlot,
        laundryDeliverySlot = deliverySlot,
        laundryItemCount = itemCount.coerceIn(1, 99),
        laundryBagCode = bagCode.trim().ifEmpty { "BAG-402" },
      )
    }
  }

  fun setProviderSearchMethod(method: ProviderSearchMethod) {
    _state.update { it.copy(providerSearchMethod = method) }
  }

  fun setProviderSearchQuery(query: String) {
    _state.update { it.copy(providerSearchQuery = query) }
  }

  fun setProviderSearchRadiusKm(radiusKm: Int) {
    _state.update { it.copy(providerSearchRadiusKm = radiusKm) }
  }

  fun toggleHeatmapLayer() {
    _state.update { it.copy(heatmapEnabled = !it.heatmapEnabled) }
  }

  fun setHeatmapCategory(category: DemandZoneCategory) {
    _state.update { current ->
      val matching = SaudiDemandHeatmapCatalog.filterZones(category)
      val nextSelected = if (matching.any { it.id == current.selectedHotspotId }) {
        current.selectedHotspotId
      } else {
        matching.maxByOrNull { it.intensity }?.id
      }
      current.copy(
        heatmapCategory = category,
        heatmapEnabled = true,
        selectedHotspotId = nextSelected,
      )
    }
  }

  fun setMapScopeMode(mode: MapScopeMode) {
    _state.update { it.copy(mapScopeMode = mode) }
  }

  fun selectHeatmapHotspot(zoneId: String) {
    _state.update { it.copy(selectedHotspotId = zoneId) }
  }

  fun setProviderSortMode(mode: ProviderSortMode) {
    _state.update { it.copy(providerSortMode = mode) }
  }

  fun setProviderTypeFilter(filter: ProviderTypeFilter) {
    _state.update { it.copy(providerTypeFilter = filter) }
  }

  fun toggleFilterMinRating48() {
    _state.update { it.copy(filterMinRating48 = !it.filterMinRating48) }
  }

  fun toggleFilterUnder15Mins() {
    _state.update { it.copy(filterUnder15Mins = !it.filterUnder15Mins) }
  }

  fun resetProviderFilters() {
    _state.update {
      it.copy(
        providerSearchQuery = "",
        providerSearchRadiusKm = 10,
        providerTypeFilter = ProviderTypeFilter.ALL,
        filterMinRating48 = false,
        filterUnder15Mins = false,
      )
    }
  }

  fun selectProviderForOrder(providerId: String) {
    _state.update { current ->
      val rawProvider = current.providerApplications.firstOrNull { it.id == providerId }
        ?: return@update current
      val provider = current.providerWithDynamicGeo(rawProvider)
      current.copy(
        selectedProviderId = providerId,
        activeOrder = current.activeOrder.copy(
          providerName = if (current.lang == AppLang.AR) provider.nameAr else provider.nameEn,
          etaMins = provider.estimatedArrivalMins,
        ),
      )
    }
  }

  fun setMyProviderEta(mins: Int) {
    val targetProviderId = _state.value.activeAccount?.linkedProviderId ?: "p3"
    _state.update { current ->
      val updatedApps = current.providerApplications.map { app ->
        if (app.id == targetProviderId) app.copy(estimatedArrivalMins = mins) else app
      }
      current.copy(
        myProviderEtaMins = mins,
        providerApplications = updatedApps,
      )
    }
    viewModelScope.launch {
      repository.updateProviderEta(targetProviderId, mins)
    }
  }

  fun placeOrderNow() {
    _state.update { current ->
      val svc = current.services.firstOrNull { it.slug == current.selectedServiceSlug }
      val ranked = current.sortedProvidersForSelectedService()
      val chosen = ranked.firstOrNull { it.id == current.selectedProviderId } ?: ranked.firstOrNull()
      val orderCode = "MSJ-${9500 + current.orderHistory.size + 1}"
      val notif = NotificationUi(
        id = "n_${System.currentTimeMillis()}",
        titleAr = "تم إرسال طلبك #$orderCode",
        titleEn = "Order #$orderCode Dispatched",
        bodyAr = "جاري البحث عن أقرب مزود معتمد ضمن ٣ كم خلال ${current.dispatchWaveSeconds} ثانية",
        bodyEn = "Matching nearest approved provider within 3 km (${current.dispatchWaveSeconds}s window)",
        time = "الآن",
        isHighlight = true,
      )
      current.copy(
        matchingSecondsRemaining = current.dispatchWaveSeconds,
        matchingWave = 1,
        priceApproved = false,
        beforePhotoUris = emptyList(),
        afterPhotoUris = emptyList(),
        jobGateErrorAr = null,
        jobGateErrorEn = null,
        selectedProviderId = chosen?.id ?: current.selectedProviderId,
        activeOrder = current.activeOrder.copy(
          code = orderCode,
          serviceSlug = svc?.slug ?: current.selectedServiceSlug,
          serviceNameAr = svc?.nameAr ?: current.activeOrder.serviceNameAr,
          serviceNameEn = svc?.nameEn ?: current.activeOrder.serviceNameEn,
          providerName = chosen?.let {
            if (current.lang == AppLang.AR) it.nameAr else it.nameEn
          } ?: current.activeOrder.providerName,
          etaMins = chosen?.estimatedArrivalMins ?: current.activeOrder.etaMins,
          finalTotalSar = chosen?.basePriceSar ?: svc?.baseFeeSar ?: current.activeOrder.finalTotalSar,
          status = OrderStatus.NEW,
          radiusKm = 3,
          lateSlaTriggered = false,
          slaCreditSar = 0.0,
          beforePhotosCount = 0,
          afterPhotosCount = 0,
        ),
        notifications = listOf(notif) + current.notifications,
      )
    }
  }

  fun widenSearchRadius() {
    _state.update { current ->
      val nextRadius = when (current.activeOrder.radiusKm) {
        3 -> 6
        6 -> 12
        else -> 12
      }
      val notif = NotificationUi(
        id = "n_rad_${System.currentTimeMillis()}",
        titleAr = "توسيع نطاق البحث إلى $nextRadius كم",
        titleEn = "Search Radius Expanded to $nextRadius km",
        bodyAr = "لم يقبل أي مزود في النطاق السابق، تم التوسيع تلقائياً للوصول السريع.",
        bodyEn = "Expanded dispatch wave radius automatically to $nextRadius km.",
        time = "الآن",
      )
      current.copy(
        matchingSecondsRemaining = current.dispatchWaveSeconds,
        matchingWave = (current.matchingWave + 1).coerceAtMost(3),
        activeOrder = current.activeOrder.copy(radiusKm = nextRadius),
        notifications = listOf(notif) + current.notifications,
      )
    }
  }

  fun tickMatchingCountdown() {
    _state.update { current ->
      if (current.matchingSecondsRemaining > 1) {
        current.copy(matchingSecondsRemaining = current.matchingSecondsRemaining - 1)
      } else {
        val nextRadius = when (current.activeOrder.radiusKm) {
          3 -> 6
          6 -> 12
          else -> 12
        }
        current.copy(
          matchingSecondsRemaining = current.dispatchWaveSeconds,
          matchingWave = (current.matchingWave + 1).coerceAtMost(3),
          activeOrder = current.activeOrder.copy(radiusKm = nextRadius),
        )
      }
    }
  }

  fun dismissJobGateError() {
    _state.update { it.copy(jobGateErrorAr = null, jobGateErrorEn = null) }
  }

  fun advanceOrderStatus(next: OrderStatus, triggerLateSla: Boolean = false) {
    var creditToPersist: Pair<String, Double>? = null
    _state.update { current ->
      val validation = OrderLifecycleEngine.validateTransition(
        currentStatus = current.activeOrder.status,
        targetStatus = next,
        serviceSlug = current.activeOrder.serviceSlug,
        priceApproved = current.priceApproved,
        beforePhotosCount = current.activeOrder.beforePhotosCount,
        afterPhotosCount = current.activeOrder.afterPhotosCount,
      )
      if (!validation.allowed) {
        return@update current.copy(
          jobGateErrorAr = validation.reasonAr,
          jobGateErrorEn = validation.reasonEn,
        )
      }

      val credit = if (triggerLateSla) {
        OrderLifecycleEngine.computeSlaLateCreditSar(current.activeOrder.finalTotalSar, current.slaLateCreditPct)
      } else {
        current.activeOrder.slaCreditSar
      }
      val shouldCreditNow = triggerLateSla && !current.activeOrder.lateSlaTriggered
      if (shouldCreditNow) {
        creditToPersist = current.activeOrder.code to credit
      }
      val extraNotifs = if (shouldCreditNow) {
        listOf(
          NotificationUi(
            id = "n_sla_${System.currentTimeMillis()}",
            titleAr = "تعويض تأخير ${current.slaLateCreditPct}٪ للمحفظة",
            titleEn = "${current.slaLateCreditPct}% Late SLA Wallet Credit",
            bodyAr = "أضيف ${credit.toInt()} ر.س لمحفظتك لتأخر الوصول عن الموعد الموعود.",
            bodyEn = "${credit.toInt()} SAR credited to your wallet due to late arrival.",
            time = "الآن",
            isHighlight = true,
          ),
        ) + current.notifications
      } else {
        current.notifications
      }
      current.copy(
        jobGateErrorAr = null,
        jobGateErrorEn = null,
        activeOrder = current.activeOrder.copy(
          status = next,
          lateSlaTriggered = current.activeOrder.lateSlaTriggered || triggerLateSla,
          slaCreditSar = credit,
        ),
        notifications = extraNotifs,
      )
    }
    creditToPersist?.let { (orderCode, credit) ->
      viewModelScope.launch {
        repository.recordLateSlaWalletCredit(orderCode, credit)
      }
    }
  }

  fun submitItemizedQuote(itemsWithoutVat: List<QuoteLineItemUi>) {
    if (itemsWithoutVat.isEmpty()) return
    _state.update { current ->
      val subtotal = itemsWithoutVat.sumOf { it.amountSar }
      val vatAmount = (subtotal * current.vatPct) / 100
      val vatItem = QuoteLineItemUi(
        titleAr = "ضريبة القيمة المضافة ${current.vatPct}٪",
        titleEn = "Saudi VAT (${current.vatPct}%)",
        amountSar = vatAmount,
      )
      val fullItems = itemsWithoutVat + vatItem
      val finalTotal = subtotal + vatAmount
      val notif = NotificationUi(
        id = "n_quote_${System.currentTimeMillis()}",
        titleAr = "تسعيرة نهائية جديدة بانتظار موافقتك",
        titleEn = "New Final Quote Ready",
        bodyAr = "أرسل مقدم الخدمة فاتورة بقيمة $finalTotal ر.س للطلب #${current.activeOrder.code}",
        bodyEn = "Provider submitted a $finalTotal SAR quote for #${current.activeOrder.code}",
        time = "الآن",
        isHighlight = true,
      )
      current.copy(
        quoteItems = fullItems,
        priceApproved = false,
        jobGateErrorAr = null,
        jobGateErrorEn = null,
        activeOrder = current.activeOrder.copy(
          status = OrderStatus.AWAITING_PRICE_APPROVAL,
          finalTotalSar = finalTotal,
        ),
        notifications = listOf(notif) + current.notifications,
      )
    }
  }

  fun approveFinalQuote() {
    _state.update { current ->
      val notif = NotificationUi(
        id = "n_app_${System.currentTimeMillis()}",
        titleAr = "تم اعتماد السعر وبدء العمل",
        titleEn = "Quote Approved — Work Started",
        bodyAr = "وافق العميل على فاتورة الطلب #${current.activeOrder.code} (${current.activeOrder.finalTotalSar} ر.س)",
        bodyEn = "Customer approved quote for #${current.activeOrder.code} (${current.activeOrder.finalTotalSar} SAR)",
        time = "الآن",
        isHighlight = true,
      )
      current.copy(
        priceApproved = true,
        jobGateErrorAr = null,
        jobGateErrorEn = null,
        activeOrder = current.activeOrder.copy(status = OrderStatus.IN_PROGRESS),
        notifications = listOf(notif) + current.notifications,
      )
    }
  }

  fun rejectFinalQuoteAndOpenDispute(reason: String) {
    val current = _state.value
    val cleanReason = reason.trim().ifEmpty { "اختلاف في بنود الفاتورة النهائية" }
    _state.update {
      it.copy(
        priceApproved = false,
        activeOrder = it.activeOrder.copy(status = OrderStatus.DISPUTED),
      )
    }
    viewModelScope.launch {
      repository.openCustomerDispute(
        orderCode = current.activeOrder.code,
        customerName = current.activeOrder.customerName,
        providerName = current.activeOrder.providerName,
        reasonAr = cleanReason,
        reasonEn = "Disputed quote: $cleanReason",
        amountSar = current.activeOrder.finalTotalSar,
      )
    }
  }

  fun toggleProviderOnline() {
    val current = _state.value
    if (current.myProviderStatus != ProviderStatus.APPROVED && !current.providerOnline) {
      setAuthRequiredFeedback(isProviderGate = true)
      return
    }
    val targetProviderId = current.activeAccount?.linkedProviderId ?: "p3"
    val nextOnline = !current.providerOnline
    _state.update { it.copy(providerOnline = nextOnline) }
    viewModelScope.launch {
      repository.setProviderOnline(targetProviderId, nextOnline)
    }
  }

  fun setMyProviderStatus(status: ProviderStatus) {
    _state.update { it.copy(myProviderStatus = status) }
  }

  fun addKycDocUri(uriOrLabel: String?) {
    val label = uriOrLabel?.trim().takeIf { !it.isNullOrEmpty() }
      ?: "kyc_doc_${_state.value.uploadedKycDocs.size + 1}.jpg"
    _state.update {
      it.copy(uploadedKycDocs = it.uploadedKycDocs + label)
    }
  }

  fun submitMyProviderApplication() {
    val current = _state.value
    val targetProviderId = current.activeAccount?.linkedProviderId ?: "p3"
    viewModelScope.launch {
      val result = repository.submitProviderApplication(
        providerId = targetProviderId,
        docsCount = current.uploadedKycDocs.size,
        etaMins = current.myProviderEtaMins,
      )
      _state.update {
        it.copy(
          adminFeedbackAr = result.messageAr,
          adminFeedbackEn = result.messageEn,
          adminFeedbackIsError = !result.success,
        )
      }
    }
  }

  fun addTowingBeforePhoto(uriOrLabel: String? = null) {
    _state.update { current ->
      val label = uriOrLabel?.trim().takeIf { !it.isNullOrEmpty() }
        ?: "before_${current.beforePhotoUris.size + 1}.jpg"
      val nextList = current.beforePhotoUris + label
      current.copy(
        beforePhotoUris = nextList,
        jobGateErrorAr = null,
        jobGateErrorEn = null,
        activeOrder = current.activeOrder.copy(beforePhotosCount = nextList.size),
      )
    }
  }

  fun addTowingAfterPhoto(uriOrLabel: String? = null) {
    _state.update { current ->
      val label = uriOrLabel?.trim().takeIf { !it.isNullOrEmpty() }
        ?: "after_${current.afterPhotoUris.size + 1}.jpg"
      val nextList = current.afterPhotoUris + label
      current.copy(
        afterPhotoUris = nextList,
        jobGateErrorAr = null,
        jobGateErrorEn = null,
        activeOrder = current.activeOrder.copy(afterPhotosCount = nextList.size),
      )
    }
  }

  fun toggleUseWalletInCheckout() {
    _state.update { it.copy(useWalletInCheckout = !it.useWalletInCheckout) }
  }

  fun selectWalletGatewayMethod(method: String) {
    _state.update { it.copy(walletGatewayMethod = method) }
  }

  fun dismissWalletFeedback() {
    _state.update {
      it.copy(walletFeedbackAr = null, walletFeedbackEn = null, walletFeedbackIsError = false)
    }
  }

  fun topUpWallet(amountSar: Double) {
    val gw = com.example.data.remote.PaymentGatewayMethod.fromCode(_state.value.walletGatewayMethod)
    viewModelScope.launch {
      repository.recordWalletTopUp(amountSar, gateway = gw)
      _state.update {
        it.copy(
          walletFeedbackAr = "تم شحن +${amountSar.toInt()} ر.س في محفظتك عبر ${gw.labelAr}",
          walletFeedbackEn = "Added +${amountSar.toInt()} SAR to your wallet via ${gw.labelEn}",
          walletFeedbackIsError = false,
        )
      }
    }
  }

  fun topUpWalletViaGateway(
    amountSar: Double,
    method: com.example.data.remote.PaymentGatewayMethod,
    maskedInstrument: String,
    cardNetworkLabel: String,
  ) {
    _state.update { it.copy(walletGatewayBusy = true, walletFeedbackAr = null, walletFeedbackEn = null) }
    viewModelScope.launch {
      val result = repository.topUpWalletViaGateway(
        amountSar = amountSar,
        method = method,
        maskedInstrument = maskedInstrument,
        cardNetworkLabel = cardNetworkLabel,
      )
      _state.update {
        it.copy(
          walletGatewayBusy = false,
          walletFeedbackAr = result.messageAr,
          walletFeedbackEn = result.messageEn,
          walletFeedbackIsError = !result.success,
        )
      }
    }
  }

  fun releaseEscrowHold(orderCode: String) {
    viewModelScope.launch {
      val result = repository.releaseEscrowHold(orderCode)
      _state.update {
        it.copy(
          walletFeedbackAr = result.messageAr,
          walletFeedbackEn = result.messageEn,
          walletFeedbackIsError = !result.success,
          notifications = if (result.success) {
            listOf(
              NotificationUi(
                id = "n_rel_${System.currentTimeMillis()}",
                titleAr = "تم الإفراج عن الضمان المالي #$orderCode",
                titleEn = "Escrow Released #$orderCode",
                bodyAr = result.messageAr,
                bodyEn = result.messageEn,
                time = "الآن",
                isHighlight = true,
              ),
            ) + it.notifications
          } else {
            it.notifications
          },
        )
      }
    }
  }

  fun refundEscrowHold(orderCode: String) {
    viewModelScope.launch {
      val result = repository.refundEscrowHold(orderCode)
      _state.update {
        it.copy(
          walletFeedbackAr = result.messageAr,
          walletFeedbackEn = result.messageEn,
          walletFeedbackIsError = !result.success,
          notifications = if (result.success) {
            listOf(
              NotificationUi(
                id = "n_ref_${System.currentTimeMillis()}",
                titleAr = "تم استرداد مبلغ الضمان #$orderCode",
                titleEn = "Escrow Refunded #$orderCode",
                bodyAr = result.messageAr,
                bodyEn = result.messageEn,
                time = "الآن",
                isHighlight = true,
              ),
            ) + it.notifications
          } else {
            it.notifications
          },
        )
      }
    }
  }

  fun completeCheckoutPayment() {
    val current = _state.value
    val breakdown = OrderLifecycleEngine.computeCheckoutBreakdown(
      grossTotalSar = current.activeOrder.finalTotalSar,
      vatPct = current.vatPct,
      walletBalanceSar = current.walletBalanceSar,
      useWallet = current.useWalletInCheckout,
    )
    val completedOrder = current.activeOrder.copy(status = OrderStatus.COMPLETED)
    val isCash = current.selectedPaymentMethod.equals("CASH", ignoreCase = true)
    _state.update { state ->
      val dedupedHistory = listOf(completedOrder) + state.orderHistory.filterNot { it.code == completedOrder.code }
      val notif = NotificationUi(
        id = "n_paid_${System.currentTimeMillis()}",
        titleAr = if (isCash) {
          "تم تأكيد الطلب #${completedOrder.code} (دفع نقدي)"
        } else {
          "تم حجز ${completedOrder.finalTotalSar} ر.س في حساب الضمان #${completedOrder.code}"
        },
        titleEn = if (isCash) {
          "Order Confirmed #${completedOrder.code} (Cash)"
        } else {
          "Locked ${completedOrder.finalTotalSar} SAR in Escrow #${completedOrder.code}"
        },
        bodyAr = "طريقة الدفع: ${state.selectedPaymentMethod} • محمي بضمان مستعجل",
        bodyEn = "Method: ${state.selectedPaymentMethod} • Protected by Mosta'jel Escrow",
        time = "الآن",
        isHighlight = true,
      )
      state.copy(
        activeOrder = completedOrder,
        orderHistory = dedupedHistory,
        justCompletedOrderCode = completedOrder.code,
        providerWeeklyGrossSar = state.providerWeeklyGrossSar + completedOrder.finalTotalSar,
        notifications = listOf(notif) + state.notifications,
      )
    }
    viewModelScope.launch {
      if (isCash) {
        if (breakdown.walletAppliedSar > 0.0) {
          repository.recordWalletPaymentDeduction(completedOrder.code, breakdown.walletAppliedSar)
        }
      } else {
        repository.createOrderEscrowHold(
          orderCode = completedOrder.code,
          serviceNameAr = completedOrder.serviceNameAr,
          serviceNameEn = completedOrder.serviceNameEn,
          providerName = completedOrder.providerName,
          totalSar = completedOrder.finalTotalSar.toDouble(),
          commissionPct = current.globalCommissionPct,
          walletAppliedSar = breakdown.walletAppliedSar,
          paymentMethod = current.selectedPaymentMethod,
        )
      }
    }
  }

  fun selectPaymentMethod(method: String) {
    _state.update { it.copy(selectedPaymentMethod = method) }
  }

  fun setRating(stars: Int) {
    _state.update { it.copy(selectedRating = stars.coerceIn(1, 5)) }
  }

  fun submitOrderRating(
    order: OrderSummaryUi,
    stars: Int,
    selectedTags: List<String>,
    comment: String,
  ) {
    val validStars = stars.coerceIn(1, 5)
    val customerName = _state.value.activeAccount?.fullName ?: order.customerName
    _state.update { it.copy(selectedRating = validStars) }
    viewModelScope.launch {
      val result = repository.submitOrderRating(
        orderCode = order.code,
        providerName = order.providerName,
        serviceSlug = order.serviceSlug,
        stars = validStars,
        selectedTags = selectedTags,
        comment = comment,
        customerName = customerName,
      )
      _state.update { current ->
        val extraNotifs = if (result.success) {
          listOf(
            NotificationUi(
              id = "n_rate_${System.currentTimeMillis()}",
              titleAr = "تم تسجيل تقييمك للطلب #${order.code}",
              titleEn = "Review Saved for #${order.code}",
              bodyAr = "${validStars} نجوم لـ ${order.providerName}",
              bodyEn = "${validStars}★ for ${order.providerName}",
              time = "الآن",
              isHighlight = false,
            ),
          ) + current.notifications
        } else {
          current.notifications
        }
        current.copy(
          justCompletedOrderCode = if (result.success && current.justCompletedOrderCode == order.code) null else current.justCompletedOrderCode,
          ratingFeedbackAr = result.messageAr,
          ratingFeedbackEn = result.messageEn,
          notifications = extraNotifs,
        )
      }
    }
  }

  fun dismissRatingFeedback() {
    _state.update { it.copy(ratingFeedbackAr = null, ratingFeedbackEn = null) }
  }

  fun sendChatMessage(text: String, attachmentLabel: String? = null) {
    if (text.isBlank() && attachmentLabel.isNullOrBlank()) return
    _state.update {
      val body = text.trim().ifEmpty {
        if (it.lang == AppLang.AR) "تم إرفاق صورة للموقع" else "Attached site photo"
      }
      val msg = ChatMessageUi(
        id = "m_${it.chatMessages.size + 1}",
        fromCustomer = it.role == AppRole.CUSTOMER,
        senderName = if (it.role == AppRole.CUSTOMER) "خالد" else "فهد الفني",
        text = body,
        time = "الآن",
        attachmentLabel = attachmentLabel,
      )
      it.copy(chatMessages = it.chatMessages + msg)
    }
  }

  fun setActiveAdminRole(role: AdminRbacRole) {
    _state.update {
      it.copy(
        activeAdminRole = role,
        adminFeedbackAr = "تم التبديل إلى دور ${role.titleAr}",
        adminFeedbackEn = "Switched active admin RBAC role to ${role.titleEn}",
        adminFeedbackIsError = false,
      )
    }
  }

  fun dismissAdminFeedback() {
    _state.update { it.copy(adminFeedbackAr = null, adminFeedbackEn = null, adminFeedbackIsError = false) }
  }

  fun toggleServiceActive(slug: String) {
    val actorRole = _state.value.activeAdminRole
    viewModelScope.launch {
      val result = repository.toggleService(slug, actorRole)
      _state.update {
        it.copy(
          adminFeedbackAr = result.messageAr,
          adminFeedbackEn = result.messageEn,
          adminFeedbackIsError = !result.success,
        )
      }
    }
  }

  fun createDynamicService(
    nameAr: String,
    nameEn: String,
    baseFeeSar: Int,
    perKmSar: Int,
    commissionPct: Int,
    requiresDropoff: Boolean,
    requiresLaundryBag: Boolean,
  ) {
    val actorRole = _state.value.activeAdminRole
    viewModelScope.launch {
      val result = repository.createService(
        nameAr = nameAr,
        nameEn = nameEn,
        baseFeeSar = baseFeeSar,
        perKmSar = perKmSar,
        commissionPct = commissionPct,
        requiresDropoff = requiresDropoff,
        requiresLaundryBag = requiresLaundryBag,
        actorRole = actorRole,
      )
      _state.update {
        it.copy(
          adminFeedbackAr = result.messageAr,
          adminFeedbackEn = result.messageEn,
          adminFeedbackIsError = !result.success,
        )
      }
    }
  }

  fun updateProviderDecision(providerId: String, status: ProviderStatus, note: String = "") {
    val actorRole = _state.value.activeAdminRole
    viewModelScope.launch {
      val result = repository.decideProvider(
        providerId = providerId,
        decision = status,
        note = note,
        actorRole = actorRole,
      )
      _state.update {
        it.copy(
          adminFeedbackAr = result.messageAr,
          adminFeedbackEn = result.messageEn,
          adminFeedbackIsError = !result.success,
        )
      }
    }
  }

  fun resolveDispute(disputeId: String, refundAmountSar: Int? = null, note: String = "") {
    val current = _state.value
    val dispute = current.disputes.firstOrNull { it.id == disputeId } ?: return
    val amount = refundAmountSar ?: dispute.amountSar
    viewModelScope.launch {
      val result = repository.resolveDispute(
        disputeId = disputeId,
        refundAmountSar = amount,
        note = note,
        actorRole = current.activeAdminRole,
      )
      _state.update {
        it.copy(
          adminFeedbackAr = result.messageAr,
          adminFeedbackEn = result.messageEn,
          adminFeedbackIsError = !result.success,
        )
      }
    }
  }

  fun updatePlatformSettings(
    commissionPct: Int,
    slaLateCreditPct: Int,
    dispatchWaveSeconds: Int,
  ) {
    val actorRole = _state.value.activeAdminRole
    viewModelScope.launch {
      val result = repository.updatePlatformSettings(
        commissionPct = commissionPct,
        slaLateCreditPct = slaLateCreditPct,
        dispatchWaveSeconds = dispatchWaveSeconds,
        actorRole = actorRole,
      )
      _state.update {
        it.copy(
          adminFeedbackAr = result.messageAr,
          adminFeedbackEn = result.messageEn,
          adminFeedbackIsError = !result.success,
        )
      }
    }
  }

  fun loadMysqlSchemaPreview(): String =
    MostajelGovernanceRepository.loadMysqlSchemaPreview(getApplication())
}

private fun initialServices() = listOf(
  ServiceCategoryUi("1", "plumbing", "السباكة", "Plumbing", 85, 0, 14, 15, isActive = true),
  ServiceCategoryUi("2", "electricity", "الكهرباء", "Electricity", 95, 0, 12, 15, isActive = true),
  ServiceCategoryUi("3", "towing", "سطحة سيارات", "Car Towing", 140, 6, 16, 12, isActive = true, requiresDropoff = true, requiresPhotos = true),
  ServiceCategoryUi("4", "ac", "تكييف وتبريد", "AC & Cooling", 110, 0, 16, 15, isActive = true),
  ServiceCategoryUi("5", "carpentry", "النجارة", "Carpentry", 100, 0, 18, 15, isActive = true),
  ServiceCategoryUi("6", "cleaning", "تنظيف سريع", "Express Cleaning", 120, 0, 20, 15, isActive = true),
  ServiceCategoryUi("8", "maintenance", "صيانة عامة", "General Maintenance", 90, 0, 15, 15, isActive = true),
  ServiceCategoryUi("9", "painting", "دهان وديكور", "Painting & Decor", 150, 0, 25, 15, isActive = true),
  ServiceCategoryUi("10", "appliances", "صيانة الأجهزة", "Appliance Repair", 120, 0, 20, 15, isActive = true),
  ServiceCategoryUi("11", "solar_heater", "سخانات ومضخات", "Heaters & Pumps", 115, 0, 18, 15, isActive = true),
  ServiceCategoryUi("12", "pest_control", "مكافحة حشرات", "Pest Control", 130, 0, 22, 15, isActive = true),
  ServiceCategoryUi("13", "sanitization", "تعقيم وتنظيف كنب", "Deep Sanitization", 145, 0, 25, 15, isActive = true),
  ServiceCategoryUi("14", "roadside", "بطارية وإطارات", "Battery & Tire", 95, 0, 12, 12, isActive = true),
  ServiceCategoryUi("15", "car_wash", "غسيل سيارات متنقل", "Mobile Car Wash", 65, 0, 15, 15, isActive = true),
  ServiceCategoryUi("16", "locksmith", "أقفال ومفاتيح", "Locksmith & Keys", 110, 0, 12, 15, isActive = true),
  ServiceCategoryUi("17", "cctv_smart", "كاميرات وبيت ذكي", "CCTV & Smart Home", 165, 0, 22, 15, isActive = true),
  ServiceCategoryUi("18", "moving", "نقل وتركيب أثاث", "Moving & Assembly", 180, 0, 28, 15, isActive = true),
  ServiceCategoryUi("19", "gardening", "تنسيق حدائق", "Landscaping", 135, 0, 25, 15, isActive = true),
  ServiceCategoryUi("7", "laundry", "غسيل وكوي", "Laundry", 55, 0, 35, 12, isActive = false, requiresLaundryBag = true),
)

private fun initialActiveOrder() = OrderSummaryUi(
  code = "MSJ-9482",
  serviceSlug = "plumbing",
  serviceNameAr = "السباكة",
  serviceNameEn = "Plumbing",
  customerName = "خالد العتيبي",
  providerName = "فهد السبيعي — سباك معتمد",
  addressAr = "حي العليا، طريق الملك فهد، الرياض",
  addressEn = "Al Olaya, King Fahd Rd, Riyadh",
  status = OrderStatus.AWAITING_PRICE_APPROVAL,
  etaMins = 12,
  radiusKm = 3,
  estimatedRangeSar = "90 - 160",
  finalTotalSar = 220,
  lateSlaTriggered = false,
  slaCreditSar = 0.0,
)

private fun initialOrderHistory() = listOf(
  OrderSummaryUi(
    code = "MSJ-9410",
    serviceSlug = "towing",
    serviceNameAr = "سطحة سيارات",
    serviceNameEn = "Car Towing",
    customerName = "خالد العتيبي",
    providerName = "شركة البرق للسطحات",
    addressAr = "طريق العروبة، الرياض",
    addressEn = "Al Urubah Rd, Riyadh",
    dropoffAr = "الورشة الحديثة، حي الياسمين",
    dropoffEn = "Modern Auto Care, Al Yasmin",
    distanceKm = 11.4,
    status = OrderStatus.COMPLETED,
    etaMins = 15,
    radiusKm = 6,
    estimatedRangeSar = "180 - 230",
    finalTotalSar = 208,
    lateSlaTriggered = true,
    slaCreditSar = 20.8,
    beforePhotosCount = 2,
    afterPhotosCount = 2,
  ),
  OrderSummaryUi(
    code = "MSJ-9388",
    serviceSlug = "electricity",
    serviceNameAr = "الكهرباء",
    serviceNameEn = "Electricity",
    customerName = "خالد العتيبي",
    providerName = "أحمد القحطاني",
    addressAr = "حي الملقا، الرياض",
    addressEn = "Al Malqa, Riyadh",
    status = OrderStatus.COMPLETED,
    etaMins = 11,
    radiusKm = 3,
    estimatedRangeSar = "95 - 150",
    finalTotalSar = 145,
    lateSlaTriggered = false,
    slaCreditSar = 0.0,
  ),
)

private fun initialQuoteItems() = listOf(
  QuoteLineItemUi("رسوم الفحص والزيارة", "Inspection & Call-out Fee", 85),
  QuoteLineItemUi("استبدال محبس مياه نحاسي أصلي", "Genuine Brass Valve Replacement", 95),
  QuoteLineItemUi("ضريبة القيمة المضافة ١٥٪", "Saudi VAT (15%)", 40),
)

private fun initialWalletTxs() = listOf(
  WalletTxUi("tx1", "تعويض تأخير ١٠٪ — طلب #MSJ-9410", "10% Late SLA Credit — #MSJ-9410", "+21", true, "اليوم ١٠:١٥ ص"),
  WalletTxUi("tx2", "شحن رصيد عبر مدى", "Mada Wallet Top-up", "+100", true, "أمس ٠٨:٤٠ م"),
  WalletTxUi("tx3", "سداد طلب #MSJ-9388", "Payment for #MSJ-9388", "-56", false, "٨ ديسمبر"),
)

private fun initialChat() = listOf(
  ChatMessageUi("c1", false, "فهد السبيعي", "السلام عليكم، أنا في طريقي إليك وسأصل خلال ٨ دقائق.", "١٠:٠٢ ص"),
  ChatMessageUi("c2", true, "خالد", "وعليكم السلام، بانتظارك عند المدخل الشمالي للمبنى.", "١٠:٠٣ ص"),
)

private fun initialNotifications() = listOf(
  NotificationUi(
    id = "n1",
    titleAr = "تسعيرة جديدة بانتظار موافقتك",
    titleEn = "New Quote Awaiting Approval",
    bodyAr = "أرسل فهد السبيعي تسعيرة بقيمة ٢٢٠ ر.س للطلب #MSJ-9482",
    bodyEn = "Fahad submitted a 220 SAR quote for #MSJ-9482",
    time = "منذ دقيقتين",
    isHighlight = true,
    channelId = MostajelNotificationHelper.CHANNEL_ORDER_UPDATES,
  ),
  NotificationUi(
    id = "n2",
    titleAr = "تم توسيع نطاق البحث",
    titleEn = "Dispatch Radius Expanded",
    bodyAr = "تم توسيع نطاق البحث إلى ٦ كم بعد مرور ٦٠ ثانية",
    bodyEn = "Expanded search radius to 6 km after 60s",
    time = "منذ ١٤ دقيقة",
    isHighlight = false,
    channelId = MostajelNotificationHelper.CHANNEL_EMERGENCY_DISPATCH,
    isEmergency = true,
  ),
  NotificationUi(
    id = "n3",
    titleAr = "رصيد تعويض تأخير ١٠٪",
    titleEn = "10% SLA Credit Added",
    bodyAr = "أضيف ٢١ ر.س إلى محفظتك تلقائياً لتأخر وصول السطحة",
    bodyEn = "21 SAR credited to wallet for late towing arrival",
    time = "أمس",
    isHighlight = true,
    channelId = MostajelNotificationHelper.CHANNEL_ORDER_UPDATES,
  ),
)

private fun initialProviders() = listOf(
  ProviderApplicationUi("p3", "فهد السبيعي", "Fahad Al-Subaie", "فرد", "Individual", "سباكة، صيانة", "Plumbing, Maintenance", listOf("plumbing", "maintenance"), distanceKm = 1.2, estimatedArrivalMins = 8, basePriceSar = 85, isOnline = true, docsCount = 4, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7215, lng = 46.6835, districtAr = "حي السليمانية، الرياض", districtEn = "Al Sulaimaniyah, Riyadh"),
  ProviderApplicationUi("p5", "شركة نبع السباكة", "Nabaa Plumbing Co.", "شركة", "Company", "سباكة", "Plumbing", listOf("plumbing"), distanceKm = 1.4, estimatedArrivalMins = 9, basePriceSar = 95, isOnline = true, docsCount = 5, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7040, lng = 46.6660, districtAr = "حي العليا، الرياض", districtEn = "Al Olaya, Riyadh"),
  ProviderApplicationUi("p6", "ماجد الشهري", "Majed Al-Shehri", "فرد", "Individual", "سباكة", "Plumbing", listOf("plumbing"), distanceKm = 3.1, estimatedArrivalMins = 12, basePriceSar = 80, isOnline = true, docsCount = 4, rating = 4.7, status = ProviderStatus.APPROVED, lat = 24.7380, lng = 46.6610, districtAr = "حي الورود، الرياض", districtEn = "Al Wurud, Riyadh"),
  ProviderApplicationUi("p12", "فريق النخبة للسباكة", "Elite Plumbing Squad", "شركة", "Company", "سباكة، تكييف", "Plumbing, AC", listOf("plumbing", "ac"), distanceKm = 5.2, estimatedArrivalMins = 17, basePriceSar = 92, isOnline = true, docsCount = 5, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7560, lng = 46.6980, districtAr = "حي المروج، الرياض", districtEn = "Al Murooj, Riyadh"),
  ProviderApplicationUi("p7", "أحمد القحطاني", "Ahmed Al-Qahtani", "فرد", "Individual", "كهرباء", "Electricity", listOf("electricity"), distanceKm = 1.0, estimatedArrivalMins = 7, basePriceSar = 95, isOnline = true, docsCount = 4, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7198, lng = 46.6685, districtAr = "حي العليا، الرياض", districtEn = "Al Olaya, Riyadh"),
  ProviderApplicationUi("p8", "مؤسسة وميض للطاقة", "Wameed Power Est.", "شركة", "Company", "كهرباء", "Electricity", listOf("electricity"), distanceKm = 4.6, estimatedArrivalMins = 16, basePriceSar = 105, isOnline = true, docsCount = 5, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7495, lng = 46.6520, districtAr = "حي النخيل، الرياض", districtEn = "Al Nakheel, Riyadh"),
  ProviderApplicationUi("p11", "مؤسسة الرعد للكهرباء", "Al-Raad Electrical Co.", "شركة", "Company", "كهرباء", "Electricity", listOf("electricity"), distanceKm = 7.3, estimatedArrivalMins = 22, basePriceSar = 88, isOnline = true, docsCount = 5, rating = 4.7, status = ProviderStatus.APPROVED, lat = 24.7720, lng = 46.6420, districtAr = "حي الصحافة، الرياض", districtEn = "Al Sahafah, Riyadh"),
  ProviderApplicationUi("p13", "سطحة طريق الملك فهد", "King Fahd Express Towing", "فرد", "Individual", "سطحة سيارات", "Car Towing", listOf("towing"), distanceKm = 0.9, estimatedArrivalMins = 7, basePriceSar = 148, isOnline = true, docsCount = 4, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7060, lng = 46.6790, districtAr = "طريق الملك فهد، الرياض", districtEn = "King Fahd Rd, Riyadh"),
  ProviderApplicationUi("p9", "شركة البرق للسطحات", "Al-Barq Towing Fleet", "شركة", "Company", "سطحة سيارات", "Car Towing", listOf("towing"), distanceKm = 2.1, estimatedArrivalMins = 10, basePriceSar = 140, isOnline = true, docsCount = 5, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7285, lng = 46.6880, districtAr = "حي الورود، الرياض", districtEn = "Al Wurud, Riyadh"),
  ProviderApplicationUi("p10", "سالم المطيري — سطحة", "Salem Al-Mutairi Towing", "فرد", "Individual", "سطحة سيارات", "Car Towing", listOf("towing"), distanceKm = 5.9, estimatedArrivalMins = 19, basePriceSar = 135, isOnline = true, docsCount = 4, rating = 4.6, status = ProviderStatus.APPROVED, lat = 24.7610, lng = 46.6490, districtAr = "حي العقيق — كافد، الرياض", districtEn = "Al Aqiq — KAFD, Riyadh"),
  ProviderApplicationUi("p14", "خبراء التبريد — الرياض", "Riyadh Cooling Experts", "شركة", "Company", "تكييف، أجهزة منزلية", "AC & Cooling, Appliances", listOf("ac", "appliances"), distanceKm = 1.4, estimatedArrivalMins = 9, basePriceSar = 108, isOnline = true, docsCount = 5, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7160, lng = 46.6620, districtAr = "حي العليا، الرياض", districtEn = "Al Olaya, Riyadh"),
  ProviderApplicationUi("p15", "بدر الحربي — فني تكييف", "Badr Al-Harbi AC Tech", "فرد", "Individual", "تكييف، صيانة عامة", "AC, Maintenance", listOf("ac", "maintenance"), distanceKm = 2.6, estimatedArrivalMins = 12, basePriceSar = 100, isOnline = true, docsCount = 4, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7320, lng = 46.6910, districtAr = "حي السليمانية، الرياض", districtEn = "Al Sulaimaniyah, Riyadh"),
  ProviderApplicationUi("p16", "الماهر للنجارة والأثاث", "Al-Maher Carpentry Studio", "شركة", "Company", "نجارة، نقل أثاث", "Carpentry, Moving", listOf("carpentry", "moving"), distanceKm = 2.1, estimatedArrivalMins = 11, basePriceSar = 100, isOnline = true, docsCount = 5, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7240, lng = 46.6580, districtAr = "حي النخيل، الرياض", districtEn = "Al Nakheel, Riyadh"),
  ProviderApplicationUi("p17", "تركي الشمري — نجار ومفاتيح", "Turki Al-Shammari Wood & Keys", "فرد", "Individual", "نجارة، أقفال", "Carpentry, Locksmith", listOf("carpentry", "locksmith"), distanceKm = 1.6, estimatedArrivalMins = 9, basePriceSar = 95, isOnline = true, docsCount = 4, rating = 4.7, status = ProviderStatus.APPROVED, lat = 24.7010, lng = 46.6820, districtAr = "جنوب العليا، الرياض", districtEn = "South Olaya, Riyadh"),
  ProviderApplicationUi("p18", "نسيم النظافة والتعقيم", "Naseem Clean & Sanitize", "شركة", "Company", "تنظيف، تعقيم كنب", "Cleaning, Sanitization", listOf("cleaning", "sanitization"), distanceKm = 1.5, estimatedArrivalMins = 10, basePriceSar = 118, isOnline = true, docsCount = 5, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7260, lng = 46.6710, districtAr = "حي الورود، الرياض", districtEn = "Al Wurud, Riyadh"),
  ProviderApplicationUi("p19", "رعاية المنزل السريعة", "Quick Home Care Team", "شركة", "Company", "تنظيف، مكافحة حشرات، تعقيم", "Cleaning, Pest Control, Sanitization", listOf("cleaning", "pest_control", "sanitization"), distanceKm = 3.7, estimatedArrivalMins = 14, basePriceSar = 125, isOnline = true, docsCount = 5, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7420, lng = 46.6940, districtAr = "حي المروج، الرياض", districtEn = "Al Murooj, Riyadh"),
  ProviderApplicationUi("p20", "لمسة لون للدهانات", "Color Touch Painting", "شركة", "Company", "دهان وديكور، صيانة", "Painting, Maintenance", listOf("painting", "maintenance"), distanceKm = 2.0, estimatedArrivalMins = 11, basePriceSar = 145, isOnline = true, docsCount = 5, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7110, lng = 46.6950, districtAr = "حي السليمانية، الرياض", districtEn = "Al Sulaimaniyah, Riyadh"),
  ProviderApplicationUi("p21", "خالد الغامدي — دهان وديكور", "Khaled Al-Ghamdi Decor", "فرد", "Individual", "دهان، نجارة", "Painting, Carpentry", listOf("painting", "carpentry"), distanceKm = 2.4, estimatedArrivalMins = 12, basePriceSar = 138, isOnline = true, docsCount = 4, rating = 4.7, status = ProviderStatus.APPROVED, lat = 24.7350, lng = 46.6780, districtAr = "حي الملك عبدالله، الرياض", districtEn = "King Abdullah Dist., Riyadh"),
  ProviderApplicationUi("p22", "إتقان لصيانة الأجهزة", "Itqan Appliance Care", "شركة", "Company", "أجهزة منزلية، سخانات", "Appliances, Heaters", listOf("appliances", "solar_heater"), distanceKm = 2.2, estimatedArrivalMins = 11, basePriceSar = 115, isOnline = true, docsCount = 5, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7080, lng = 46.6540, districtAr = "حي الرحمانية، الرياض", districtEn = "Al Rahmaniyah, Riyadh"),
  ProviderApplicationUi("p23", "عمر الزهراني — سخانات", "Omar Al-Zahrani Heaters", "فرد", "Individual", "سخانات، سباكة", "Heaters, Plumbing", listOf("solar_heater", "plumbing"), distanceKm = 2.1, estimatedArrivalMins = 11, basePriceSar = 108, isOnline = true, docsCount = 4, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7295, lng = 46.6640, districtAr = "حي المحمدية، الرياض", districtEn = "Al Mohammadiyyah, Riyadh"),
  ProviderApplicationUi("p24", "درع الوقاية للحشرات", "Shield Pest Control Co.", "شركة", "Company", "مكافحة حشرات، تعقيم", "Pest Control, Sanitization", listOf("pest_control", "sanitization"), distanceKm = 3.6, estimatedArrivalMins = 14, basePriceSar = 128, isOnline = true, docsCount = 5, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7460, lng = 46.6720, districtAr = "حي المروج، الرياض", districtEn = "Al Murooj, Riyadh"),
  ProviderApplicationUi("p25", "إنقاذ الطريق السريع", "Swift Road Battery & Tire", "فرد", "Individual", "بطارية وإطارات، غسيل متنقل", "Battery & Tire, Car Wash", listOf("roadside", "car_wash"), distanceKm = 1.5, estimatedArrivalMins = 9, basePriceSar = 90, isOnline = true, docsCount = 4, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7185, lng = 46.6890, districtAr = "شرق العليا، الرياض", districtEn = "East Olaya, Riyadh"),
  ProviderApplicationUi("p26", "بريق للغسيل والطريق", "Bariq Mobile Wash & Rescue", "شركة", "Company", "غسيل سيارات، بطارية وإطارات", "Car Wash, Battery & Tire", listOf("car_wash", "roadside"), distanceKm = 1.3, estimatedArrivalMins = 8, basePriceSar = 65, isOnline = true, docsCount = 5, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7025, lng = 46.6715, districtAr = "طريق الملك فهد، الرياض", districtEn = "King Fahd Rd, Riyadh"),
  ProviderApplicationUi("p27", "مفتاح الأمان للأقفال", "SafeKey Locksmith Pro", "فرد", "Individual", "أقفال ومفاتيح، كاميرات", "Locksmith, CCTV", listOf("locksmith", "cctv_smart"), distanceKm = 0.9, estimatedArrivalMins = 7, basePriceSar = 105, isOnline = true, docsCount = 4, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7220, lng = 46.6745, districtAr = "وسط العليا، الرياض", districtEn = "Central Olaya, Riyadh"),
  ProviderApplicationUi("p28", "سما للأنظمة الذكية", "Sama Smart CCTV & Tech", "شركة", "Company", "كاميرات وبيت ذكي، كهرباء", "CCTV & Smart Home, Electricity", listOf("cctv_smart", "electricity"), distanceKm = 3.4, estimatedArrivalMins = 13, basePriceSar = 160, isOnline = true, docsCount = 5, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7390, lng = 46.6570, districtAr = "حي النخيل، الرياض", districtEn = "Al Nakheel, Riyadh"),
  ProviderApplicationUi("p29", "واحة للنقل والحدائق", "Waha Movers & Gardens", "شركة", "Company", "نقل أثاث، تنسيق حدائق، نجارة", "Moving, Landscaping, Carpentry", listOf("moving", "gardening", "carpentry"), distanceKm = 2.6, estimatedArrivalMins = 12, basePriceSar = 140, isOnline = true, docsCount = 5, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7145, lng = 46.6495, districtAr = "حي الرائد، الرياض", districtEn = "Al Raed, Riyadh"),
  ProviderApplicationUi("p30", "أزهار نجد للحدائق", "Najd Flora Landscaping", "فرد", "Individual", "تنسيق حدائق، تنظيف", "Landscaping, Cleaning", listOf("gardening", "cleaning"), distanceKm = 3.9, estimatedArrivalMins = 15, basePriceSar = 130, isOnline = true, docsCount = 4, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7480, lng = 46.6840, districtAr = "حي الياسمين، الرياض", districtEn = "Al Yasmin, Riyadh"),
  ProviderApplicationUi("p31", "البركة للصيانة الشاملة", "Al-Barakah All-Round Tech", "شركة", "Company", "صيانة عامة، أجهزة، دهان", "Maintenance, Appliances, Painting", listOf("maintenance", "appliances", "painting"), distanceKm = 2.0, estimatedArrivalMins = 10, basePriceSar = 88, isOnline = true, docsCount = 5, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.6990, lng = 46.6630, districtAr = "حي المعذر، الرياض", districtEn = "Al Mathar, Riyadh"),
  ProviderApplicationUi("p1", "مؤسسة روائع الصيانة", "Rawaie Maintenance Est.", "شركة", "Company", "سباكة، كهرباء", "Plumbing, Electricity", listOf("plumbing", "electricity"), distanceKm = 2.2, estimatedArrivalMins = 11, basePriceSar = 90, isOnline = true, docsCount = 5, rating = 4.9, status = ProviderStatus.UNDER_REVIEW, lat = 24.7310, lng = 46.6850, districtAr = "حي السليمانية، الرياض", districtEn = "Al Sulaimaniyah, Riyadh"),
  ProviderApplicationUi("p2", "سعد الدوسري", "Saad Al-Dosari", "فرد", "Individual", "سطحة سيارات", "Car Towing", listOf("towing"), distanceKm = 2.4, estimatedArrivalMins = 11, basePriceSar = 140, isOnline = true, docsCount = 4, rating = 4.7, status = ProviderStatus.NEEDS_INFO, note = "يرجى إرفاق صورة سارية لرخصة السير", lat = 24.6960, lng = 46.6880, districtAr = "حي المعذر، الرياض", districtEn = "Al Mathar, Riyadh"),
  ProviderApplicationUi("p4", "نواف العنزي", "Nawaf Al-Anazi", "فرد", "Individual", "كهرباء", "Electricity", listOf("electricity"), distanceKm = 3.2, estimatedArrivalMins = 13, basePriceSar = 95, isOnline = false, docsCount = 3, rating = 3.8, status = ProviderStatus.SUSPENDED, lat = 24.7410, lng = 46.6820, districtAr = "حي المرسلات، الرياض", districtEn = "Al Mursalat, Riyadh"),
)

private fun initialDisputes() = listOf(
  DisputeUi("d1", "MSJ-9399", "سلطان الحربي", "شركة السرعة للسطحات", "اختلاف في رسوم المسافة الإضافية", "Disagreement on extra towing distance fee", 45, false),
  DisputeUi("d2", "MSJ-9312", "نورة الشهري", "فني التوصيل السريع", "تأخر استبدال قاطع الكهرباء", "Delay in breaker replacement", 30, true),
)

private fun initialAuditLogs() = listOf(
  AuditLogUi("a1", "سارة (Admin)", "SUPER_ADMIN", "اعتماد مقدم الخدمة فهد السبيعي", "Approved provider Fahad Al-Subaie", "اليوم ٠٩:٣٠ ص"),
  AuditLogUi("a2", "فيصل (Ops)", "OPS_REVIEWER", "طلب استكمال رخصة السير لـ سعد الدوسري", "Requested vehicle license from Saad Al-Dosari", "اليوم ٠٩:١٠ ص"),
  AuditLogUi("a3", "سارة (Admin)", "FINANCE", "تحديث نسبة ضمان التأخير إلى ١٠٪", "Set SLA late arrival credit to 10%", "أمس ٠٥:٤٥ م"),
)
