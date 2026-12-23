package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.PaymentGatewayMethod
import com.example.data.remote.PaymentGatewayValidator
import com.example.data.remote.SaudiPaymentGatewayConfig
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.model.EscrowHoldUi
import com.example.ui.model.EscrowStatus
import com.example.ui.model.WalletTxUi
import com.example.ui.theme.LocalMostajelColors

@Composable
fun EscrowVaultHeroCard(
  availableSar: Double,
  escrowHeldSar: Double,
  totalReleasedSar: Double,
  totalRefundedSar: Double,
  lang: AppLang,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val isAr = lang == AppLang.AR
  val vaultShape = RoundedCornerShape(28.dp)

  Box(
    modifier = modifier
      .fillMaxWidth()
      .testTag("escrow_vault_hero_card")
      .shadow(16.dp, vaultShape, ambientColor = ext.brandNavy, spotColor = ext.brandNavy)
      .clip(vaultShape)
      .background(
        Brush.linearGradient(
          colors = listOf(ext.brandNavy, ext.brandGradientEnd, ext.successGreen.copy(alpha = 0.85f)),
        ),
      )
      .padding(22.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Clay3DVectorIcon(
            imageVector = Icons.Filled.AccountBalanceWallet,
            contentDescription = null,
            tint = ext.warningAmber,
            size = 24.dp,
          )
          Column {
            Text(
              text = if (isAr) "محفظة الضمان الرقمية (SAR)" else "SAR Digital Escrow Wallet",
              color = Color.White,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
            Text(
              text = if (isAr) "مدى • Apple Pay • تسوية آمنة" else "Mada • Apple Pay • Secure Settlement",
              color = Color.White.copy(alpha = 0.72f),
              style = MaterialTheme.typography.labelSmall,
            )
          }
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = Color.White.copy(alpha = 0.14f),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Shield,
              contentDescription = null,
              tint = ext.warningAmber,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = if (isAr) "ضمان محمي" else "ESCROW",
              color = Color.White,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = strings.walletBalanceLabel,
          color = Color.White.copy(alpha = 0.78f),
          style = MaterialTheme.typography.labelMedium,
        )
        Text(
          text = "${availableSar.toInt()} ${strings.currencySar}",
          color = Color.White,
          style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        VaultSubMetric(
          label = if (isAr) "محجوز بالضمان" else "In Escrow",
          value = "${escrowHeldSar.toInt()} ${strings.currencySar}",
          accent = ext.warningAmber,
          modifier = Modifier.weight(1f),
        )
        VaultSubMetric(
          label = if (isAr) "مُسوّى للمزودين" else "Released",
          value = "${totalReleasedSar.toInt()} ${strings.currencySar}",
          accent = ext.successGreen,
          modifier = Modifier.weight(1f),
        )
        VaultSubMetric(
          label = if (isAr) "مسترد" else "Refunded",
          value = "${totalRefundedSar.toInt()} ${strings.currencySar}",
          accent = Color.White,
          modifier = Modifier.weight(1f),
        )
      }

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.1f),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(15.dp),
          )
          Text(
            text = if (isAr) {
              "تُحفظ مدفوعاتك بأمان داخل حساب الضمان ولا تُصرف لمزود الخدمة إلا بعد تأكيدك لإتمام العمل."
            } else {
              "Payments remain safely locked in escrow and release to the provider only after you confirm completion."
            },
            color = Color.White.copy(alpha = 0.9f),
            style = MaterialTheme.typography.labelSmall,
          )
        }
      }
    }
  }
}

