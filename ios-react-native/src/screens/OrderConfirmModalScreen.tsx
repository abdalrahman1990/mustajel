import React, { useState } from 'react';
import { Pressable, ScrollView, StyleSheet, Switch, Text, TextInput, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import * as Haptics from 'expo-haptics';
import { useAppState } from '../context/AppStateContext';
import { calculateTowingRangeSar } from '../domain/geoMath';
import { computeCheckoutBreakdown } from '../domain/orderRules';
import { ServiceItem } from '../domain/servicesCatalog';
import { VAT_PCT } from '../context/seedData';
import { t } from '../i18n/translations';

interface Props {
  service: ServiceItem;
  onClose: () => void;
  onBooked: () => void;
}

const DIST_PRESETS_KM = [5, 10, 20, 35];
const SCHEDULE_SLOTS = ['14:00 - 16:00', '16:00 - 18:00', '19:00 - 21:00'];

export const OrderConfirmModalScreen: React.FC<Props> = ({ service, onClose, onBooked }) => {
  const { lang, isRtl, palette, walletAvailableSar, createOrder } = useAppState();
  const [district, setDistrict] = useState('حي العليا، الرياض');
  const [dropoff, setDropoff] = useState('صناعية أم الحمام، الرياض');
  const [distanceKm, setDistanceKm] = useState(10);
  const [isScheduled, setIsScheduled] = useState(false);
  const [slot, setSlot] = useState(SCHEDULE_SLOTS[0]);
  const [notes, setNotes] = useState('');
  const [useWallet, setUseWallet] = useState(true);

  const [minSar, maxSar] = service.requiresDropoff
    ? calculateTowingRangeSar(service.basePriceSar, service.perKmSar, distanceKm)
    : [service.basePriceSar, service.basePriceSar];

  const grossTotal = service.requiresDropoff ? minSar : service.basePriceSar;
  const breakdown = computeCheckoutBreakdown(grossTotal, VAT_PCT, walletAvailableSar, useWallet);

  const rowDir = isRtl ? 'row-reverse' : 'row';
  const textAlign = isRtl ? 'right' : 'left';

  const handleConfirm = () => {
    void Haptics.notificationAsync(Haptics.NotificationFeedbackType.Success);
    createOrder({
      serviceSlug: service.slug,
      titleAr: service.nameAr,
      titleEn: service.nameEn,
      providerNameAr:
        service.slug === 'towing' ? 'سطحة طريق الملك فهد' : `فريق ${service.nameAr} المعتمد`,
      providerNameEn:
        service.slug === 'towing' ? 'King Fahd Express Towing' : `Verified ${service.nameEn} Crew`,
      district: district.trim() || 'حي العليا، الرياض',
      dropoffDistrict: service.requiresDropoff ? dropoff.trim() : undefined,
      notes: notes.trim() || undefined,
      isScheduled,
      scheduledSlot: isScheduled ? slot : undefined,
      totalSar: grossTotal,
    });
    onBooked();
  };

  return (
    <SafeAreaView style={[styles.safe, { backgroundColor: palette.background }]}>
      <ScrollView contentContainerStyle={styles.content}>
        <View style={[styles.header, { flexDirection: rowDir }]}>
          <Text style={[styles.title, { color: palette.textPrimary }]}>
            {t(lang, `تأكيد طلب ${service.nameAr}`, `Confirm ${service.nameEn}`)}
          </Text>
          <Pressable onPress={onClose} style={styles.closeBtn}>
            <Ionicons name="close" size={26} color={palette.textPrimary} />
          </Pressable>
        </View>

        <View style={[styles.card, { backgroundColor: palette.surface, borderColor: palette.border }]}>
          <Text style={[styles.label, { color: palette.textSecondary, textAlign }]}>
            {t(lang, 'موقع الخدمة / الاستلام', 'Service / Pickup Location')}
          </Text>
          <TextInput
            value={district}
            onChangeText={setDistrict}
            style={[styles.input, { color: palette.textPrimary, borderColor: palette.border, textAlign }]}
          />

          {service.requiresDropoff ? (
            <>
              <Text style={[styles.label, { color: palette.textSecondary, textAlign }]}>
                {t(lang, 'وجهة التنزيل (الورشة / المنزل)', 'Drop-off Destination')}
              </Text>
              <TextInput
                value={dropoff}
                onChangeText={setDropoff}
                style={[styles.input, { color: palette.textPrimary, borderColor: palette.border, textAlign }]}
              />
              <Text style={[styles.label, { color: palette.textSecondary, textAlign }]}>
                {t(lang, `المسافة التقديرية (${minSar}–${maxSar} ر.س)`, `Estimated Distance (${minSar}–${maxSar} SAR)`)}
              </Text>
              <View style={[styles.chipsRow, { flexDirection: rowDir }]}>
                {DIST_PRESETS_KM.map((km) => (
                  <Pressable
                    key={km}
                    onPress={() => setDistanceKm(km)}
                    style={[
                      styles.chip,
                      {
                        backgroundColor: distanceKm === km ? palette.emerald : palette.surfaceSoft,
                      },
                    ]}
                  >
                    <Text style={{ color: distanceKm === km ? '#FFFFFF' : palette.textPrimary, fontWeight: '700', fontSize: 13 }}>
                      {km} km
                    </Text>
                  </Pressable>
                ))}
              </View>
            </>
          ) : null}

          <View style={[styles.switchRow, { flexDirection: rowDir }]}>
            <Text style={[styles.label, { color: palette.textPrimary }]}>
              {t(lang, 'جدولة لوقت لاحق', 'Schedule for Later')}
            </Text>
            <Switch value={isScheduled} onValueChange={setIsScheduled} trackColor={{ true: palette.emerald }} />
          </View>
          {isScheduled ? (
            <View style={[styles.chipsRow, { flexDirection: rowDir }]}>
              {SCHEDULE_SLOTS.map((s) => (
                <Pressable
                  key={s}
                  onPress={() => setSlot(s)}
                  style={[styles.chip, { backgroundColor: slot === s ? palette.navy : palette.surfaceSoft }]}
                >
                  <Text style={{ color: slot === s ? '#FFFFFF' : palette.textPrimary, fontSize: 11, fontWeight: '700' }}>
                    {s}
                  </Text>
                </Pressable>
              ))}
            </View>
          ) : null}

          <Text style={[styles.label, { color: palette.textSecondary, textAlign }]}>
            {t(lang, 'ملاحظات للمزود', 'Notes for Provider')}
          </Text>
          <TextInput
            value={notes}
            onChangeText={setNotes}
            multiline
            placeholder={t(lang, 'مثال: رقم المبنى أو نوع السيارة...', 'e.g. Gate code or vehicle model...')}
            placeholderTextColor={palette.textSecondary}
            style={[styles.input, { height: 74, paddingTop: 10, color: palette.textPrimary, borderColor: palette.border, textAlign }]}
          />
        </View>

        {/* VAT & Escrow Checkout Breakdown */}
        <View style={[styles.card, { backgroundColor: palette.surface, borderColor: palette.border }]}>
          <Text style={[styles.sectionHead, { color: palette.textPrimary, textAlign }]}>
            {t(lang, 'ملخص الدفع وضمان الريال', 'VAT & Escrow Breakdown')}
          </Text>
          <View style={[styles.lineRow, { flexDirection: rowDir }]}>
            <Text style={{ color: palette.textSecondary }}>{t(lang, 'المبلغ قبل الضريبة', 'Subtotal (Excl. VAT)')}</Text>
            <Text style={{ color: palette.textPrimary, fontWeight: '700' }}>{breakdown.subtotalBeforeVatSar} SAR</Text>
          </View>
          <View style={[styles.lineRow, { flexDirection: rowDir }]}>
            <Text style={{ color: palette.textSecondary }}>{t(lang, 'ضريبة القيمة المضافة 15٪', 'Saudi VAT (15%)')}</Text>
            <Text style={{ color: palette.textPrimary, fontWeight: '700' }}>{breakdown.vatSar} SAR</Text>
          </View>
          <View style={[styles.switchRow, { flexDirection: rowDir }]}>
            <Text style={{ color: palette.textPrimary, fontWeight: '600' }}>
              {t(lang, `استخدام المحفظة (${walletAvailableSar.toFixed(0)} ر.س)`, `Apply Wallet (${walletAvailableSar.toFixed(0)} SAR)`)}
            </Text>
            <Switch value={useWallet} onValueChange={setUseWallet} trackColor={{ true: palette.emerald }} />
          </View>
          <View style={[styles.lineRow, { flexDirection: rowDir }]}>
            <Text style={{ color: palette.emerald, fontWeight: '700' }}>{t(lang, 'المخصوم/المحجوز من المحفظة', 'Held from Wallet')}</Text>
            <Text style={{ color: palette.emerald, fontWeight: '800' }}>-{breakdown.walletAppliedSar.toFixed(2)} SAR</Text>
          </View>
          <View style={[styles.divider, { backgroundColor: palette.border }]} />
          <View style={[styles.lineRow, { flexDirection: rowDir }]}>
            <Text style={{ color: palette.textPrimary, fontWeight: '800', fontSize: 16 }}>
              {t(lang, 'المتبقي عبر Apple Pay / مدى', 'Due via Apple Pay / Mada')}
            </Text>
            <Text style={{ color: palette.emerald, fontWeight: '800', fontSize: 18 }}>
              {breakdown.remainingGatewayDueSar.toFixed(2)} SAR
            </Text>
          </View>
        </View>

        <Pressable onPress={handleConfirm} style={[styles.cta, { backgroundColor: palette.emerald }]}>
          <Ionicons name="shield-checkmark" size={20} color="#FFFFFF" />
          <Text style={styles.ctaText}>
            {t(lang, 'تأكيد وحجز الضمان الآن', 'Confirm & Hold in Escrow')}
          </Text>
        </Pressable>
      </ScrollView>
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  safe: { flex: 1 },
  content: { padding: 18, gap: 14, paddingBottom: 32 },
  header: { alignItems: 'center', justifyContent: 'space-between' },
  title: { fontSize: 20, fontWeight: '800', flex: 1 },
  closeBtn: { width: 44, height: 44, alignItems: 'center', justifyContent: 'center' },
  card: { borderRadius: 20, borderWidth: 1, padding: 16, gap: 10 },
  label: { fontSize: 13, fontWeight: '700' },
  input: { height: 46, borderWidth: 1.2, borderRadius: 12, paddingHorizontal: 12, fontSize: 14 },
  chipsRow: { gap: 8, flexWrap: 'wrap' },
  chip: { flex: 1, minWidth: 68, height: 38, borderRadius: 10, alignItems: 'center', justifyContent: 'center' },
  switchRow: { alignItems: 'center', justifyContent: 'space-between', paddingVertical: 4 },
  sectionHead: { fontSize: 16, fontWeight: '800' },
  lineRow: { justifyContent: 'space-between', alignItems: 'center' },
  divider: { height: 1, marginVertical: 4 },
  cta: { height: 52, borderRadius: 14, flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: 8 },
  ctaText: { color: '#FFFFFF', fontSize: 15, fontWeight: '800' },
});
