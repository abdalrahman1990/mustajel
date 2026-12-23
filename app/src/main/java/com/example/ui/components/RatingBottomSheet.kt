package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AppLang
import com.example.ui.model.OrderRatingUi
import com.example.ui.model.OrderSummaryUi
import com.example.ui.theme.LocalMostajelColors

data class RatingQuickTag(
  val key: String,
  val labelAr: String,
  val labelEn: String,
)

object RatingQuickTags {
  val defaults = listOf(
    RatingQuickTag("punctual", "وصول في الموعد", "On-Time Arrival"),
    RatingQuickTag("clean_work", "عمل نظيف ومتقن", "Clean & Neat Work"),
    RatingQuickTag("fair_price", "سعر واضح وعادل", "Transparent Pricing"),
    RatingQuickTag("polite_pro", "تعامل راقٍ ومحترف", "Polite & Professional"),
    RatingQuickTag("fast_fix", "إنجاز سريع", "Fast Resolution"),
  )

  fun localizeTag(keyOrLabel: String, lang: AppLang): String {
    val found = defaults.firstOrNull { it.key == keyOrLabel || it.labelAr == keyOrLabel || it.labelEn == keyOrLabel }
    return if (found != null) {
      if (lang == AppLang.AR) found.labelAr else found.labelEn
    } else {
      keyOrLabel
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProviderRatingBottomSheet(
  order: OrderSummaryUi,
  lang: AppLang,
  existingRating: OrderRatingUi? = null,
  initialStars: Int = 5,
  onSubmit: (stars: Int, tags: List<String>, comment: String) -> Unit,
  onDismiss: () -> Unit,
) {
  val isAr = lang == AppLang.AR
  val ext = LocalMostajelColors.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var selectedStars by remember(order.code, existingRating?.stars) {
    mutableIntStateOf((existingRating?.stars ?: initialStars).coerceIn(1, 5))
  }
  val selectedTags = remember(order.code, existingRating?.tags) {
    mutableStateListOf<String>().apply {
      existingRating?.tags?.let { addAll(it) }
    }
  }
  var comment by remember(order.code, existingRating?.comment) {
    mutableStateOf(existingRating?.comment.orEmpty())
  }

  val isEditing = existingRating != null

  val (sentimentAr, sentimentEn) = when (selectedStars) {
    5 -> "ممتاز جداً! خدمة استثنائية" to "Outstanding! Exceptional service"
    4 -> "جيد جداً! تجربة موفقة" to "Very Good! Great experience"
    3 -> "جيد، مرضي بشكل عام" to "Good, overall satisfactory"
    2 -> "دون المتوقع، يحتاج تحسين" to "Below expectations, needs improvement"
    else -> "تجربة غير مرضية" to "Unsatisfactory experience"
  }
  val sentimentColor = when {
    selectedStars >= 4 -> ext.successGreen
    selectedStars == 3 -> ext.warningAmber
    else -> MaterialTheme.colorScheme.error
  }
  val sentimentSoftBg = when {
    selectedStars >= 4 -> ext.successGreenSoft
    selectedStars == 3 -> ext.warningAmberSoft
    else -> ext.errorSoft
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = ext.cardSurface,
    contentColor = MaterialTheme.colorScheme.onSurface,
    dragHandle = { BottomSheetDefaults.DragHandle(color = ext.cardBorder) },
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 600.dp)
        .align(Alignment.CenterHorizontally)
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .imePadding()
        .padding(horizontal = 20.dp)
        .padding(bottom = 20.dp)
        .testTag("rating_bottom_sheet"),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header: Provider identity + Order context + Accessible Close Button
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(listOf(ext.brandNavy, ext.brandGradientEnd))
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.VerifiedUser,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(26.dp),
          )
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = if (isEditing) {
              if (isAr) "تعديل تقييم الخدمة" else "Update Your Review"
            } else {
              if (isAr) "قيّم مقدم الخدمة" else "Rate & Review Provider"
            },
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = order.providerName,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = ext.brandNavy,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Surface(
            shape = RoundedCornerShape(50),
            color = ext.actionOrangeSoft,
          ) {
            Text(
              text = "#${order.code} • ${if (isAr) order.serviceNameAr else order.serviceNameEn}",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = ext.actionOrange,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("rating_dismiss_button"),
        ) {
          SoftShadowIcon(
            imageVector = Icons.Filled.Close,
            contentDescription = if (isAr) "إغلاق نافذة التقييم" else "Close review dialog",
            tint = ext.mutedText,
            size = 24.dp,
            shadowColor = Color.Black.copy(alpha = 0.16f),
          )
        }
      }

      HorizontalDivider(color = ext.cardBorder)

      // Star Selector Card
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = ext.cardSurfaceBottom,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = if (isAr) "كيف كانت جودة الخدمة وسرعة الوصول؟" else "How was the service quality and arrival?",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            (1..5).forEach { star ->
              val isSelected = star <= selectedStars
              val starScale by animateFloatAsState(
                targetValue = if (star == selectedStars) 1.18f else if (isSelected) 1.06f else 0.94f,
                animationSpec = spring(
                  dampingRatio = Spring.DampingRatioMediumBouncy,
                  stiffness = Spring.StiffnessMediumLow,
                ),
                label = "rating_star_scale_$star",
              )
              val starTint by animateColorAsState(
                targetValue = if (isSelected) ext.warningAmber else MaterialTheme.colorScheme.outlineVariant,
                label = "rating_star_tint_$star",
              )
              val starLabel = if (isAr) "تقييم $star من 5" else "Rate $star out of 5 stars"

              IconButton(
                onClick = { selectedStars = star },
                modifier = Modifier
                  .size(52.dp)
                  .semantics { contentDescription = starLabel }
                  .testTag("rating_star_$star"),
              ) {
                SoftShadowIcon(
                  imageVector = if (isSelected) Icons.Filled.Star else Icons.Outlined.StarBorder,
                  contentDescription = null,
                  tint = starTint,
                  size = 36.dp,
                  shadowColor = if (isSelected) ext.warningAmber.copy(alpha = 0.34f) else Color.Black.copy(alpha = 0.10f),
                  modifier = Modifier.graphicsLayer {
                    scaleX = starScale
                    scaleY = starScale
                  },
                )
              }
            }
          }

          Surface(
            shape = RoundedCornerShape(50),
            color = sentimentSoftBg,
            border = BorderStroke(1.dp, sentimentColor.copy(alpha = 0.25f)),
          ) {
            Text(
              text = "${selectedStars}/5 • ${if (isAr) sentimentAr else sentimentEn}",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = sentimentColor,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
          }
        }
      }