@Composable
private fun VaultSubMetric(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = Color.White.copy(alpha = 0.1f),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = label,
        color = Color.White.copy(alpha = 0.72f),
        style = MaterialTheme.typography.labelSmall,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = value,
        color = accent,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun PaymentGatewayBadgeRow(
  selectedMethod: String,
  onSelectMethod: (String) -> Unit,
  lang: AppLang,
  includeExtendedMethods: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val ext = LocalMostajelColors.current
  val isAr = lang == AppLang.AR
  val primary = listOf(
    PaymentGatewayMethod.MADA,
    PaymentGatewayMethod.APPLE_PAY,
  )
  val methods = if (includeExtendedMethods) {
    primary + listOf(PaymentGatewayMethod.CARD, PaymentGatewayMethod.WALLET, PaymentGatewayMethod.CASH)
  } else {
    primary
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    methods.forEach { method ->
      val isSelected = selectedMethod.equals(method.code, ignoreCase = true)
      val badgeColor = when (method) {
        PaymentGatewayMethod.MADA -> ext.successGreen
        PaymentGatewayMethod.APPLE_PAY -> ext.brandNavy
        PaymentGatewayMethod.CARD -> ext.skyBlue
        PaymentGatewayMethod.WALLET -> ext.actionOrange
        PaymentGatewayMethod.CASH -> ext.mutedText
      }
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) badgeColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
          width = if (isSelected) 2.dp else 1.dp,
          color = if (isSelected) badgeColor else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(16.dp))
          .clickable { onSelectMethod(method.code) }
          .testTag("gateway_chip_${method.code.lowercase()}"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier = Modifier
              .size(28.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(badgeColor),
            contentAlignment = Alignment.Center,
          ) {
            SoftShadowIcon(
              imageVector = when (method) {
                PaymentGatewayMethod.APPLE_PAY -> Icons.Filled.PhoneIphone
                PaymentGatewayMethod.WALLET -> Icons.Filled.AccountBalanceWallet
                else -> Icons.Filled.CreditCard
              },
              contentDescription = method.labelEn,
              tint = Color.White,
              size = 16.dp,
              shadowColor = Color.Black.copy(alpha = 0.30f),
            )
          }
          Column {
            Text(
              text = if (isAr) method.labelAr else method.labelEn,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = if (isSelected) badgeColor else MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = when (method) {
                PaymentGatewayMethod.MADA -> if (isAr) "شبكة المدفوعات السعودية" else "Saudi Debit Network"
                PaymentGatewayMethod.APPLE_PAY -> if (isAr) "iOS / Web Pay مشفّر" else "Tokenized Web / iOS"
                PaymentGatewayMethod.CARD -> "Visa / Mastercard"
                PaymentGatewayMethod.WALLET -> if (isAr) "رصيد الضمان الفوري" else "Instant SAR Vault"
                PaymentGatewayMethod.CASH -> if (isAr) "عند الاستلام" else "On Completion"
              },
              style = MaterialTheme.typography.labelSmall,
              color = ext.mutedText,
            )
          }
        }
      }
    }
  }
}

@Composable
fun EscrowProtectionBanner(
  paymentMethod: String,
  lang: AppLang,
  modifier: Modifier = Modifier,
) {
  val ext = LocalMostajelColors.current
  val isAr = lang == AppLang.AR
  val isCash = paymentMethod.equals("CASH", ignoreCase = true)
  val isApplePay = paymentMethod.equals("APPLE_PAY", ignoreCase = true)
  val liveReady = SaudiPaymentGatewayConfig.isLiveGatewayConfigured()

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("escrow_protection_banner"),
    shape = RoundedCornerShape(16.dp),
    color = if (isCash) ext.warningAmberSoft else ext.successGreenSoft,
    border = BorderStroke(
      1.dp,
      (if (isCash) ext.warningAmber else ext.successGreen).copy(alpha = 0.35f),
    ),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(
        imageVector = if (isCash) Icons.Filled.Security else Icons.Filled.VerifiedUser,
        contentDescription = null,
        tint = if (isCash) ext.warningAmber else ext.successGreen,
        modifier = Modifier.size(20.dp),
      )
      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = if (isCash) {
            if (isAr) "الدفع النقدي لا يشمل حماية الضمان" else "Cash payments bypass Escrow protection"
          } else {
            if (isAr) "محمي بحساب الضمان الرقمي (Mosta'jel Escrow)" else "Protected by Mosta'jel Escrow Vault"
          },
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          color = if (isCash) ext.warningAmber else ext.successGreen,
        )
        Text(
          text = when {
            isCash -> if (isAr) "يُنصح بالدفع عبر مدى أو المحفظة لحجز المبلغ حتى اكتمال العمل." else "Choose Mada, Apple Pay, or Wallet to lock funds until completion."
            isApplePay -> if (isAr) "على أندرويد تُجهَّز جلسة Apple Pay Web/iOS عبر التاجر (${SaudiPaymentGatewayConfig.applePayMerchantId()}). يُنصح بمدى للإتمام المباشر." else "On Android, Apple Pay prepares a tokenized Web/iOS session (${SaudiPaymentGatewayConfig.applePayMerchantId()}). Use Mada for native instant checkout."
            else -> if (isAr) "يُحجز المبلغ فوراً في الضمان ولا يُحوّل للمزود إلا بعد موافقتك." else "Funds are held securely and released only when you confirm service completion."
          },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (!liveReady && !isCash) {
          Text(
            text = if (isAr) "وضع المحفظة المحلية التجريبية (أضف مفاتيح البوابة في Secrets للربط الحي)" else "Sandbox gateway mode (configure live gateway keys in Secrets for production charges)",
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText,
          )
        }
      }
    }
  }
}

