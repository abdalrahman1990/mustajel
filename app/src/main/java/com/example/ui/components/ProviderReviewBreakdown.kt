package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.i18n.AppLang
import com.example.ui.model.OrderRatingUi
import com.example.ui.theme.LocalMostajelColors
import java.util.Locale

data class VerifiedCustomerReviewUi(
  val id: String,
  val orderCode: String,
  val providerId: String,
  val customerName: String,
  val serviceNameAr: String,
  val serviceNameEn: String,
  val stars: Int,
  val tags: List<String> = emptyList(),
  val comment: String = "",
  val dateLabelAr: String,
  val dateLabelEn: String,
  val isVerifiedBooking: Boolean = true,
)

data class ProviderRatingBreakdown(
  val average: Double,
  val totalCount: Int,
  val distribution: Map<Int, Int>,
  val verifiedCount: Int,
  val topTags: List<Pair<String, Int>>,
  val reviews: List<VerifiedCustomerReviewUi>,
)

object ProviderReviewDirectory {
  private val verifiedSeedReviews = listOf(
    VerifiedCustomerReviewUi(
      id = "rev_p1_1",
      orderCode = "MSJ-9410",
      providerId = "p1",
      customerName = "خالد العتيبي",
      serviceNameAr = "السباكة",
      serviceNameEn = "Plumbing",
      stars = 5,
      tags = listOf("punctual", "clean_work", "fair_price"),
      comment = "وصل خلال ١٢ دقيقة وأصلح تسريب المطبخ باحترافية عالية ونظافة تامة.",
      dateLabelAr = "منذ يومين",
      dateLabelEn = "2 days ago",
    ),
    VerifiedCustomerReviewUi(
      id = "rev_p1_2",
      orderCode = "MSJ-9384",
      providerId = "p1",
      customerName = "Noura Al-Qahtani",
      serviceNameAr = "الكهرباء",
      serviceNameEn = "Electricity",
      stars = 5,
      tags = listOf("fast_fix", "polite_pro"),
      comment = "Quick breaker replacement and clear pricing before starting work. Highly recommended.",
      dateLabelAr = "منذ ٥ أيام",
      dateLabelEn = "5 days ago",
    ),
    VerifiedCustomerReviewUi(
      id = "rev_p1_3",
      orderCode = "MSJ-9312",
      providerId = "p1",
      customerName = "فهد السبيعي",
      serviceNameAr = "تكييف وتبريد",
      serviceNameEn = "AC & Cooling",
      stars = 4,
      tags = listOf("polite_pro", "fair_price"),
      comment = "تنظيف وشحن فريون ممتاز، تأخر ٥ دقائق عن الوقت المقدر بسبب الزحام.",
      dateLabelAr = "منذ أسبوع",
      dateLabelEn = "1 week ago",
    ),
    VerifiedCustomerReviewUi(
      id = "rev_p2_1",
      orderCode = "MSJ-9481",
      providerId = "p2",
      customerName = "سارة القحطاني",
      serviceNameAr = "سطحة سيارات",
      serviceNameEn = "Car Towing",
      stars = 5,
      tags = listOf("punctual", "polite_pro"),
      comment = "سطحة هيدروليك حديثة وتعامل راقٍ جداً، تم نقل السيارة بأمان مع صور قبل وبعد.",
      dateLabelAr = "أمس",
      dateLabelEn = "Yesterday",
    ),
    VerifiedCustomerReviewUi(
      id = "rev_p2_2",
      orderCode = "MSJ-9299",
      providerId = "p2",
      customerName = "Omar Al-Harbi",
      serviceNameAr = "سطحة سيارات",
      serviceNameEn = "Car Towing",
      stars = 4,
      tags = listOf("fair_price", "fast_fix"),
      comment = "Smooth flatbed loading and transparent per-km rate in the app.",
      dateLabelAr = "منذ ٦ أيام",
      dateLabelEn = "6 days ago",
    ),
    VerifiedCustomerReviewUi(
      id = "rev_p3_1",
      orderCode = "MSJ-9264",
      providerId = "p3",
      customerName = "محمد الشمري",
      serviceNameAr = "تكييف وتبريد",
      serviceNameEn = "AC & Cooling",
      stars = 5,
      tags = listOf("clean_work", "fast_fix"),
      comment = "تشخيص دقيق لمشكلة الكمبروسر وأداء التبريد عاد ممتازاً.",
      dateLabelAr = "منذ ٤ أيام",
      dateLabelEn = "4 days ago",
    ),
    VerifiedCustomerReviewUi(
      id = "rev_p3_2",
      orderCode = "MSJ-9201",
      providerId = "p3",
      customerName = "Reem Al-Mutairi",
      serviceNameAr = "السباكة",
      serviceNameEn = "Plumbing",
      stars = 4,
      tags = listOf("polite_pro"),
      comment = "Very neat work and checked all joints for leaks before leaving.",
      dateLabelAr = "منذ أسبوعين",
      dateLabelEn = "2 weeks ago",
    ),
    VerifiedCustomerReviewUi(
      id = "rev_p4_1",
      orderCode = "MSJ-9188",
      providerId = "p4",
      customerName = "عبدالله الدوسري",
      serviceNameAr = "الكهرباء",
      serviceNameEn = "Electricity",
      stars = 4,
      tags = listOf("fast_fix"),
      comment = "أنجز إصلاح الإضاءة بشكل جيد.",
      dateLabelAr = "منذ ٣ أيام",
      dateLabelEn = "3 days ago",
    ),
    VerifiedCustomerReviewUi(
      id = "rev_p4_2",
      orderCode = "MSJ-9104",
      providerId = "p4",
      customerName = "Yasser Al-Zahrani",
      serviceNameAr = "الكهرباء",
      serviceNameEn = "Electricity",
      stars = 3,
      tags = listOf("fair_price"),
      comment = "Issue resolved, though arrival took slightly longer than estimated.",
      dateLabelAr = "منذ أسبوعين",
      dateLabelEn = "2 weeks ago",
    ),
  )