      // Quick Feedback Highlights
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = if (isAr) "أبرز نقاط التجربة (اختياري)" else "Quick Highlights (Optional)",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          RatingQuickTags.defaults.forEach { tag ->
            val isTagSelected = selectedTags.contains(tag.key)
            FilterChip(
              selected = isTagSelected,
              onClick = {
                if (isTagSelected) {
                  selectedTags.remove(tag.key)
                } else {
                  selectedTags.add(tag.key)
                }
              },
              leadingIcon = if (isTagSelected) {
                {
                  SoftShadowIcon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = ext.actionOrange,
                    size = 16.dp,
                    shadowColor = ext.actionOrange.copy(alpha = 0.25f),
                  )
                }
              } else {
                null
              },
              label = {
                Text(
                  text = if (isAr) tag.labelAr else tag.labelEn,
                  style = MaterialTheme.typography.labelMedium,
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = ext.actionOrangeSoft,
                selectedLabelColor = ext.actionOrange,
                selectedLeadingIconColor = ext.actionOrange,
              ),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("rating_tag_${tag.key}"),
            )
          }
        }
      }

      // Detailed Review Comment Input
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
          value = comment,
          onValueChange = { if (it.length <= 300) comment = it },
          label = {
            Text(if (isAr) "ملاحظاتك وتفاصيل الخدمة (اختياري)" else "Review & Feedback (Optional)")
          },
          placeholder = {
            Text(
              if (isAr) {
                "اكتب رأيك حول دقة الموعد، جودة الإصلاح، والتعامل..."
              } else {
                "Tell us about arrival speed, work quality, and professionalism..."
              },
            )
          },
          minLines = 3,
          maxLines = 5,
          shape = RoundedCornerShape(18.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ext.actionOrange,
            focusedLabelColor = ext.actionOrange,
            unfocusedBorderColor = ext.cardBorder,
          ),
          supportingText = {
            Text(
              text = "${comment.length}/300",
              style = MaterialTheme.typography.labelSmall,
              color = ext.mutedText,
              modifier = Modifier.fillMaxWidth(),
              textAlign = TextAlign.End,
            )
          },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("rating_feedback_input"),
        )
      }

      Spacer(modifier = Modifier.height(2.dp))

      // Primary Submit & Secondary Dismiss Actions (48.dp+ touch targets)
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        PrimaryActionButton(
          text = if (isEditing) {
            if (isAr) "تحديث التقييم والملاحظات" else "Update Rating & Review"
          } else {
            if (isAr) "إرسال التقييم" else "Submit Rating & Review"
          },
          onClick = {
            onSubmit(selectedStars, selectedTags.toList(), comment.trim())
          },
          containerColor = ext.actionOrange,
          modifier = Modifier.testTag("rating_submit_button"),
        )
        TextButton(
          onClick = onDismiss,
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .testTag("rating_later_button"),
        ) {
          Text(
            text = if (isAr) "ربما لاحقاً" else "Maybe Later",
            style = MaterialTheme.typography.labelLarge,
            color = ext.mutedText,
          )
        }
      }
    }
  }
}