@Composable
fun EscrowHoldCard(
  hold: EscrowHoldUi,
  lang: AppLang,
  onRelease: (String) -> Unit,
  onRefund: (String) -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val isAr = lang == AppLang.AR
  var pendingAction by remember { mutableStateOf<String?>(null) }

  val statusColor = when (hold.status) {
    EscrowStatus.HELD -> ext.warningAmber
    EscrowStatus.RELEASED -> ext.successGreen
    EscrowStatus.REFUNDED -> ext.skyBlue
    EscrowStatus.DISPUTED -> MaterialTheme.colorScheme.error
  }

  MostajelCard(modifier = Modifier.testTag("escrow_hold_card_${hold.orderCode}")) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "${if (isAr) hold.serviceNameAr else hold.serviceNameEn} • #${hold.orderCode}",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          )
          Text(
            text = "${hold.providerName} • ${hold.paymentMethod}",
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText,
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = statusColor.copy(alpha = 0.14f),
        ) {
          Text(
            text = if (isAr) hold.status.labelAr else hold.status.labelEn,
            color = statusColor,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(
            text = if (isAr) "إجمالي الضمان" else "Escrow Total",
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText,
          )
          Text(
            text = "${hold.amountSar.toInt()} ${strings.currencySar}",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = ext.brandNavy,
          )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = if (isAr) "عمولة المنصة" else "Platform Fee",
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText,
          )
          Text(
            text = "${hold.platformFeeSar.toInt()} ${strings.currencySar}",
            style = MaterialTheme.typography.labelLarge,
          )
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = if (isAr) "صافي المزود" else "Provider Net",
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText,
          )
          Text(
            text = "${hold.providerNetSar.toInt()} ${strings.currencySar}",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = ext.successGreen,
          )
        }
      }

      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
          text = "Ref: ${hold.gatewayRef}",
          style = MaterialTheme.typography.labelSmall,
          color = ext.mutedText,
        )
      }

      if (hold.status == EscrowStatus.HELD) {
        HorizontalDivider()
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = { pendingAction = "RELEASE" },
            colors = ButtonDefaults.buttonColors(containerColor = ext.successGreen),
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 48.dp)
              .testTag("btn_release_escrow_${hold.orderCode}"),
          ) {
            SoftShadowIcon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = null,
              tint = Color.White,
              size = 16.dp,
              shadowColor = Color.Black.copy(alpha = 0.32f),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = if (isAr) "إفراج للمزود" else "Release Funds",
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          OutlinedButton(
            onClick = { pendingAction = "REFUND" },
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 48.dp)
              .testTag("btn_refund_escrow_${hold.orderCode}"),
          ) {
            SoftShadowIcon(
              imageVector = Icons.Filled.Refresh,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              size = 16.dp,
              shadowColor = Color.Black.copy(alpha = 0.16f),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = if (isAr) "استرداد" else "Refund",
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }

  pendingAction?.let { action ->
    val isRelease = action == "RELEASE"
    AlertDialog(
      onDismissRequest = { pendingAction = null },
      title = {
        Text(
          text = if (isRelease) {
            if (isAr) "تأكيد الإفراج عن الضمان المالي؟" else "Release escrow to provider?"
          } else {
            if (isAr) "استرداد مبلغ الضمان للمحفظة؟" else "Refund escrow to wallet?"
          },
        )
      },
      text = {
        Text(
          text = if (isRelease) {
            if (isAr) {
              "سيتم تحويل ${hold.providerNetSar.toInt()} ر.س صافي إلى ${hold.providerName} (بعد عمولة ${hold.platformFeeSar.toInt()} ر.س). هذا الإجراء نهائي."
            } else {
              "This permanently settles ${hold.providerNetSar.toInt()} SAR net to ${hold.providerName} (${hold.platformFeeSar.toInt()} SAR platform fee)."
            }
          } else {
            if (isAr) {
              "سيتم إلغاء الحجز وإعادة ${hold.amountSar.toInt()} ر.س فوراً إلى رصيد محفظتك المتاح."
            } else {
              "This cancels the hold and returns ${hold.amountSar.toInt()} SAR to your available wallet balance."
            }
          },
        )
      },
      confirmButton = {
        Button(
          onClick = {
            if (isRelease) onRelease(hold.orderCode) else onRefund(hold.orderCode)
            pendingAction = null
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isRelease) ext.successGreen else ext.skyBlue,
          ),
        ) {
          Text(if (isAr) "تأكيد" else "Confirm")
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingAction = null }) {
          Text(if (isAr) "إلغاء" else "Cancel")
        }
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PaymentGatewayTopUpSheet(
  lang: AppLang,
  initialMethodCode: String,
  isBusy: Boolean,
  onAuthorize: (amountSar: Double, method: PaymentGatewayMethod, maskedInstrument: String, networkLabel: String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val ext = LocalMostajelColors.current
  val isAr = lang == AppLang.AR
  var selectedMethod by remember {
    mutableStateOf(
      PaymentGatewayMethod.fromCode(initialMethodCode).let {
        if (it == PaymentGatewayMethod.APPLE_PAY) it else PaymentGatewayMethod.MADA
      },
    )
  }
  var selectedAmount by remember { mutableStateOf(100) }
  var holderName by remember { mutableStateOf("KHALED ALOTAIBI") }
  var cardNumber by remember { mutableStateOf("") }
  var expiry by remember { mutableStateOf("") }
  var cvv by remember { mutableStateOf("") }
  var validationError by remember { mutableStateOf<String?>(null) }

  val isMadaDetected = remember(cardNumber) {
    PaymentGatewayValidator.isMadaCardNumber(cardNumber)
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp)
        .testTag("wallet_gateway_sheet"),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = if (isAr) "شحن محفظة الضمان بالريال السعودي" else "Top Up SAR Escrow Wallet",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
        )
        Text(
          text = if (isAr) {
            "بوابة مشفرة • لا يتم تخزين رقم البطاقة الكامل أو رمز CVV"
          } else {
            "Tokenized gateway • Full card number & CVV are never stored"
          },
          style = MaterialTheme.typography.bodySmall,
          color = ext.mutedText,
        )
      }

      PaymentGatewayBadgeRow(
        selectedMethod = selectedMethod.code,
        onSelectMethod = {
          selectedMethod = PaymentGatewayMethod.fromCode(it)
          validationError = null
        },
        lang = lang,
      )

      Text(
        text = if (isAr) "اختر مبلغ الشحن (ر.س)" else "Select Top-Up Amount (SAR)",
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
      )
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(50, 100, 250, 500, 1000).forEach { amt ->
          FilterChip(
            selected = selectedAmount == amt,
            onClick = { selectedAmount = amt },
            label = { Text("$amt ${if (isAr) "ر.س" else "SAR"}") },
            modifier = Modifier.minimumInteractiveComponentSize(),
          )
        }
      }

      if (selectedMethod == PaymentGatewayMethod.MADA) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = ext.brandNavy,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = if (isMadaDetected) "mada • مدى" else "CARD TOKEN",
                color = if (isMadaDetected) ext.successGreen else ext.warningAmber,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
              )
              Icon(Icons.Filled.Lock, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              val digits = cardNumber.filter { it.isDigit() }.take(16)
              val preview = if (digits.isEmpty()) "•••• •••• •••• ••••"
              else digits.chunked(4).joinToString(" ")
              Text(
                text = preview,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.5.sp),
              )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(holderName.ifBlank { "CARD HOLDER" }.uppercase(), color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
              Text(expiry.ifBlank { "MM/YY" }, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
            }
          }
        }

        OutlinedTextField(
          value = holderName,
          onValueChange = { holderName = it.take(40) },
          label = { Text(if (isAr) "اسم حامل البطاقة" else "Cardholder Name") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("input_mada_holder"),
        )

        OutlinedTextField(
          value = cardNumber,
          onValueChange = { raw ->
            cardNumber = raw.filter { it.isDigit() }.take(16)
            validationError = null
          },
          label = {
            Text(
              if (isAr) {
                if (isMadaDetected) "رقم البطاقة (تم التعرف على مدى ✓)" else "رقم بطاقة مدى (16 رقماً)"
              } else {
                if (isMadaDetected) "Card Number (Mada BIN detected ✓)" else "Mada Card Number (16 digits)"
              },
            )
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("input_mada_card_number"),
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = expiry,
            onValueChange = { raw ->
              val digits = raw.filter { it.isDigit() }.take(4)
              expiry = if (digits.length > 2) "${digits.take(2)}/${digits.drop(2)}" else digits
              validationError = null
            },
            label = { Text("MM/YY") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
              .weight(1f)
              .testTag("input_mada_expiry"),
          )
          OutlinedTextField(
            value = cvv,
            onValueChange = { raw ->
              cvv = raw.filter { it.isDigit() }.take(4)
              validationError = null
            },
            label = { Text("CVV") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            modifier = Modifier
              .weight(1f)
              .testTag("input_mada_cvv"),
          )
        }
      } else {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = ext.brandNavy.copy(alpha = 0.08f),
          border = BorderStroke(1.dp, ext.brandNavy.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.PhoneIphone, contentDescription = null, tint = ext.brandNavy)
              Text(
                text = if (isAr) "جلسة Apple Pay Web / iOS" else "Apple Pay Web / iOS Session",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              )
            }
            Text(
              text = if (isAr) {
                "معرف التاجر: ${SaudiPaymentGatewayConfig.applePayMerchantId()}. على أجهزة أندرويد يُنشأ تفويض بوابة عبر المتصفح/الخادم الآمن دون حفظ أي بيانات حساسة."
              } else {
                "Merchant ID: ${SaudiPaymentGatewayConfig.applePayMerchantId()}. Native Apple Pay sheets run on iOS/Safari; Android initializes a tokenized gateway session via backend."
              },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      validationError?.let { err ->
        Text(
          text = err,
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.error,
        )
      }

      Button(
        enabled = !isBusy,
        onClick = {
          if (selectedMethod == PaymentGatewayMethod.MADA) {
            val validation = PaymentGatewayValidator.validateCardInput(
              cardNumber = cardNumber,
              expiryMmYy = expiry,
              cvv = cvv,
              holderName = holderName,
            )
            if (!validation.isValid) {
              validationError = if (isAr) validation.errorAr else validation.errorEn
              return@Button
            }
            onAuthorize(
              selectedAmount.toDouble(),
              PaymentGatewayMethod.MADA,
              validation.maskedPan,
              validation.networkLabel,
            )
          } else {
            onAuthorize(
              selectedAmount.toDouble(),
              PaymentGatewayMethod.APPLE_PAY,
              "Apple Pay ••••",
              "APPLE_PAY",
            )
          }
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(
          containerColor = if (selectedMethod == PaymentGatewayMethod.APPLE_PAY) ext.brandNavy else ext.successGreen,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 52.dp)
          .testTag("btn_authorize_gateway_topup"),
      ) {
        if (isBusy) {
          CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
        } else {
          SoftShadowIcon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = Color.White,
            size = 18.dp,
            shadowColor = Color.Black.copy(alpha = 0.32f),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = if (isAr) {
              "تفويض وشحن $selectedAmount ر.س عبر ${selectedMethod.labelAr}"
            } else {
              "Authorize & Top Up $selectedAmount SAR via ${selectedMethod.labelEn}"
            },
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          )
        }
      }
    }
  }
}

