package com.example.ui.navigation

import android.app.Application
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.AccountType
import com.example.ui.components.MostajelCopyrightFooter
import com.example.ui.components.MostajelTopHeader
import com.example.ui.components.SoftShadowIcon
import com.example.ui.components.floatingClayShadow
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.EnglishStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.model.AppRole
import com.example.ui.model.MostajelPhase2ViewModel
import com.example.ui.model.OrderStatus
import com.example.ui.screens.AccountAuthorizationScreen
import com.example.ui.screens.CustomerCheckoutScreen
import com.example.ui.screens.CustomerDispatchRadarScreen
import com.example.ui.screens.CustomerHomeScreen
import com.example.ui.screens.CustomerLiveFleetScreen
import com.example.ui.screens.CustomerLiveTrackingScreen
import com.example.ui.screens.CustomerOrderConfirmScreen
import com.example.ui.screens.CustomerOrdersScreen
import com.example.ui.screens.CustomerPriceApprovalScreen
import com.example.ui.screens.CustomerWalletScreen
import com.example.ui.screens.DesignSystemShowcaseScreen
import com.example.ui.screens.FirstInstallOnboardingScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OrderChatScreen
import com.example.ui.screens.ProviderActiveJobScreen
import com.example.ui.screens.ProviderEarningsScreen
import com.example.ui.screens.ProviderOnboardingScreen
import com.example.ui.screens.ProviderQuoteBuilderScreen
import com.example.ui.screens.ProviderRadarHomeScreen
import com.example.ui.theme.LocalMostajelColors
import com.example.ui.theme.MostajelTheme

object MostajelRoutes {
  const val CU_HOME = "cu_home"
  const val CU_CONFIRM = "cu_confirm"
  const val CU_RADAR = "cu_radar"
  const val CU_TRACKING = "cu_tracking"
  const val CU_LIVE_FLEET = "cu_live_fleet"
  const val CU_APPROVE_PRICE = "cu_approve_price"
  const val CU_CHECKOUT = "cu_checkout"
  const val CU_ORDERS = "cu_orders"
  const val CU_WALLET = "cu_wallet"

  const val PR_RADAR = "pr_radar"
  const val PR_ACTIVE_JOB = "pr_active_job"
  const val PR_QUOTE_BUILDER = "pr_quote_builder"
  const val PR_ONBOARDING = "pr_onboarding"
  const val PR_EARNINGS = "pr_earnings"

  const val SH_OTP_LOGIN = "sh_otp_login"
  const val SH_NOTIFICATIONS = "sh_notifications"
  const val SH_CHAT = "sh_chat"
  const val SH_DESIGN_SYSTEM = "sh_design_system"
}

private data class NavTab(val route: String, val label: String, val icon: ImageVector)

private fun homeRouteForType(accountType: AccountType?): String = when (accountType) {
  AccountType.PROVIDER -> MostajelRoutes.PR_RADAR
  AccountType.CLIENT, AccountType.ADMIN -> MostajelRoutes.CU_HOME
  null -> MostajelRoutes.SH_OTP_LOGIN
}

