import React, { useState } from 'react';
import { Alert, Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import { useAppState } from '../context/AppStateContext';
import { ORDER_STATUS_LABELS, OrderStatus } from '../domain/orderRules';
import { strings, t } from '../i18n/translations';

interface Props {
  onOpenChat: (orderCode: string) => void;
}

export const OrdersScreen: React.FC<Props> = ({ onOpenChat }) => {
  const {
    lang,
    isRtl,
    palette,
    orders,
    approveOrderPrice,
    rejectOrderPrice,
    attachTowingPhoto,
    advanceOrderStatus,
    rateOrder,
    openDispute,
  } = useAppState();
  const [selectedStars, setSelectedStars] = useState<Record<string, number>>({});
  const rowDir = isRtl ? 'row-reverse' : 'row';
  const textAlign = isRtl ? 'right' : 'left';

  const tryAdvance = (orderCode: string, target: OrderStatus) => {
    const result = advanceOrderStatus(orderCode, target);
    if (!result.ok && result.error) {
      Alert.alert(t(lang, 'إجراء مطلوب قبل المتابعة', 'Action Required'), result.error);
    }
  };

  const handleDispute = (orderCode: string) => {
    Alert.alert(
      t(lang, 'تفعيل حماية SLA / بلاغ', 'SLA Protection / Dispute'),
      t(
        lang,
        'سيتم تجميد مبلغ الضمان فوراً وإضافة تعويض 15٪ في محفظتك لحين مراجعة الدعم.',
        'Escrow will be frozen and a 15% SLA credit issued to your wallet pending support review.',
      ),
      [
        { text: t(lang, 'إلغاء', 'Cancel'), style: 'cancel' },
        {
          text: t(lang, 'تجميد وإبلاغ', 'Freeze & Report'),
          style: 'destructive',
          onPress: () => openDispute(orderCode, t(lang, 'تأخير عن الوقت المحدد', 'Arrival delay beyond SLA')),
        },
      ],
    );
  };

  return (
    <SafeAreaView style={[styles.safe, { backgroundColor: palette.background }]} edges={['top']}>
      <ScrollView contentContainerStyle={styles.content}>
        <Text style={[styles.title, { color: palette.textPrimary, textAlign }]}>
          {t(lang, strings.tabs.orders.ar, strings.tabs.orders.en)}
        </Text>

        {orders.map((order) => {
          const statusLabel = ORDER_STATUS_LABELS[order.status];
          const isTowing = order.serviceSlug === 'towing';
          const stars = selectedStars[order.orderCode] ?? order.rating ?? 5;

          return (
            <View
              key={order.orderCode}
              style={[styles.card, { backgroundColor: palette.surface, borderColor: palette.border }]}
            >
              <View style={[styles.cardHeader, { flexDirection: rowDir }]}>
                <Text style={[styles.orderCode, { color: palette.emerald }]}>{order.orderCode}</Text>
                <View
                  style={[
                    styles.statusBadge,
                    {
                      backgroundColor:
                        order.status === 'DISPUTED' ? palette.dangerSoft : palette.tealSoft,
                    },
                  ]}
                >
                  <Text
                    style={[
                      styles.statusText,
                      { color: order.status === 'DISPUTED' ? palette.danger : palette.teal },
                    ]}
                  >
                    {t(lang, statusLabel.ar, statusLabel.en)}
                  </Text>
                </View>
              </View>

              <Text style={[styles.orderTitle, { color: palette.textPrimary, textAlign }]}>
                {t(lang, order.titleAr, order.titleEn)}
              </Text>
              <Text style={[styles.provider, { color: palette.textSecondary, textAlign }]}>
                {t(lang, order.providerNameAr, order.providerNameEn)} • {order.district}
              </Text>
              {order.dropoffDistrict ? (
                <Text style={[styles.provider, { color: palette.textSecondary, textAlign }]}>
                  {t(lang, `إلى: ${order.dropoffDistrict}`, `To: ${order.dropoffDistrict}`)}
                </Text>
              ) : null}

              {/* Itemized Quote + VAT 15% */}
              <View style={[styles.quoteBox, { backgroundColor: palette.surfaceSoft }]}>
                {order.quoteItems.map((qi) => (
                  <View key={qi.id} style={[styles.lineRow, { flexDirection: rowDir }]}>
                    <Text style={{ color: palette.textSecondary, fontSize: 12 }}>
                      {t(lang, qi.titleAr, qi.titleEn)}
                    </Text>
                    <Text style={{ color: palette.textPrimary, fontSize: 12, fontWeight: '700' }}>
                      {qi.amountSar} SAR
                    </Text>
                  </View>
                ))}
                <View style={[styles.lineRow, { flexDirection: rowDir }]}>
                  <Text style={{ color: palette.textSecondary, fontSize: 12 }}>
                    {t(lang, 'ضريبة القيمة المضافة 15٪', 'VAT (15%)')}
                  </Text>
                  <Text style={{ color: palette.textPrimary, fontSize: 12, fontWeight: '700' }}>
                    {order.vatSar} SAR
                  </Text>
                </View>
                <View style={[styles.lineRow, { flexDirection: rowDir }]}>
                  <Text style={{ color: palette.textPrimary, fontSize: 13, fontWeight: '800' }}>
                    {t(lang, 'الإجمالي (ضمان)', 'Total (Escrow)')}
                  </Text>
                  <Text style={{ color: palette.emerald, fontSize: 14, fontWeight: '800' }}>
                    {order.totalSar} SAR • {order.escrowStatus}
                  </Text>
                </View>
              </View>

              {order.slaCreditSar ? (
                <Text style={{ color: palette.gold, fontSize: 12, fontWeight: '700', textAlign }}>
                  {t(
                    lang,
                    `تم تعويضك بـ ${order.slaCreditSar} ر.س (${order.disputeReason})`,
                    `SLA credit issued: ${order.slaCreditSar} SAR (${order.disputeReason})`,
                  )}
                </Text>
              ) : null}

              {/* Towing Photo Gates */}
              {isTowing && order.status !== 'COMPLETED' && order.status !== 'DISPUTED' ? (
                <View style={[styles.photoRow, { flexDirection: rowDir }]}>
                  <Pressable
                    onPress={() => attachTowingPhoto(order.orderCode, 'BEFORE')}
                    style={[
                      styles.secondaryBtn,
                      { borderColor: order.beforePhotosCount > 0 ? palette.emerald : palette.border },
                    ]}
                  >
                    <Ionicons
                      name={order.beforePhotosCount > 0 ? 'checkmark-circle' : 'camera-outline'}
                      size={16}
                      color={order.beforePhotosCount > 0 ? palette.emerald : palette.textSecondary}
                    />
                    <Text style={[styles.secondaryText, { color: palette.textPrimary }]}>
                      {t(lang, `قبل (${order.beforePhotosCount})`, `Before (${order.beforePhotosCount})`)}
                    </Text>
                  </Pressable>
                  <Pressable
                    onPress={() => attachTowingPhoto(order.orderCode, 'AFTER')}
                    style={[
                      styles.secondaryBtn,
                      { borderColor: order.afterPhotosCount > 0 ? palette.emerald : palette.border },
                    ]}
                  >
                    <Ionicons
                      name={order.afterPhotosCount > 0 ? 'checkmark-circle' : 'camera-outline'}
                      size={16}
                      color={order.afterPhotosCount > 0 ? palette.emerald : palette.textSecondary}
                    />
                    <Text style={[styles.secondaryText, { color: palette.textPrimary }]}>
                      {t(lang, `بعد (${order.afterPhotosCount})`, `After (${order.afterPhotosCount})`)}
                    </Text>
                  </Pressable>
                </View>
              ) : null}

              {/* Chat + Dispute Shortcuts */}
              <View style={[styles.photoRow, { flexDirection: rowDir }]}>
                <Pressable
                  onPress={() => onOpenChat(order.orderCode)}
                  style={[styles.secondaryBtn, { borderColor: palette.teal }]}
                >
                  <Ionicons name="chatbubbles-outline" size={16} color={palette.teal} />
                  <Text style={[styles.secondaryText, { color: palette.teal }]}>
                    {t(lang, 'محادثة', 'Chat')}
                  </Text>
                </Pressable>
                {order.status !== 'COMPLETED' && order.status !== 'DISPUTED' ? (
                  <Pressable
                    onPress={() => handleDispute(order.orderCode)}
                    style={[styles.secondaryBtn, { borderColor: palette.danger }]}
                  >
                    <Ionicons name="alert-circle-outline" size={16} color={palette.danger} />
                    <Text style={[styles.secondaryText, { color: palette.danger }]}>
                      {t(lang, 'بلاغ / SLA', 'Dispute / SLA')}
                    </Text>
                  </Pressable>
                ) : null}
              </View>

              {/* Quote Approval & Status Actions */}
              {order.status !== 'COMPLETED' && order.status !== 'DISPUTED' ? (
                <View style={[styles.actionsRow, { flexDirection: rowDir }]}>
                  {!order.priceApproved ? (
                    <>
                      <Pressable
                        onPress={() => rejectOrderPrice(order.orderCode)}
                        style={[styles.primaryBtn, { backgroundColor: palette.danger }]}
                      >
                        <Text style={styles.primaryBtnText}>{t(lang, 'رفض', 'Reject')}</Text>
                      </Pressable>
                      <Pressable
                        onPress={() => approveOrderPrice(order.orderCode)}
                        style={[styles.primaryBtn, { backgroundColor: palette.gold }]}
                      >
                        <Text style={styles.primaryBtnText}>{t(lang, 'اعتماد السعر', 'Approve Quote')}</Text>
                      </Pressable>
                    </>
                  ) : order.status !== 'IN_PROGRESS' ? (
                    <Pressable
                      onPress={() => tryAdvance(order.orderCode, 'IN_PROGRESS')}
                      style={[styles.primaryBtn, { backgroundColor: palette.teal }]}
                    >
                      <Text style={styles.primaryBtnText}>{t(lang, 'بدء التنفيذ', 'Start Job')}</Text>
                    </Pressable>
                  ) : (
                    <Pressable
                      onPress={() => tryAdvance(order.orderCode, 'COMPLETED')}
                      style={[styles.primaryBtn, { backgroundColor: palette.emerald }]}
                    >
                      <Text style={styles.primaryBtnText}>
                        {t(lang, 'إتمام وتحرير الضمان', 'Complete & Release')}
                      </Text>
                    </Pressable>
                  )}
                </View>
              ) : null}

              {/* Post-Completion Rating */}
              {order.status === 'COMPLETED' ? (
                <View style={[styles.ratingBox, { borderTopColor: palette.border }]}>
                  <Text style={[styles.secondaryText, { color: palette.textPrimary, textAlign }]}>
                    {order.rating
                      ? t(lang, `تقييمك: ${order.rating}/5 نجوم`, `Your Rating: ${order.rating}/5 Stars`)
                      : t(lang, 'قيّم الخدمة لإغلاق التجربة', 'Rate this service')}
                  </Text>
                  <View style={[styles.starsRow, { flexDirection: rowDir }]}>
                    {[1, 2, 3, 4, 5].map((n) => (
                      <Pressable
                        key={n}
                        onPress={() => {
                          setSelectedStars((prev) => ({ ...prev, [order.orderCode]: n }));
                          rateOrder(order.orderCode, n, '');
                        }}
                      >
                        <Ionicons
                          name={n <= stars ? 'star' : 'star-outline'}
                          size={24}
                          color="#B58320"
                        />
                      </Pressable>
                    ))}
                  </View>
                </View>
              ) : null}
            </View>
          );
        })}
      </ScrollView>
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  safe: { flex: 1 },
  content: { padding: 16, gap: 14, paddingBottom: 32 },
  title: { fontSize: 24, fontWeight: '800', marginBottom: 4 },
  card: { borderRadius: 20, borderWidth: 1, padding: 16, gap: 10 },
  cardHeader: { alignItems: 'center', justifyContent: 'space-between' },
  orderCode: { fontSize: 14, fontWeight: '800' },
  statusBadge: { paddingHorizontal: 10, paddingVertical: 4, borderRadius: 99 },
  statusText: { fontSize: 12, fontWeight: '700' },
  orderTitle: { fontSize: 17, fontWeight: '800' },
  provider: { fontSize: 13 },
  quoteBox: { borderRadius: 12, padding: 12, gap: 6 },
  lineRow: { justifyContent: 'space-between', alignItems: 'center' },
  photoRow: { gap: 8 },
  secondaryBtn: { flex: 1, height: 40, borderRadius: 12, borderWidth: 1, flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: 6 },
  secondaryText: { fontSize: 12, fontWeight: '700' },
  actionsRow: { gap: 8 },
  primaryBtn: { flex: 1, height: 44, borderRadius: 12, alignItems: 'center', justifyContent: 'center' },
  primaryBtnText: { color: '#FFFFFF', fontSize: 13, fontWeight: '800' },
  ratingBox: { borderTopWidth: 1, paddingTop: 10, gap: 8 },
  starsRow: { gap: 8 },
});