@Composable
fun WalletTransactionRow(
  tx: WalletTxUi,
  lang: AppLang,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val isAr = lang == AppLang.AR

  val gatewayColor = when (tx.gateway.uppercase()) {
    "MADA" -> ext.successGreen
    "APPLE_PAY" -> ext.brandNavy
    "CARD" -> ext.skyBlue
    else -> ext.warningAmber
  }

  MostajelCard {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(if (tx.isCredit) ext.successGreenSoft else gatewayColor.copy(alpha = 0.12f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = when (tx.txCategory) {
              "ESCROW_HOLD", "ESCROW_RELEASE" -> Icons.Filled.Lock
              "TOPUP" -> Icons.Filled.CreditCard
              else -> Icons.Filled.AccountBalanceWallet
            },
            contentDescription = null,
            tint = if (tx.isCredit) ext.successGreen else gatewayColor,
            modifier = Modifier.size(18.dp),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = if (isAr) tx.titleAr else tx.titleEn,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = gatewayColor.copy(alpha = 0.12f),
            ) {
              Text(
                text = tx.gateway,
                color = gatewayColor,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
            Text(tx.dateLabel, style = MaterialTheme.typography.labelSmall, color = ext.mutedText)
          }
          if (tx.gatewayRef.isNotBlank()) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Text(
                text = tx.gatewayRef,
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText,
              )
            }
          }
        }
      }
      Spacer(Modifier.width(8.dp))
      Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "${tx.amountSar} ${strings.currencySar}",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
          color = if (tx.isCredit) ext.successGreen else MaterialTheme.colorScheme.error,
        )
        tx.escrowStatus?.let { st ->
          Text(
            text = if (isAr) st.labelAr else st.labelEn,
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText,
          )
        }
      }
    }
  }
}