  fun buildBreakdown(
    providerId: String,
    providerNameAr: String,
    providerNameEn: String,
    liveRatings: Map<String, OrderRatingUi>,
  ): ProviderRatingBreakdown {
    val matchingLive = liveRatings.values
      .filter { r ->
        r.providerId == providerId ||
          r.providerName.equals(providerNameAr, ignoreCase = true) ||
          r.providerName.equals(providerNameEn, ignoreCase = true)
      }
      .map { r ->
        VerifiedCustomerReviewUi(
          id = "live_${r.orderCode}",
          orderCode = r.orderCode,
          providerId = providerId,
          customerName = "عميل موثق",
          serviceNameAr = localizeServiceAr(r.serviceSlug),
          serviceNameEn = localizeServiceEn(r.serviceSlug),
          stars = r.stars.coerceIn(1, 5),
          tags = r.tags,
          comment = r.comment,
          dateLabelAr = "الآن",
          dateLabelEn = "Just now",
          isVerifiedBooking = true,
        )
      }

    val seenCodes = matchingLive.map { it.orderCode }.toSet()
    val seedForProvider = verifiedSeedReviews.filter {
      it.providerId == providerId && it.orderCode !in seenCodes
    }

    val allReviews = matchingLive + seedForProvider
    val dist = (5 downTo 1).associateWith { star ->
      allReviews.count { it.stars == star }
    }
    val total = allReviews.size
    val avg = if (total > 0) allReviews.sumOf { it.stars }.toDouble() / total else 0.0
    val verifiedCount = allReviews.count { it.isVerifiedBooking }

    val tagCounts = mutableMapOf<String, Int>()
    for (rev in allReviews) {
      for (tag in rev.tags) {
        tagCounts[tag] = (tagCounts[tag] ?: 0) + 1
      }
    }
    val topTags = tagCounts.entries
      .sortedByDescending { it.value }
      .take(4)
      .map { it.key to it.value }

    return ProviderRatingBreakdown(
      average = avg,
      totalCount = total,
      distribution = dist,
      verifiedCount = verifiedCount,
      topTags = topTags,
      reviews = allReviews,
    )
  }

  private fun localizeServiceAr(slug: String): String = when (slug) {
    "plumbing" -> "السباكة"
    "electricity" -> "الكهرباء"
    "towing" -> "سطحة سيارات"
    "ac" -> "تكييف وتبريد"
    "carpentry" -> "النجارة"
    "cleaning" -> "تنظيف سريع"
    "laundry" -> "غسيل وكوي"
    else -> slug
  }

  private fun localizeServiceEn(slug: String): String = when (slug) {
    "plumbing" -> "Plumbing"
    "electricity" -> "Electricity"
    "towing" -> "Car Towing"
    "ac" -> "AC & Cooling"
    "carpentry" -> "Carpentry"
    "cleaning" -> "Express Cleaning"
    "laundry" -> "Laundry"
    else -> slug.replaceFirstChar { it.uppercase() }
  }
}

