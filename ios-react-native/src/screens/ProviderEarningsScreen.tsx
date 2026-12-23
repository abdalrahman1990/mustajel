import React from 'react';
import { ScrollView, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { LinearGradient } from 'expo-linear-gradient';
import { Ionicons } from '@expo/vector-icons';
import { useAppState } from '../context/AppStateContext';
import { t } from '../i18n/translations';

export const ProviderEarningsScreen: React.FC = () => {
  const { lang, isRtl, palette, providerProfile, walletEscrowSar } = useAppState();
  const rowDir = isRtl ? 'row-reverse' : 'row';
  const textAlign = isRtl ? 'right' : 'left';

  return (
    <SafeAreaView style={[styles.safe, { backgroundColor: palette.background }]} edges={['top']}>
      <ScrollView contentContainerStyle={styles.content}>
        <Text style={[styles.title, { color: palette.textPrimary, textAlign }]}>
          {t(lang, 'أرباح المزود', 'Provider Earnings')}
        </Text>

        <LinearGradient colors={[palette.emeraldDark, palette.emerald]} style={styles.hero}>
          <Text style={styles.heroLabel}>{t(lang, 'أرباح الأسبوع', 'Weekly Earnings')}</Text>
          <Text style={styles.heroValue}>{providerProfile.weekEarningsSar.toFixed(0)} SAR</Text>
          <View style={[styles.statsRow, { flexDirection: rowDir }]}>
            <View style={styles.statBox}>
              <Text style={styles.statLabel}>{t(lang, 'اليوم', 'Today')}</Text>
              <Text style={styles.statVal}>{providerProfile.todayEarningsSar} SAR</Text>
            </View>
            <View style={styles.statBox}>
              <Text style={styles.statLabel}>{t(lang, 'بالضمان', 'In Escrow')}</Text>
              <Text style={styles.statVal}>{walletEscrowSar.toFixed(0)} SAR</Text>
            </View>
          </View>
        </LinearGradient>

        <View style={[styles.grid, { flexDirection: rowDir }]}>
          <View style={[styles.metricCard, { backgroundColor: palette.surface, borderColor: palette.border }]}>
            <Ionicons name="checkmark-done-circle" size={26} color={palette.emerald} />
            <Text style={[styles.metricVal, { color: palette.textPrimary }]}>
              {providerProfile.completedJobsCount}
            </Text>
            <Text style={{ color: palette.textSecondary, fontSize: 12 }}>
              {t(lang, 'مهمة مكتملة', 'Completed Jobs')}
            </Text>
          </View>
          <View style={[styles.metricCard, { backgroundColor: palette.surface, borderColor: palette.border }]}>
            <Ionicons name="star" size={26} color={palette.gold} />
            <Text style={[styles.metricVal, { color: palette.textPrimary }]}>
              {providerProfile.ratingAvg.toFixed(1)}
            </Text>
            <Text style={{ color: palette.textSecondary, fontSize: 12 }}>
              {t(lang, 'متوسط التقييم', 'Avg Rating')}
            </Text>
          </View>
        </View>

        <View style={[styles.infoCard, { backgroundColor: palette.surface, borderColor: palette.border }]}>
          <Text style={[styles.infoHead, { color: palette.textPrimary, textAlign }]}>
            {t(lang, 'حالة التوثيق والمركبة', 'Verification & Vehicle')}
          </Text>
          <Text style={{ color: palette.textSecondary, fontSize: 13, textAlign }}>
            {providerProfile.fullName} • {providerProfile.cityHub}
          </Text>
          <Text style={{ color: palette.emerald, fontSize: 13, fontWeight: '800', textAlign }}>
            {providerProfile.plateOrLicense} • {providerProfile.approvalStatus}
          </Text>
        </View>
      </ScrollView>
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  safe: { flex: 1 },
  content: { padding: 16, gap: 14, paddingBottom: 32 },
  title: { fontSize: 24, fontWeight: '800' },
  hero: { borderRadius: 22, padding: 20, gap: 12 },
  heroLabel: { color: '#D1FAE5', fontSize: 13, fontWeight: '600' },
  heroValue: { color: '#FFFFFF', fontSize: 32, fontWeight: '800' },
  statsRow: { gap: 10 },
  statBox: { flex: 1, backgroundColor: 'rgba(255,255,255,0.14)', borderRadius: 12, padding: 12 },
  statLabel: { color: '#E2E8F0', fontSize: 11, fontWeight: '600' },
  statVal: { color: '#FFFFFF', fontSize: 16, fontWeight: '800', marginTop: 2 },
  grid: { gap: 12 },
  metricCard: { flex: 1, borderRadius: 18, borderWidth: 1, padding: 16, alignItems: 'center', gap: 6 },
  metricVal: { fontSize: 24, fontWeight: '800' },
  infoCard: { borderRadius: 18, borderWidth: 1, padding: 16, gap: 6 },
  infoHead: { fontSize: 16, fontWeight: '800' },
});