@Composable
fun ProviderEscrowSettlementCard(
  pendingEscrowSar: Double,
  availablePayoutSar: Double,
  commissionPct: Int,
  escrowHolds: List<EscrowHoldUi>,
  lang: AppLang,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val isAr = lang == AppLang.AR
  val heldCount = escrowHolds.count { it.status == EscrowStatus.HELD }
  val releasedCount = escrowHolds.count { it.status == EscrowStatus.RELEASED }

  MostajelCard(modifier = Modifier.testTag("provider_escrow_settlement_card")) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Filled.Shield, contentDescription = null, tint = ext.successGreen)
          Text(
            text = if (isAr) "تسويات الضمان المالي (SAR)" else "Escrow Settlements (SAR)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          )
        }
        Surface(shape = RoundedCornerShape(50), color = ext.successGreenSoft) {
          Text(
            text = if (isAr) "عمولة $commissionPct٪" else "$commissionPct% Fee",
            color = ext.successGreen,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(16.dp),
          color = ext.warningAmberSoft,
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = if (isAr) "معلّق بالضمان ($heldCount)" else "Pending Escrow ($heldCount)",
              style = MaterialTheme.typography.labelSmall,
              color = ext.warningAmber,
            )
            Text(
              text = "${pendingEscrowSar.toInt()} ${strings.currencySar}",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
              color = ext.warningAmber,
            )
          }
        }
        Surface(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(16.dp),
          color = ext.successGreenSoft,
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = if (isAr) "جاهز للتحويل ($releasedCount)" else "Ready for Payout ($releasedCount)",
              style = MaterialTheme.typography.labelSmall,
              color = ext.successGreen,
            )
            Text(
              text = "${availablePayoutSar.toInt()} ${strings.currencySar}",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
              color = ext.successGreen,
            )
          }
        }
      }

      Text(
        text = if (isAr) {
          "تُحوَّل المستحقات المفرج عنها تلقائياً لحسابك البنكي السعودي (IBAN / مدى) خلال ٢٤ ساعة عمل."
        } else {
          "Released net payouts settle automatically to your Saudi IBAN / Mada account within 24 business hours."
        },
        style = MaterialTheme.typography.bodySmall,
        color = ext.mutedText,
      )
    }
  }
}