@Composable
fun StarRatingRow(
  rating: Double,
  starSize: Dp = 16.dp,
  tint: Color = LocalMostajelColors.current.warningAmber,
  emptyTint: Color = MaterialTheme.colorScheme.outlineVariant,
  contentDescription: String? = null,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(2.dp),
    modifier = if (contentDescription != null) {
      Modifier.semantics { this.contentDescription = contentDescription }
    } else {
      Modifier
    },
  ) {
    (1..5).forEach { index ->
      val icon = when {
        rating >= index - 0.25 -> Icons.Filled.Star
        rating >= index - 0.75 -> Icons.AutoMirrored.Filled.StarHalf
        else -> Icons.Outlined.StarBorder
      }
      val iconTint = if (rating >= index - 0.75) tint else emptyTint
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(starSize),
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProviderRatingBreakdownCard(
  breakdown: ProviderRatingBreakdown,
  lang: AppLang,
  modifier: Modifier = Modifier,
  showReviewsList: Boolean = true,
  maxReviewsVisible: Int = 5,
) {
  val isAr = lang == AppLang.AR
  val ext = LocalMostajelColors.current
  var selectedStarFilter by remember(breakdown.totalCount) { mutableStateOf<Int?>(null) }

  val filteredReviews = remember(breakdown.reviews, selectedStarFilter) {
    if (selectedStarFilter == null) breakdown.reviews
    else breakdown.reviews.filter { it.stars == selectedStarFilter }
  }

  val formattedAvg = String.format(Locale.US, "%.1f", breakdown.average)
  val verifiedPct = if (breakdown.totalCount > 0) {
    (breakdown.verifiedCount * 100) / breakdown.totalCount
  } else {
    0
  }

  MostajelCard(modifier = modifier.testTag("provider_review_breakdown_card")) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = if (isAr) "التقييمات والمراجعات الموثقة" else "Ratings & Verified Reviews",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          )
          Text(
            text = if (isAr) {
              "تقييمات حقيقية من حجوزات مكتملة فقط"
            } else {
              "100% tied to completed bookings"
            },
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText,
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = ext.successGreenSoft,
          border = BorderStroke(1.dp, ext.successGreen.copy(alpha = 0.25f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.VerifiedUser,
              contentDescription = null,
              tint = ext.successGreen,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = if (isAr) "$verifiedPct% موثقة" else "$verifiedPct% Verified",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = ext.successGreen,
            )
          }
        }
      }

      // Summary Score Split + 5-to-1 Distribution Bars
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(ext.cardSurfaceBottom)
          .border(1.dp, ext.cardBorder, RoundedCornerShape(20.dp))
          .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Left: Overall Score
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp),
          modifier = Modifier.width(88.dp),
        ) {
          Text(
            text = if (breakdown.totalCount > 0) formattedAvg else "—",
            style = MaterialTheme.typography.displaySmall.copy(
              fontWeight = FontWeight.ExtraBold,
              lineHeight = 36.sp,
            ),
            color = ext.brandNavy,
          )
          StarRatingRow(
            rating = breakdown.average,
            starSize = 14.dp,
            contentDescription = if (isAr) {
              "متوسط التقييم $formattedAvg من 5"
            } else {
              "Average rating $formattedAvg out of 5"
            },
          )
          Text(
            text = if (isAr) {
              "${breakdown.totalCount} مراجعة"
            } else {
              "${breakdown.totalCount} reviews"
            },
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = ext.mutedText,
          )
        }

        // Divider
        Box(
          modifier = Modifier
            .width(1.dp)
            .height(112.dp)
            .background(ext.cardBorder),
        )

        // Right: Interactive 5-to-1 Star Bars
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          (5 downTo 1).forEach { star ->
            val count = breakdown.distribution[star] ?: 0
            val fraction = if (breakdown.totalCount > 0) {
              count.toFloat() / breakdown.totalCount.toFloat()
            } else {
              0f
            }
            val pct = (fraction * 100).toInt()
            val isSelected = selectedStarFilter == star
            val animatedWidth by animateFloatAsState(
              targetValue = fraction.coerceIn(0f, 1f),
              animationSpec = tween(durationMillis = 320),
              label = "star_bar_$star",
            )
            val barColor = when {
              star >= 4 -> ext.warningAmber
              star == 3 -> ext.brandNavy.copy(alpha = 0.7f)
              else -> MaterialTheme.colorScheme.error.copy(alpha = 0.75f)
            }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(if (isSelected) ext.warningAmberSoft else Color.Transparent)
                .clickable {
                  selectedStarFilter = if (isSelected) null else star
                }
                .padding(horizontal = 6.dp, vertical = 4.dp)
                .testTag("star_filter_bar_$star"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "$star",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isSelected) ext.brandNavy else ext.mutedText,
              )
              Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = if (isSelected || count > 0) ext.warningAmber else MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.size(12.dp),
              )
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(7.dp)
                  .clip(RoundedCornerShape(50))
                  .background(ext.cardBorder.copy(alpha = 0.7f)),
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedWidth)
                    .clip(RoundedCornerShape(50))
                    .background(barColor),
                )
              }
              Text(
                text = "$pct%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = ext.mutedText,
                modifier = Modifier.width(30.dp),
                maxLines = 1,
              )
            }
          }
        }
      }

      // Top Praised Tags
      if (breakdown.topTags.isNotEmpty()) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          breakdown.topTags.forEach { (tagKey, count) ->
            Surface(
              shape = RoundedCornerShape(50),
              color = ext.actionOrangeSoft,
            ) {
              Text(
                text = "${RatingQuickTags.localizeTag(tagKey, lang)} • $count",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = ext.actionOrange,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }
      }

      // Active star filter indicator
      AnimatedVisibility(visible = selectedStarFilter != null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (isAr) {
              "عرض مراجعات $selectedStarFilter نجوم (${filteredReviews.size})"
            } else {
              "Showing $selectedStarFilter-star reviews (${filteredReviews.size})"
            },
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = ext.brandNavy,
          )
          TextButton(
            onClick = { selectedStarFilter = null },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("clear_star_filter_btn"),
          ) {
            Text(if (isAr) "عرض الكل" else "Show All")
          }
        }
      }

      // Verified Reviews List
      if (showReviewsList) {
        HorizontalDivider(color = ext.cardBorder)

        if (filteredReviews.isEmpty()) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.StarBorder,
              contentDescription = null,
              tint = ext.mutedText,
              modifier = Modifier.size(28.dp),
            )
            Text(
              text = if (isAr) {
                "لا توجد مراجعات مطابقة لهذا التقييم"
              } else {
                "No reviews match this star rating yet"
              },
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = ext.mutedText,
            )
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            filteredReviews.take(maxReviewsVisible).forEach { review ->
              VerifiedReviewItemCard(review = review, lang = lang)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VerifiedReviewItemCard(
  review: VerifiedCustomerReviewUi,
  lang: AppLang,
) {
  val isAr = lang == AppLang.AR
  val ext = LocalMostajelColors.current
  val initials = remember(review.customerName) {
    review.customerName.trim().take(1).uppercase()
  }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = ext.cardSurfaceBottom.copy(alpha = 0.72f),
    border = BorderStroke(0.9.dp, ext.cardBorder),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("verified_review_${review.orderCode}"),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(listOf(ext.brandNavy, ext.brandGradientEnd)),
            ),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = initials,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = review.customerName,
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (review.isVerifiedBooking) {
              Surface(
                shape = RoundedCornerShape(50),
                color = ext.successGreenSoft,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = if (isAr) "حجز موثق" else "Verified booking",
                    tint = ext.successGreen,
                    modifier = Modifier.size(11.dp),
                  )
                  Text(
                    text = if (isAr) "موثق" else "Verified",
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Bold,
                    ),
                    color = ext.successGreen,
                  )
                }
              }
            }
          }
          Text(
            text = "${if (isAr) review.serviceNameAr else review.serviceNameEn} • #${review.orderCode} • ${if (isAr) review.dateLabelAr else review.dateLabelEn}",
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        StarRatingRow(
          rating = review.stars.toDouble(),
          starSize = 13.dp,
        )
      }

      if (review.comment.isNotBlank()) {
        Text(
          text = review.comment,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      if (review.tags.isNotEmpty()) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          review.tags.forEach { tag ->
            Surface(
              shape = RoundedCornerShape(50),
              color = ext.cardSurface,
              border = BorderStroke(0.8.dp, ext.cardBorder),
            ) {
              Text(
                text = RatingQuickTags.localizeTag(tag, lang),
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderReviewsBottomSheet(
  providerName: String,
  breakdown: ProviderRatingBreakdown,
  lang: AppLang,
  onDismiss: () -> Unit,
) {
  val isAr = lang == AppLang.AR
  val ext = LocalMostajelColors.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
        .padding(horizontal = 16.dp)
        .padding(bottom = 20.dp)
        .testTag("provider_reviews_sheet"),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = providerName,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = if (isAr) {
              "تفاصيل التقييم والمراجعات الموثقة"
            } else {
              "Star rating & verified customer review breakdown"
            },
            style = MaterialTheme.typography.bodySmall,
            color = ext.mutedText,
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("provider_reviews_sheet_close"),
        ) {
          SoftShadowIcon(
            imageVector = Icons.Filled.Close,
            contentDescription = if (isAr) "إغلاق المراجعات" else "Close reviews",
            tint = ext.mutedText,
            size = 24.dp,
            shadowColor = Color.Black.copy(alpha = 0.16f),
          )
        }
      }

      ProviderRatingBreakdownCard(
        breakdown = breakdown,
        lang = lang,
        showReviewsList = true,
        maxReviewsVisible = 10,
      )

      Spacer(modifier = Modifier.height(4.dp))
    }
  }
}
