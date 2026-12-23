import React, { useState } from 'react';
import { Alert, Pressable, ScrollView, StyleSheet, Text, TextInput, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import { useAppState } from '../context/AppStateContext';
import { ORDER_STATUS_LABELS, OrderStatus } from '../domain/orderRules';
import { t } from '../i18n/translations';

interface Props {
  onOpenChat: (orderCode: string) => void;
}

export const ProviderJobsScreen: React.FC<Props> = ({ onOpenChat }) => {
  const {
    lang,
    isRtl,
    palette,
    orders,
    submitOrderQuote,
    attachTowingPhoto,
    advanceOrderStatus,
  } = useAppState();
  const [laborText, setLaborText] = useState('120');
  const [partsText, setPartsText] = useState('35');
  const rowDir = isRtl ? 'row-reverse' : 'row';
  const textAlign = isRtl ? 'right' : 'left';

  const handleSendQuote = (orderCode: string) => {
    const labor = Math.max(0, Number(laborText) || 0);
    const parts = Math.max(0, Number(partsText) || 0);
    if (labor + parts <= 0) return;
    submitOrderQuote(orderCode, [
      { id: 'labor', titleAr: 'أجور الخدمة والوصول', titleEn: 'Service & Dispatch Labor', amountSar: labor },
      ...(parts > 0
        ? [{ id: 'parts', titleAr: 'قطع الغيار / المواد', titleEn: 'Parts & Materials', amountSar: parts }]
        : []),
    ]);
    Alert.alert(t(lang, 'تم إرسال التسعيرة', 'Quote Sent'), t(lang, 'بانتظار اعتماد العميل (شامل ضريبة 15٪).', 'Waiting for customer approval (incl. 15% VAT).'));
  };

  const tryStatus = (orderCode: string, status: OrderStatus) => {
    const res = advanceOrderStatus(orderCode, status);
    if (!res.ok && res.error) Alert.alert(t(lang, 'لا يمكن المتابعة', 'Gate Blocked'), res.error);
  };

  return (
    <SafeAreaView style={[styles.safe, { backgroundColor: palette.background }]} edges={['top']}>
      <ScrollView contentContainerStyle={styles.content}>
        <Text style={[styles.title, { color: palette.textPrimary, textAlign }]}>
          {t(lang, 'مهامي النشطة', 'Active Jobs')}
        </Text>

        {orders.map((order) => {
          const st = ORDER_STATUS_LABELS[order.status];
          return (
            <View
              key={order.orderCode}
              style={[styles.card, { backgroundColor: palette.surface, borderColor: palette.border }]}
            >
              <View style={[styles.rowBetween, { flexDirection: rowDir }]}>
                <Text style={{ color: palette.emerald, fontWeight: '800' }}>{order.orderCode}</Text>
                <Text style={{ color: palette.teal, fontSize: 12, fontWeight: '700' }}>
                  {t(lang, st.ar, st.en)}
                </Text>
              </View>
              <Text style={[styles.jobTitle, { color: palette.textPrimary, textAlign }]}>
                {t(lang, order.titleAr, order.titleEn)}
              </Text>
              <Text style={{ color: palette.textSecondary, fontSize: 13, textAlign }}>
                {order.district} • {order.totalSar} SAR
              </Text>

              {/* Quote Builder */}
              {order.status !== 'COMPLETED' ? (
                <View style={[styles.quoteBuilder, { backgroundColor: palette.surfaceSoft }]}>
                  <Text style={{ color: palette.textPrimary, fontSize: 13, fontWeight: '800', textAlign }}>
                    {t(lang, 'منشئ التسعيرة (تُضاف ضريبة 15٪ تلقائياً)', 'Quote Builder (+15% VAT auto)')}
                  </Text>
                  <View style={[styles.rowBetween, { flexDirection: rowDir, gap: 8 }]}>
                    <TextInput
                      value={laborText}
                      onChangeText={setLaborText}
                      keyboardType="number-pad"
                      placeholder={t(lang, 'أجور', 'Labor')}
                      style={[styles.input, { backgroundColor: palette.surface, borderColor: palette.border, color: palette.textPrimary }]}
                    />
                    <TextInput
                      value={partsText}
                      onChangeText={setPartsText}
                      keyboardType="number-pad"
                      placeholder={t(lang, 'قطع', 'Parts')}
                      style={[styles.input, { backgroundColor: palette.surface, borderColor: palette.border, color: palette.textPrimary }]}
                    />
                  </View>
                  <Pressable onPress={() => handleSendQuote(order.orderCode)} style={[styles.btn, { backgroundColor: palette.gold }]}>
                    <Text style={styles.btnText}>{t(lang, 'إرسال التسعيرة للعميل', 'Send Quote to Customer')}</Text>
                  </Pressable>
                </View>
              ) : null}

              {/* Towing Photo Proof */}
              {order.serviceSlug === 'towing' && order.status !== 'COMPLETED' ? (
                <View style={[styles.rowBetween, { flexDirection: rowDir, gap: 8 }]}>
                  <Pressable
                    onPress={() => attachTowingPhoto(order.orderCode, 'BEFORE')}
                    style={[styles.outlineBtn, { borderColor: palette.emerald }]}
                  >
                    <Ionicons name="camera" size={16} color={palette.emerald} />
                    <Text style={{ color: palette.emerald, fontSize: 12, fontWeight: '700' }}>
                      {t(lang, `قبل (${order.beforePhotosCount})`, `Before (${order.beforePhotosCount})`)}
                    </Text>
                  </Pressable>
                  <Pressable
                    onPress={() => attachTowingPhoto(order.orderCode, 'AFTER')}
                    style={[styles.outlineBtn, { borderColor: palette.emerald }]}
                  >
                    <Ionicons name="camera" size={16} color={palette.emerald} />
                    <Text style={{ color: palette.emerald, fontSize: 12, fontWeight: '700' }}>
                      {t(lang, `بعد (${order.afterPhotosCount})`, `After (${order.afterPhotosCount})`)}
                    </Text>
                  </Pressable>
                </View>
              ) : null}

              <View style={[styles.rowBetween, { flexDirection: rowDir, gap: 8 }]}>
                <Pressable onPress={() => onOpenChat(order.orderCode)} style={[styles.outlineBtn, { borderColor: palette.teal }]}>
                  <Ionicons name="chatbubbles-outline" size={16} color={palette.teal} />
                  <Text style={{ color: palette.teal, fontSize: 12, fontWeight: '700' }}>{t(lang, 'محادثة', 'Chat')}</Text>
                </Pressable>
                {order.status !== 'COMPLETED' ? (
                  <Pressable
                    onPress={() => tryStatus(order.orderCode, order.status === 'IN_PROGRESS' ? 'COMPLETED' : 'IN_PROGRESS')}
                    style={[styles.btn, { backgroundColor: palette.emerald }]}
                  >
                    <Text style={styles.btnText}>
                      {order.status === 'IN_PROGRESS'
                        ? t(lang, 'إتمام المهمة', 'Mark Complete')
                        : t(lang, 'بدء التنفيذ', 'Start Job')}
                    </Text>
                  </Pressable>
                ) : null}
              </View>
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
  title: { fontSize: 24, fontWeight: '800' },
  card: { borderRadius: 20, borderWidth: 1, padding: 16, gap: 10 },
  rowBetween: { justifyContent: 'space-between', alignItems: 'center' },
  jobTitle: { fontSize: 17, fontWeight: '800' },
  quoteBuilder: { borderRadius: 14, padding: 12, gap: 8 },
  input: { flex: 1, height: 42, borderWidth: 1, borderRadius: 10, paddingHorizontal: 12, fontSize: 14, fontWeight: '700' },
  btn: { flex: 1, height: 42, borderRadius: 12, alignItems: 'center', justifyContent: 'center' },
  btnText: { color: '#FFFFFF', fontSize: 13, fontWeight: '800' },
  outlineBtn: { flex: 1, height: 42, borderRadius: 12, borderWidth: 1, flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: 6 },
});
