package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AccountType
import com.example.data.local.UserAccountUi
import com.example.ui.components.Clay3DPod
import com.example.ui.components.Clay3DVectorIcon
import com.example.ui.components.MostajelCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.ProviderStatusPill
import com.example.ui.components.SecondaryOutlineButton
import com.example.ui.components.SoftShadowIcon
import com.example.ui.components.SubScreenHeader
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.model.MostajelPhase2State
import com.example.ui.model.ProviderStatus
import com.example.ui.theme.LocalMostajelColors

private enum class AuthPortalTab {
  REGISTER_CLIENT,
  REGISTER_PROVIDER,
  SIGN_IN_SWITCH,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountAuthorizationScreen(
  state: MostajelPhase2State,
  onPhoneChange: (String) -> Unit,
  onSendOtp: () -> Unit,
  onOtpChange: (String) -> Unit,
  onRegisterClient: (fullName: String, phone: String, email: String, city: String, otp: String) -> Unit,
  onRegisterProvider: (
    fullName: String,
    displayNameAr: String,
    displayNameEn: String,
    phone: String,
    isCompany: Boolean,
    city: String,
    serviceSlugs: List<String>,
    basePriceSar: Int,
    etaMins: Int,
    commercialRegNo: String,
    kycDocRefs: List<String>,
    otp: String,
  ) -> Unit,
  onSignInAccount: (phone: String, type: AccountType, otp: String) -> Unit,
  onSwitchAccount: (String) -> Unit,
  onSignOut: () -> Unit,
  onRefreshAuth: () -> Unit,
  onContinueToHome: (AccountType) -> Unit = {},
  onDismissFeedback: () -> Unit,
  onBack: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val isAr = state.lang == AppLang.AR

  var activeTab by remember {
    mutableStateOf(
      if (state.activeAccount?.accountType == AccountType.PROVIDER) {
        AuthPortalTab.REGISTER_PROVIDER
      } else {
        AuthPortalTab.REGISTER_CLIENT
      },
    )
  }

  // Client Registration Form State
  var clientFullName by remember { mutableStateOf("") }
  var clientEmail by remember { mutableStateOf("") }
  var selectedCity by remember { mutableStateOf("Riyadh") }

  // Provider Registration Form State
  var providerIsCompany by remember { mutableStateOf(false) }
  var providerOwnerName by remember { mutableStateOf("") }
  var providerDisplayAr by remember { mutableStateOf("") }
  var providerDisplayEn by remember { mutableStateOf("") }
  var providerCommercialReg by remember { mutableStateOf("") }
  var providerBasePrice by remember { mutableStateOf("95") }
  var providerEtaMins by remember { mutableIntStateOf(15) }
  val providerSelectedSlugs = remember { mutableStateListOf("plumbing") }
  val providerKycDocs = remember { mutableStateListOf("national_id_saudi.jpg") }

  // Sign-In Account Type
  var signInTargetType by remember { mutableStateOf(AccountType.CLIENT) }

  val kycPhotoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      val name = uri.lastPathSegment ?: "kyc_doc_${providerKycDocs.size + 1}.jpg"
      providerKycDocs.add(name)
    }
  }

  val saudiCities = listOf(
    "Riyadh" to "الرياض",
    "Jeddah" to "جدة",
    "Dammam" to "الدمام",
    "Makkah" to "مكة المكرمة",
    "Khobar" to "الخبر",
  )

  val listState = rememberLazyListState()
  val feedbackMsg = if (isAr) state.authFeedbackAr else state.authFeedbackEn

  LaunchedEffect(state.authFeedbackEn, state.authFeedbackAr, state.authFeedbackIsError) {
    if (!state.authFeedbackEn.isNullOrBlank() && !state.authFeedbackIsError) {
      listState.animateScrollToItem(0)
    }
  }

  Column(modifier = Modifier.fillMaxSize()) {
    SubScreenHeader(
      title = strings.accountsAuthTitle,
      subtitle = if (state.backendConnectedMode) {
        if (isAr) "متصل بقاعدة بيانات MySQL API" else "Connected to MySQL REST API"
      } else {
        if (isAr) "تخزين محلي متطابق مع مخطط MySQL 8.0" else "Local Room Mirror • MySQL 8.0 Schema Ready"
      },
      showBack = state.activeAccount != null,
      onBack = onBack,
    )

    if (!feedbackMsg.isNullOrBlank()) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (state.authFeedbackIsError) ext.errorSoft else ext.actionOrangeSoft,
        border = BorderStroke(
          1.dp,
          if (state.authFeedbackIsError) MaterialTheme.colorScheme.error.copy(alpha = 0.4f) else ext.actionOrange.copy(alpha = 0.4f),
        ),
        onClick = onDismissFeedback,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp)
          .testTag("auth_feedback_banner"),
      ) {
        Text(
          text = feedbackMsg,
          color = if (state.authFeedbackIsError) MaterialTheme.colorScheme.error else ext.actionOrange,
          style = MaterialTheme.typography.bodyMedium,
          modifier = Modifier.padding(14.dp),
        )
      }
    }

    LazyColumn(
      state = listState,
      modifier = Modifier.weight(1f),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {

      // Active Session & Authorization Card
      item {
        ActiveAccountAuthorizationCard(
          account = state.activeAccount,
          isAr = isAr,
          backendConnected = state.backendConnectedMode,
          onRefreshAuth = onRefreshAuth,
          onSignOut = onSignOut,
          onContinueToHome = onContinueToHome,
        )
      }

      // Strict 3-Color Segmented Portal Tabs (Client / Provider / Sign-In & Switch)
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ext.cardSurfaceBottom)
            .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          val tabs = listOf(
            Triple(AuthPortalTab.REGISTER_CLIENT, strings.clientAccountTab, "tab_register_client"),
            Triple(AuthPortalTab.REGISTER_PROVIDER, strings.providerAccountTab, "tab_register_provider"),
            Triple(AuthPortalTab.SIGN_IN_SWITCH, strings.signInSwitchTab, "tab_account_signin"),
          )
          tabs.forEach { (tab, label, tag) ->
            val selected = activeTab == tab
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (selected) ext.actionOrange else Color.Transparent,
              onClick = { activeTab = tab },
              modifier = Modifier
                .weight(1f)
                .testTag(tag),
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (selected) Color.White else ext.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
              )
            }
          }
        }
      }

      when (activeTab) {
        AuthPortalTab.REGISTER_CLIENT -> {
          item {
            MostajelCard {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = ext.actionOrange)
                  Text(
                    text = if (isAr) "إنشاء حساب عميل جديد (MySQL)" else "Create New Client Account (MySQL)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  )
                }

                OutlinedTextField(
                  value = clientFullName,
                  onValueChange = { clientFullName = it },
                  label = { Text(if (isAr) "الاسم الكامل للعميل *" else "Client Full Name *") },
                  leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                  singleLine = true,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_client_name"),
                )

                OutlinedTextField(
                  value = clientEmail,
                  onValueChange = { clientEmail = it },
                  label = { Text(if (isAr) "البريد الإلكتروني (اختياري)" else "Email Address (Optional)") },
                  leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                  singleLine = true,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_client_email"),
                )

                Text(
                  text = if (isAr) "المدينة" else "City",
                  style = MaterialTheme.typography.labelLarge,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  saudiCities.forEach { (en, ar) ->
                    FilterChip(
                      selected = selectedCity == en,
                      onClick = { selectedCity = en },
                      label = { Text(if (isAr) ar else en) },
                      modifier = Modifier.testTag("chip_city_${en.lowercase()}"),
                    )
                  }
                }
              }
            }
          }

          item {
            MostajelCard {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                PhoneAndOtpSection(
                  state = state,
                  onPhoneChange = onPhoneChange,
                  onSendOtp = onSendOtp,
                  onOtpChange = onOtpChange,
                )

                PrimaryActionButton(
                  text = if (isAr) "إنشاء وتفويض حساب العميل" else "Create & Authorize Client Account",
                  onClick = {
                    onRegisterClient(
                      clientFullName,
                      state.phoneInput,
                      clientEmail,
                      selectedCity,
                      state.otpInput,
                    )
                  },
                  modifier = Modifier.testTag("btn_register_client_submit"),
                )
              }
            }
          }
        }

        AuthPortalTab.REGISTER_PROVIDER -> {
          item {
            MostajelCard {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Filled.Build, contentDescription = null, tint = ext.actionOrange)
                  Text(
                    text = if (isAr) "إنشاء حساب مقدم خدمة وطلب اعتماد" else "Create Provider Account & Authorization",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  )
                }

                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = ext.limeSoft,
                  border = BorderStroke(1.dp, ext.limeAccent.copy(alpha = 0.45f)),
                ) {
                  Text(
                    text = if (isAr) {
                      "يُحفظ الحساب في MySQL بحالة (قيد المراجعة) ولا يُفوّض لاستقبال الطلبات إلا بعد اعتماده من لوحة إدارة React."
                    } else {
                      "Saved to MySQL as UNDER_REVIEW. Job dispatch authorization unlocks once approved in your React Admin Dashboard."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.actionOrange,
                    modifier = Modifier.padding(10.dp),
                  )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  FilterChip(
                    selected = !providerIsCompany,
                    onClick = { providerIsCompany = false },
                    label = { Text(if (isAr) "فني فرد" else "Individual Tech") },
                    modifier = Modifier.testTag("chip_provider_type_individual"),
                  )
                  FilterChip(
                    selected = providerIsCompany,
                    onClick = { providerIsCompany = true },
                    label = { Text(if (isAr) "شركة / مؤسسة" else "Company / Fleet") },
                    modifier = Modifier.testTag("chip_provider_type_company"),
                  )
                }

                OutlinedTextField(
                  value = providerOwnerName,
                  onValueChange = { providerOwnerName = it },
                  label = { Text(if (isAr) "اسم المالك أو المسؤول *" else "Owner / Manager Full Name *") },
                  leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                  singleLine = true,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_provider_owner_name"),
                )

                OutlinedTextField(
                  value = providerDisplayAr,
                  onValueChange = { providerDisplayAr = it },
                  label = { Text(if (isAr) "اسم النشاط بالعربية" else "Business Display Name (AR)") },
                  singleLine = true,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_provider_name_ar"),
                )

                OutlinedTextField(
                  value = providerDisplayEn,
                  onValueChange = { providerDisplayEn = it },
                  label = { Text(if (isAr) "اسم النشاط بالإنجليزية" else "Business Display Name (EN)") },
                  singleLine = true,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_provider_name_en"),
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  OutlinedTextField(
                    value = providerCommercialReg,
                    onValueChange = { providerCommercialReg = it },
                    label = { Text(if (isAr) "السجل التجاري / الهوية" else "CR / National ID") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                      .weight(1.3f)
                      .testTag("input_provider_cr"),
                  )
                  OutlinedTextField(
                    value = providerBasePrice,
                    onValueChange = { providerBasePrice = it.filter { ch -> ch.isDigit() } },
                    label = { Text(if (isAr) "الحد الأدنى (ر.س)" else "Base Fee (SAR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                      .weight(0.9f)
                      .testTag("input_provider_base_price"),
                  )
                }
              }
            }
          }

          item {
            MostajelCard {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Text(
                  text = if (isAr) "الخدمات المقدمة (${providerSelectedSlugs.size})" else "Services Offered (${providerSelectedSlugs.size})",
                  style = MaterialTheme.typography.labelLarge,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  state.services.forEach { svc ->
                    val chosen = providerSelectedSlugs.contains(svc.slug)
                    FilterChip(
                      selected = chosen,
                      onClick = {
                        if (chosen && providerSelectedSlugs.size > 1) {
                          providerSelectedSlugs.remove(svc.slug)
                        } else if (!chosen) {
                          providerSelectedSlugs.add(svc.slug)
                        }
                      },
                      label = { Text(if (isAr) svc.nameAr else svc.nameEn) },
                      modifier = Modifier.testTag("chip_provider_svc_${svc.slug}"),
                    )
                  }
                }

                Text(
                  text = if (isAr) "وقت الوصول التقريبي" else "Estimated Arrival ETA",
                  style = MaterialTheme.typography.labelLarge,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  listOf(10, 15, 20, 30).forEach { mins ->
                    FilterChip(
                      selected = providerEtaMins == mins,
                      onClick = { providerEtaMins = mins },
                      label = { Text(if (isAr) "$mins د" else "$mins min") },
                    )
                  }
                }

                Text(
                  text = if (isAr) "مستندات التوثيق KYC (${providerKycDocs.size})" else "KYC Documents (${providerKycDocs.size})",
                  style = MaterialTheme.typography.labelLarge,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  providerKycDocs.forEach { doc ->
                    Surface(shape = RoundedCornerShape(8.dp), color = ext.actionOrangeSoft) {
                      Text(
                        text = "✓ $doc",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.actionOrange,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      )
                    }
                  }
                }
                SecondaryOutlineButton(
                  text = if (isAr) "إرفاق هوية أو رخصة (Photo Picker)" else "Attach ID / License (Photo Picker)",
                  onClick = {
                    kycPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                  },
                  modifier = Modifier.testTag("btn_provider_kyc_picker"),
                )
              }
            }
          }

          item {
            MostajelCard {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                PhoneAndOtpSection(
                  state = state,
                  onPhoneChange = onPhoneChange,
                  onSendOtp = onSendOtp,
                  onOtpChange = onOtpChange,
                )

                PrimaryActionButton(
                  text = if (isAr) "تسجيل حساب مقدم الخدمة وطلب الاعتماد" else "Register Provider Account & Request Auth",
                  onClick = {
                    onRegisterProvider(
                      providerOwnerName,
                      providerDisplayAr,
                      providerDisplayEn,
                      state.phoneInput,
                      providerIsCompany,
                      selectedCity,
                      providerSelectedSlugs.toList(),
                      providerBasePrice.toIntOrNull() ?: 95,
                      providerEtaMins,
                      providerCommercialReg,
                      providerKycDocs.toList(),
                      state.otpInput,
                    )
                  },
                  modifier = Modifier.testTag("btn_register_provider_submit"),
                )
              }
            }
          }
        }

        AuthPortalTab.SIGN_IN_SWITCH -> {
          item {
            MostajelCard {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Text(
                  text = if (isAr) "دخول وتوثيق حساب مسجل" else "Sign In to Registered Account",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  FilterChip(
                    selected = signInTargetType == AccountType.CLIENT,
                    onClick = { signInTargetType = AccountType.CLIENT },
                    label = { Text(AccountType.CLIENT.let { if (isAr) it.labelAr else it.labelEn }) },
                    modifier = Modifier.testTag("chip_signin_type_client"),
                  )
                  FilterChip(
                    selected = signInTargetType == AccountType.PROVIDER,
                    onClick = { signInTargetType = AccountType.PROVIDER },
                    label = { Text(AccountType.PROVIDER.let { if (isAr) it.labelAr else it.labelEn }) },
                    modifier = Modifier.testTag("chip_signin_type_provider"),
                  )
                }

                PhoneAndOtpSection(
                  state = state,
                  onPhoneChange = onPhoneChange,
                  onSendOtp = onSendOtp,
                  onOtpChange = onOtpChange,
                )

                PrimaryActionButton(
                  text = strings.verifyOtp,
                  onClick = {
                    onSignInAccount(state.phoneInput, signInTargetType, state.otpInput)
                  },
                  modifier = Modifier.testTag("btn_verify_otp"),
                )
              }
            }
          }

          item {
            Text(
              text = if (isAr) "الحسابات المسجلة وتفويضاتها (${state.accounts.size})" else "Registered Accounts & Authorizations (${state.accounts.size})",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
          }

          state.accounts.forEach { acc ->
            item(key = acc.id) {
              AccountDirectoryRowCard(
                account = acc,
                isAr = isAr,
                onActivate = { onSwitchAccount(acc.id) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ActiveAccountAuthorizationCard(
  account: UserAccountUi?,
  isAr: Boolean,
  backendConnected: Boolean,
  onRefreshAuth: () -> Unit,
  onSignOut: () -> Unit,
  onContinueToHome: (AccountType) -> Unit = {},
) {
  val ext = LocalMostajelColors.current
  val strings = LocalAppStrings.current
  val isProvider = account?.accountType == AccountType.PROVIDER
  val roleAccent = if (isProvider) ext.skyBlue else ext.successGreen
  val roleSoft = if (isProvider) ext.skySoft else ext.successGreenSoft

  MostajelCard(
    borderColor = if (account != null) roleAccent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.error.copy(alpha = 0.45f),
    modifier = Modifier.testTag("card_active_account_auth"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (account == null) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Clay3DPod(
            baseColor = ext.errorSoft,
            highlightColor = ext.clayHighlight,
            shadowColor = MaterialTheme.colorScheme.error.copy(alpha = 0.35f),
            size = 44.dp,
            cornerRadius = 14.dp,
          ) {
            Clay3DVectorIcon(
              imageVector = Icons.Filled.Lock,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              size = 22.dp,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (isAr) "لا يوجد حساب مفوّض حالياً" else "No Active Authorized Session",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.error,
            )
            Text(
              text = if (isAr) "أنشئ حساب عميل أو مقدم خدمة أو سجّل الدخول لتفعيل التفويض" else "Create a Client or Provider account or sign in below to authorize actions",
              style = MaterialTheme.typography.bodySmall,
              color = ext.mutedText,
            )
          }
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
          ) {
            Clay3DPod(
              baseColor = roleSoft,
              highlightColor = ext.clayHighlight,
              shadowColor = roleAccent,
              size = 46.dp,
              cornerRadius = 14.dp,
            ) {
              Clay3DVectorIcon(
                imageVector = if (isProvider) Icons.Filled.Badge else Icons.Filled.VerifiedUser,
                contentDescription = null,
                tint = roleAccent,
                size = 24.dp,
              )
            }
            Column {
              Text(
                text = account.fullName,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${if (isAr) account.accountType.labelAr else account.accountType.labelEn} • ${account.phoneE164}",
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedText,
              )
            }
          }
          if (isProvider && account.providerApprovalStatus != null) {
            ProviderStatusPill(account.providerApprovalStatus, if (isAr) AppLang.AR else AppLang.EN)
          } else {
            Surface(shape = RoundedCornerShape(50), color = ext.successGreenSoft) {
              Text(
                text = if (isAr) "مفوّض" else "Authorized",
                color = ext.successGreen,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AuthPermissionBadge(
            label = if (isAr) "حجز الطلبات" else "Book Orders",
            granted = account.canBookOrders,
            modifier = Modifier.weight(1f),
          )
          AuthPermissionBadge(
            label = if (isAr) "استقبال المهام" else "Accept Jobs",
            granted = account.canAcceptJobs,
            modifier = Modifier.weight(1f),
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(Icons.Filled.Storage, contentDescription = null, tint = roleAccent, modifier = Modifier.size(15.dp))
          Text(
            text = if (backendConnected) {
              "MySQL Bearer Session • #${account.sessionFingerprint}"
            } else {
              if (isAr) "جلسة MySQL/Room #${account.sessionFingerprint} • ${account.authorizationNotes}"
              else "MySQL/Room Session #${account.sessionFingerprint} • ${account.authorizationNotes}"
            },
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }

        PrimaryActionButton(
          text = when {
            isProvider && isAr -> "الانتقال إلى صفحة مقدم الخدمة"
            isProvider -> "Open Provider Dashboard"
            isAr -> "الانتقال إلى صفحة العميل"
            else -> "Open Customer Home"
          },
          containerColor = roleAccent,
          onClick = { onContinueToHome(account.accountType) },
          modifier = Modifier.testTag("btn_continue_to_home"),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = roleSoft,
            onClick = onRefreshAuth,
            modifier = Modifier
              .weight(1f)
              .testTag("btn_refresh_auth"),
          ) {
            Row(
              modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              SoftShadowIcon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = null,
                tint = roleAccent,
                size = 16.dp,
                shadowColor = roleAccent.copy(alpha = 0.26f),
              )
              Spacer(Modifier.width(5.dp))
              Text(
                text = strings.refreshAuthBtn,
                color = roleAccent,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = ext.errorSoft,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
            onClick = onSignOut,
            modifier = Modifier
              .weight(1f)
              .testTag("btn_sign_out"),
          ) {
            Row(
              modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              SoftShadowIcon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                size = 16.dp,
                shadowColor = MaterialTheme.colorScheme.error.copy(alpha = 0.26f),
              )
              Spacer(Modifier.width(5.dp))
              Text(
                text = strings.signOutBtn,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AuthPermissionBadge(
  label: String,
  granted: Boolean,
  modifier: Modifier = Modifier,
) {
  val ext = LocalMostajelColors.current
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (granted) ext.limeSoft else ext.cardSurfaceBottom,
    border = BorderStroke(1.dp, if (granted) ext.limeAccent.copy(alpha = 0.5f) else ext.cardBorder),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = if (granted) Icons.Filled.CheckCircle else Icons.Filled.Lock,
        contentDescription = null,
        tint = if (granted) ext.actionOrange else ext.mutedText,
        modifier = Modifier.size(15.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = if (granted) ext.actionOrange else ext.mutedText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun PhoneAndOtpSection(
  state: MostajelPhase2State,
  onPhoneChange: (String) -> Unit,
  onSendOtp: () -> Unit,
  onOtpChange: (String) -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val isAr = state.lang == AppLang.AR

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OutlinedTextField(
      value = state.phoneInput,
      onValueChange = onPhoneChange,
      label = { Text(strings.phoneLabel) },
      leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null) },
      prefix = { Text("+966 ") },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("otp_phone_input"),
    )

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(Icons.Filled.Lock, contentDescription = null, tint = ext.actionOrange, modifier = Modifier.size(15.dp))
      Text(strings.otpRateLimitHint, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
    }

    SecondaryOutlineButton(
      text = strings.sendOtp,
      onClick = onSendOtp,
      modifier = Modifier.testTag("btn_send_otp"),
    )

    val otpStatusMsg = if (isAr) state.otpStatus.messageAr else state.otpStatus.messageEn
    if (otpStatusMsg.isNotBlank()) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (state.otpStatus.isError) ext.errorSoft else ext.limeSoft,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("otp_status_banner"),
      ) {
        Text(
          text = otpStatusMsg,
          color = if (state.otpStatus.isError) MaterialTheme.colorScheme.error else ext.actionOrange,
          style = MaterialTheme.typography.bodySmall,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
      }
    }

    OutlinedTextField(
      value = state.otpInput,
      onValueChange = onOtpChange,
      label = { Text(strings.otpCodeLabel) },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("otp_code_input"),
    )
  }
}

@Composable
private fun AccountDirectoryRowCard(
  account: UserAccountUi,
  isAr: Boolean,
  onActivate: () -> Unit,
) {
  val ext = LocalMostajelColors.current
  MostajelCard(
    borderColor = if (account.isActiveSession) ext.actionOrange else null,
    modifier = Modifier.testTag("account_card_${account.id}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier = Modifier
              .size(10.dp)
              .clip(CircleShape)
              .background(if (account.isActiveSession) ext.limeAccent else ext.mutedText.copy(alpha = 0.4f)),
          )
          Text(
            text = account.fullName,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Text(
          text = "${if (isAr) account.accountType.labelAr else account.accountType.labelEn} • ${account.phoneE164} • ${account.city}",
          style = MaterialTheme.typography.bodySmall,
          color = ext.mutedText,
        )
        if (account.accountType == AccountType.PROVIDER && account.providerApprovalStatus != null) {
          ProviderStatusPill(account.providerApprovalStatus, if (isAr) AppLang.AR else AppLang.EN)
        }
      }
      Spacer(Modifier.width(8.dp))
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (account.isActiveSession) ext.actionOrange else ext.actionOrangeSoft,
        onClick = onActivate,
        modifier = Modifier.testTag("btn_switch_account_${account.id}"),
      ) {
        Text(
          text = if (account.isActiveSession) {
            if (isAr) "نشط" else "Active"
          } else {
            if (isAr) "تفعيل" else "Activate"
          },
          color = if (account.isActiveSession) Color.White else ext.actionOrange,
          style = MaterialTheme.typography.labelMedium,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
      }
    }
  }
}