@Composable
fun MostajelApp(
  vm: MostajelPhase2ViewModel = run {
    val app = LocalContext.current.applicationContext as Application
    viewModel(factory = remember(app) { ViewModelProvider.AndroidViewModelFactory(app) })
  },
  pendingPushRoute: String? = null,
  onConsumePushRoute: () -> Unit = {},
) {
  val state by vm.state.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: MostajelRoutes.CU_HOME

  val activeAccount = state.activeAccount

  LaunchedEffect(pendingPushRoute, state.hasCompletedOnboarding) {
    if (!pendingPushRoute.isNullOrBlank()) {
      if (!state.hasCompletedOnboarding) {
        vm.completeFirstInstallOnboarding()
      } else {
        runCatching {
          navController.navigate(pendingPushRoute) { launchSingleTop = true }
        }
        onConsumePushRoute()
      }
    }
  }

  // Enforce strict session-based Customer vs Provider isolation:
  // - Signed out -> redirect to Account Login/Registration unless already there or viewing Design System
  // - Signed in as Client -> never view Provider routes
  // - Signed in as Provider -> never view Customer routes
  LaunchedEffect(activeAccount?.id, activeAccount?.accountType, currentRoute) {
    val allowedWhenSignedOut = currentRoute == MostajelRoutes.SH_OTP_LOGIN ||
      currentRoute == MostajelRoutes.SH_DESIGN_SYSTEM
    if (activeAccount == null && !allowedWhenSignedOut) {
      navController.navigate(MostajelRoutes.SH_OTP_LOGIN) {
        popUpTo(0) { inclusive = true }
        launchSingleTop = true
      }
    } else if (activeAccount?.accountType == AccountType.PROVIDER && currentRoute.startsWith("cu_")) {
      navController.navigate(MostajelRoutes.PR_RADAR) {
        popUpTo(0) { inclusive = true }
        launchSingleTop = true
      }
    } else if (activeAccount?.accountType == AccountType.CLIENT && currentRoute.startsWith("pr_")) {
      navController.navigate(MostajelRoutes.CU_HOME) {
        popUpTo(0) { inclusive = true }
        launchSingleTop = true
      }
    }
  }

  val navigateHomeForAccount: (AccountType) -> Unit = { accountType ->
    val target = homeRouteForType(accountType)
    navController.navigate(target) {
      popUpTo(0) { inclusive = true }
      launchSingleTop = true
    }
  }

  val strings = if (state.lang == AppLang.AR) ArabicStrings else EnglishStrings
  val layoutDir = if (state.lang == AppLang.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

  val navTabs = when (state.role) {
    AppRole.CUSTOMER -> listOf(
      NavTab(MostajelRoutes.CU_HOME, strings.navHome, Icons.Filled.Home),
      NavTab(MostajelRoutes.CU_ORDERS, strings.navOrders, Icons.AutoMirrored.Filled.ReceiptLong),
      NavTab(MostajelRoutes.CU_WALLET, strings.navWallet, Icons.Filled.AccountBalanceWallet),
      NavTab(MostajelRoutes.SH_NOTIFICATIONS, strings.navAlerts, Icons.Filled.Notifications),
    )
    AppRole.PROVIDER -> listOf(
      NavTab(MostajelRoutes.PR_RADAR, strings.navJobs, Icons.Filled.Radar),
      NavTab(MostajelRoutes.PR_ACTIVE_JOB, strings.activeJobTitle.take(10), Icons.Filled.Build),
      NavTab(MostajelRoutes.PR_EARNINGS, strings.navEarnings, Icons.Filled.MonetizationOn),
      NavTab(MostajelRoutes.PR_ONBOARDING, strings.navProfile, Icons.Filled.Badge),
    )
  }

  val showNavigationBar = activeAccount != null && currentRoute != MostajelRoutes.SH_OTP_LOGIN

  CompositionLocalProvider(
    LocalAppStrings provides strings,
    LocalLayoutDirection provides layoutDir,
  ) {
    MostajelTheme(darkTheme = state.darkMode, isAr = state.lang == AppLang.AR) {
      if (!state.hasCompletedOnboarding) {
        FirstInstallOnboardingScreen(
          lang = state.lang,
          onToggleLang = vm::toggleLang,
          onComplete = vm::completeFirstInstallOnboarding,
        )
      } else {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
          contentWindowInsets = WindowInsets.safeDrawing,
          containerColor = MaterialTheme.colorScheme.background,
          topBar = {
            MostajelTopHeader(
              currentRole = state.role,
              lang = state.lang,
              darkMode = state.darkMode,
              activeAccount = activeAccount,
              onToggleLang = vm::toggleLang,
              onToggleDark = vm::toggleDarkMode,
              onOpenNotifications = {
                if (activeAccount != null) {
                  navController.navigate(MostajelRoutes.SH_NOTIFICATIONS) { launchSingleTop = true }
                } else {
                  navController.navigate(MostajelRoutes.SH_OTP_LOGIN) { launchSingleTop = true }
                }
              },
              onOpenDesignSystem = { navController.navigate(MostajelRoutes.SH_DESIGN_SYSTEM) { launchSingleTop = true } },
              onOpenAccountsAuth = { navController.navigate(MostajelRoutes.SH_OTP_LOGIN) { launchSingleTop = true } },
            )
          },
          bottomBar = {
            if (!useRail && showNavigationBar) {
              val ext = LocalMostajelColors.current
              val navShape = RoundedCornerShape(28.dp)
              val activeColor = if (state.role == AppRole.PROVIDER) ext.skyBlue else ext.actionOrange
              val activeSoft = if (state.role == AppRole.PROVIDER) ext.skySoft else ext.actionOrangeSoft
              NavigationBar(
                containerColor = ext.cardSurface.copy(alpha = 0.98f),
                tonalElevation = 0.dp,
                modifier = Modifier
                  .padding(horizontal = 16.dp, vertical = 8.dp)
                  .floatingClayShadow(
                    shape = navShape,
                    shadowColor = ext.clayShadow,
                    elevation = 10.dp,
                    cornerRadiusDp = 28.dp,
                  )
                  .clip(navShape)
                  .border(
                    width = 0.9.dp,
                    color = ext.cardBorder,
                    shape = navShape,
                  ),
              ) {
                navTabs.forEach { tab ->
                  val isSelected = currentRoute == tab.route
                  NavigationBarItem(
                    selected = isSelected,
                    onClick = { navController.navigate(tab.route) { launchSingleTop = true } },
                    icon = {
                      SoftShadowIcon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (isSelected) activeColor else ext.mutedText,
                        shadowColor = if (isSelected) activeColor.copy(alpha = 0.30f) else Color.Black.copy(alpha = 0.12f),
                        shadowOffsetY = if (isSelected) 1.6.dp else 1.0.dp,
                        size = if (isSelected) 24.dp else 22.dp,
                      )
                    },
                    label = {
                      Text(
                        text = tab.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium,
                      )
                    },
                    colors = NavigationBarItemDefaults.colors(
                      selectedIconColor = activeColor,
                      selectedTextColor = activeColor,
                      indicatorColor = activeSoft,
                      unselectedIconColor = ext.mutedText,
                      unselectedTextColor = ext.mutedText,
                    ),
                    modifier = Modifier.testTag("bottom_nav_${tab.route}"),
                  )
                }
              }
            }
          },
        ) { innerPadding ->
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding),
          ) {
            if (useRail && showNavigationBar) {
              val ext = LocalMostajelColors.current
              val activeColor = if (state.role == AppRole.PROVIDER) ext.skyBlue else ext.actionOrange
              val activeSoft = if (state.role == AppRole.PROVIDER) ext.skySoft else ext.actionOrangeSoft
              NavigationRail(containerColor = ext.cardSurface) {
                navTabs.forEach { tab ->
                  val isSelected = currentRoute == tab.route
                  NavigationRailItem(
                    selected = isSelected,
                    onClick = { navController.navigate(tab.route) { launchSingleTop = true } },
                    icon = {
                      SoftShadowIcon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (isSelected) activeColor else ext.mutedText,
                        shadowColor = if (isSelected) activeColor.copy(alpha = 0.30f) else Color.Black.copy(alpha = 0.12f),
                        shadowOffsetY = if (isSelected) 1.6.dp else 1.0.dp,
                        size = if (isSelected) 25.dp else 22.dp,
                      )
                    },
                    label = { Text(tab.label, maxLines = 1) },
                    colors = NavigationRailItemDefaults.colors(
                      selectedIconColor = activeColor,
                      selectedTextColor = activeColor,
                      indicatorColor = activeSoft,
                      unselectedIconColor = ext.mutedText,
                      unselectedTextColor = ext.mutedText,
                    ),
                  )
                }
              }
            }

            Box(
              modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
              contentAlignment = Alignment.TopCenter,
            ) {
              Column(
                modifier = Modifier
                  .widthIn(max = 760.dp)
                  .fillMaxSize(),
              ) {
                NavHost(
                  navController = navController,
                  startDestination = MostajelRoutes.CU_HOME,
                  modifier = Modifier.weight(1f),
                ) {
                  // Customer Screens (only shown when logged in as Client)
                  composable(MostajelRoutes.CU_HOME) {
                    CustomerHomeScreen(
                      state = state,
                      onSelectService = { slug ->
                        vm.selectService(slug)
                        navController.navigate(MostajelRoutes.CU_CONFIRM)
                      },
                      onQuickOpenDiscovery = { method ->
                        vm.selectService(state.selectedServiceSlug)
                        vm.setProviderSearchMethod(method)
                        navController.navigate(MostajelRoutes.CU_CONFIRM)
                      },
                      onOpenActiveOrder = { navController.navigate(MostajelRoutes.CU_TRACKING) },
                      onOpenOtpLogin = { navController.navigate(MostajelRoutes.SH_OTP_LOGIN) },
                      onOpenLiveFleet = {
                        navController.navigate(MostajelRoutes.CU_LIVE_FLEET) { launchSingleTop = true }
                      },
                    )
                  }
                  composable(MostajelRoutes.CU_LIVE_FLEET) {
                    CustomerLiveFleetScreen(
                      state = state,
                      onRequestService = { slug ->
                        vm.selectService(slug)
                        navController.navigate(MostajelRoutes.CU_CONFIRM)
                      },
                      onBack = { navController.popBackStack() },
                    )
                  }
                  composable(MostajelRoutes.CU_CONFIRM) {
                    CustomerOrderConfirmScreen(
                      state = state,
                      onSelectSearchMethod = vm::setProviderSearchMethod,
                      onSearchQueryChange = vm::setProviderSearchQuery,
                      onSelectRadiusKm = vm::setProviderSearchRadiusKm,
                      onSelectSortMode = vm::setProviderSortMode,
                      onSelectTypeFilter = vm::setProviderTypeFilter,
                      onToggleMinRating48 = vm::toggleFilterMinRating48,
                      onToggleUnder15Mins = vm::toggleFilterUnder15Mins,
                      onResetFilters = vm::resetProviderFilters,
                      onSelectProvider = vm::selectProviderForOrder,
                      onSelectPickupPlace = vm::selectPickupPlace,
                      onUpdatePickupFromGps = vm::updatePickupFromGps,
                      onSelectDropoffWorkshop = vm::selectDropoffWorkshop,
                      onUpdateLaundryDetails = vm::updateLaundryDetails,
                      onToggleHeatmap = vm::toggleHeatmapLayer,
                      onSelectHeatmapCategory = vm::setHeatmapCategory,
                      onSelectMapScope = vm::setMapScopeMode,
                      onSelectHeatmapHotspot = vm::selectHeatmapHotspot,
                      onOrderNow = {
                        if (!state.isClientAuthorized) {
                          vm.setAuthRequiredFeedback(isProviderGate = false)
                          navController.navigate(MostajelRoutes.SH_OTP_LOGIN) { launchSingleTop = true }
                        } else {
                          vm.placeOrderNow()
                          navController.navigate(MostajelRoutes.CU_RADAR)
                        }
                      },
                      onBack = { navController.popBackStack() },
                    )
                  }
                  composable(MostajelRoutes.CU_RADAR) {
                    CustomerDispatchRadarScreen(
                      state = state,
                      onTickCountdown = vm::tickMatchingCountdown,
                      onWidenRadius = vm::widenSearchRadius,
                      onSimulateAccepted = {
                        vm.advanceOrderStatus(OrderStatus.ON_THE_WAY)
                        navController.navigate(MostajelRoutes.CU_TRACKING)
                      },
                      onCancel = {
                        vm.advanceOrderStatus(OrderStatus.CANCELLED)
                        navController.popBackStack(MostajelRoutes.CU_HOME, inclusive = false)
                      },
                    )
                  }
                  composable(MostajelRoutes.CU_TRACKING) {
                    CustomerLiveTrackingScreen(
                      state = state,
                      onOpenChat = { navController.navigate(MostajelRoutes.SH_CHAT) },
                      onOpenPriceApproval = { navController.navigate(MostajelRoutes.CU_APPROVE_PRICE) },
                      onSimulateLateSla = { vm.advanceOrderStatus(OrderStatus.INSPECTING, triggerLateSla = true) },
                      onGoCheckout = { navController.navigate(MostajelRoutes.CU_CHECKOUT) },
                      onBack = { navController.popBackStack() },
                    )
                  }
                  composable(MostajelRoutes.CU_APPROVE_PRICE) {
                    CustomerPriceApprovalScreen(
                      state = state,
                      onApprove = {
                        vm.approveFinalQuote()
                        navController.navigate(MostajelRoutes.CU_CHECKOUT)
                      },
                      onRejectWithReason = { reason ->
                        vm.rejectFinalQuoteAndOpenDispute(reason)
                        navController.popBackStack()
                      },
                      onBack = { navController.popBackStack() },
                    )
                  }
                  composable(MostajelRoutes.CU_CHECKOUT) {
                    CustomerCheckoutScreen(
                      state = state,
                      onSelectPayment = vm::selectPaymentMethod,
                      onToggleUseWallet = vm::toggleUseWalletInCheckout,
                      onSetRating = vm::setRating,
                      onCompletePayment = {
                        vm.completeCheckoutPayment()
                        navController.navigate(MostajelRoutes.CU_ORDERS) {
                          popUpTo(MostajelRoutes.CU_HOME)
                        }
                      },
                      onBack = { navController.popBackStack() },
                      onSubmitOrderRating = vm::submitOrderRating,
                      onDismissRatingFeedback = vm::dismissRatingFeedback,
                    )
                  }
                  composable(MostajelRoutes.CU_ORDERS) {
                    CustomerOrdersScreen(
                      state = state,
                      onSetPreviewMode = vm::setPreviewMode,
                      onOpenActiveOrder = { navController.navigate(MostajelRoutes.CU_TRACKING) },
                      onSubmitOrderRating = vm::submitOrderRating,
                      onDismissRatingFeedback = vm::dismissRatingFeedback,
                    )
                  }
                  composable(MostajelRoutes.CU_WALLET) {
                    CustomerWalletScreen(
                      state = state,
                      onTopUpWallet = vm::topUpWallet,
                      onSelectSavedPlace = vm::selectPickupPlace,
                      onSelectWalletGateway = vm::selectWalletGatewayMethod,
                      onAuthorizeGatewayTopUp = vm::topUpWalletViaGateway,
                      onReleaseEscrowHold = vm::releaseEscrowHold,
                      onRefundEscrowHold = vm::refundEscrowHold,
                      onDismissWalletFeedback = vm::dismissWalletFeedback,
                    )
                  }

                  // Provider Screens (only shown when logged in as Provider)
                  composable(MostajelRoutes.PR_RADAR) {
                    ProviderRadarHomeScreen(
                      state = state,
                      onToggleOnline = vm::toggleProviderOnline,
                      onSetMyEta = vm::setMyProviderEta,
                      onTickCountdown = vm::tickMatchingCountdown,
                      onAcceptOffer = {
                        if (!state.isProviderAuthorizedForDispatch) {
                          vm.setAuthRequiredFeedback(isProviderGate = true)
                          navController.navigate(MostajelRoutes.SH_OTP_LOGIN) { launchSingleTop = true }
                        } else {
                          vm.advanceOrderStatus(OrderStatus.ACCEPTED)
                          navController.navigate(MostajelRoutes.PR_ACTIVE_JOB)
                        }
                      },
                      onOpenActiveJob = { navController.navigate(MostajelRoutes.PR_ACTIVE_JOB) },
                      onOpenAccountsAuth = { navController.navigate(MostajelRoutes.SH_OTP_LOGIN) { launchSingleTop = true } },
                      onToggleHeatmap = vm::toggleHeatmapLayer,
                      onSelectHeatmapCategory = vm::setHeatmapCategory,
                      onSelectMapScope = vm::setMapScopeMode,
                      onSelectHeatmapHotspot = vm::selectHeatmapHotspot,
                      onSelectRadiusKm = vm::setProviderSearchRadiusKm,
                    )
                  }
                  composable(MostajelRoutes.PR_ACTIVE_JOB) {
                    ProviderActiveJobScreen(
                      state = state,
                      onAdvanceStatus = { vm.advanceOrderStatus(it) },
                      onAddBeforePhoto = vm::addTowingBeforePhoto,
                      onAddAfterPhoto = vm::addTowingAfterPhoto,
                      onOpenQuoteBuilder = { navController.navigate(MostajelRoutes.PR_QUOTE_BUILDER) },
                      onOpenChat = { navController.navigate(MostajelRoutes.SH_CHAT) },
                      onDismissGateError = vm::dismissJobGateError,
                    )
                  }
                  composable(MostajelRoutes.PR_QUOTE_BUILDER) {
                    ProviderQuoteBuilderScreen(
                      state = state,
                      onSubmitQuote = { items ->
                        vm.submitItemizedQuote(items)
                        navController.popBackStack()
                      },
                      onBack = { navController.popBackStack() },
                    )
                  }
                  composable(MostajelRoutes.PR_ONBOARDING) {
                    ProviderOnboardingScreen(
                      state = state,
                      onChangeMyStatus = vm::setMyProviderStatus,
                      onAddKycDoc = vm::addKycDocUri,
                      onSubmitApplication = vm::submitMyProviderApplication,
                    )
                  }
                  composable(MostajelRoutes.PR_EARNINGS) {
                    ProviderEarningsScreen(state = state)
                  }

                  // Shared Account / Auth & Utility Screens
                  composable(MostajelRoutes.SH_OTP_LOGIN) {
                    AccountAuthorizationScreen(
                      state = state,
                      onPhoneChange = vm::updatePhone,
                      onSendOtp = vm::sendOtp,
                      onOtpChange = vm::updateOtp,
                      onRegisterClient = { fullName, phone, email, city, otp ->
                        vm.registerClientAccount(
                          fullName = fullName,
                          phoneRaw = phone,
                          email = email,
                          city = city,
                          otpCode = otp,
                        )
                      },
                      onRegisterProvider = { fullName, displayAr, displayEn, phone, isCompany, city, slugs, price, eta, crNo, docs, otp ->
                        vm.registerProviderAccount(
                          fullName = fullName,
                          displayNameAr = displayAr,
                          displayNameEn = displayEn,
                          phoneRaw = phone,
                          isCompany = isCompany,
                          city = city,
                          serviceSlugs = slugs,
                          basePriceSar = price,
                          etaMins = eta,
                          commercialRegNo = crNo,
                          kycDocRefs = docs,
                          otpCode = otp,
                        )
                      },
                      onSignInAccount = { phone, type, otp ->
                        vm.signInAccount(phoneRaw = phone, targetType = type, otpCode = otp) { signedType ->
                          navigateHomeForAccount(signedType)
                        }
                      },
                      onSwitchAccount = { accId ->
                        vm.switchActiveAccount(accId) { accType ->
                          navigateHomeForAccount(accType)
                        }
                      },
                      onSignOut = vm::signOutAccount,
                      onRefreshAuth = vm::refreshAuthorizationStatus,
                      onContinueToHome = navigateHomeForAccount,
                      onDismissFeedback = vm::dismissAuthFeedback,
                      onBack = {
                        val acc = state.activeAccount
                        if (acc != null) {
                          navigateHomeForAccount(acc.accountType)
                        }
                      },
                    )
                  }
                  composable(MostajelRoutes.SH_NOTIFICATIONS) {
                    NotificationsScreen(
                      state = state,
                      onRefreshPushStatus = vm::refreshPushPermissionStatus,
                      onSyncFcmToken = vm::syncFcmToken,
                      onSimulateOrderPush = vm::simulateIncomingOrderPush,
                      onSimulateEmergencyPush = vm::simulateEmergencyDispatchPush,
                      onSimulateChatPush = vm::simulateIncomingChatPush,
                    )
                  }
                  composable(MostajelRoutes.SH_CHAT) {
                    OrderChatScreen(
                      state = state,
                      onSendMessage = vm::sendChatMessage,
                      onBack = { navController.popBackStack() },
                    )
                  }
                  composable(MostajelRoutes.SH_DESIGN_SYSTEM) {
                    DesignSystemShowcaseScreen(
                      state = state,
                      onSetPreviewMode = vm::setPreviewMode,
                      onOpenOtpLogin = { navController.navigate(MostajelRoutes.SH_OTP_LOGIN) },
                      onBack = { navController.popBackStack() },
                    )
                  }
                }
                MostajelCopyrightFooter(lang = state.lang)
              }
            }
          }
        }
      }
      }
    }
  }
}
