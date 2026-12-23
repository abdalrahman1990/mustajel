import React from 'react';
import { Alert, Pressable, ScrollView, StyleSheet, Switch, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { LinearGradient } from 'expo-linear-gradient';
import { Ionicons } from '@expo/vector-icons';
import { useAppState } from '../context/AppStateContext';
import { t } from '../i18n/translations';

interface Props {
  onOpenAuth: () => void;
  onAcceptedJob: () => void;
}

export const ProviderRadarScreen: React.FC<Props> = ({ onOpenAuth, onAcceptedJob }) => {
  const {
    lang,
    isRtl,
    palette,
    providerProfile,
    toggleProviderOnline,
    incomingJobs,
    acceptIncomingJob,
    declineIncomingJob,
  } = useAppState();
  const rowDir = isRtl ? 'row-reverse' : 'row';
  const textAlign = isRtl ? 'right' : 'left';

  const handleAccept = (jobId: string) => {
    const order = acceptIncomingJob(jobId);
    if (order) {
      Alert.alert(
        t(lang, 'تم قبول الطلب', 'Job Accepted'),
        t(lang, `الطلب ${order.orderCode} جاهز للتنفيذ.`, `Order ${order.orderCode} is now active.`),
        [{ text: t(lang, 'إدارة الطلب', 'Manage Job'), onPress: onAcceptedJob }],
      );
    }
  };

  return (
    <SafeAreaView style={[styles.safe, { backgroundColor: palette.background }]} edges={['top']}>
      <ScrollView contentContainerStyle={styles.content}>
        <View style={[styles.headerRow, { flexDirection: rowDir }]}>
          <Text style={[styles.title, { color: palette.textPrimary }]}>
            {t(lang, 'رادار المزود', 'Provider Radar')}
          </Text>
          <Pressable
            onPress={onOpenAuth}
            style={[styles.iconBtn, { backgroundColor: palette.surface, borderColor: palette.border }]}
          >
            <Ionicons name="settings-outline" size={20} color={palette.textPrimary} />
          </Pressable>
        </View>

        <LinearGradient
          colors={[palette.navy, palette.emeraldDark]}
          style={styles.statusCard}
        >
          <View style={[styles.headerRow, { flexDirection: rowDir }]}>
            <View style={{ flex: 1 }}>
              <Text style={styles.providerName}>{providerProfile.fullName}</Text>
              <Text style={styles.providerSub}>
                {providerProfile.plateOrLicense} • {providerProfile.approvalStatus}
              </Text>
            </View>
            <Switch
              value={providerProfile.isOnline}
              onValueChange={toggleProviderOnline}
              trackColor={{ true: '#10B981', false: '#475569' }}
            />
          </View>
          <Text style={[styles.onlineText, { textAlign }]}>
            {providerProfile.isOnline
              ? t(lang, 'متصل وجاهز لاستقبال الطلبات القريبة', 'Online — receiving nearby dispatch requests')
              : t(lang, 'غير متصل — لن تصلك طلبات جديدة', 'Offline — paused new dispatch requests')}
          </Text>
        </LinearGradient>

        <Text style={[styles.sectionTitle, { color: palette.textPrimary, textAlign }]}>
          {t(lang, `طلبات واردة (${incomingJobs.length})`, `Incoming Requests (${incomingJobs.length})`)}
        </Text>

        {incomingJobs.length === 0 ? (
          <View style={[styles.emptyCard, { backgroundColor: palette.surface, borderColor: palette.border }]}>
            <Ionicons name="radio-outline" size={32} color={palette.textSecondary} />
            <Text style={{ color: palette.textSecondary }}>
              {t(lang, 'لا توجد طلبات جديدة حالياً', 'No pending job offers right now')}
            </Text>
          </View>
        ) : (
          incomingJobs.map((job) => (
            <View
              key={job.id}
              style={[styles.card, { backgroundColor: palette.surface, borderColor: palette.border }]}
            >
              <View style={[styles.headerRow, { flexDirection: rowDir }]}>
                <Text style={[styles.jobTitle, { color: palette.textPrimary, flex: 1, textAlign }]}>
                  {t(lang, job.titleAr, job.titleEn)}
                </Text>
                <View style={[styles.slaBadge, { backgroundColor: palette.goldSoft }]}>
                  <Text style={{ color: palette.gold, fontSize: 12, fontWeight: '800' }}>
                    {job.slaMinutesLeft}m SLA
                  </Text>
                </View>
              </View>
              <Text style={{ color: palette.textSecondary, fontSize: 13, textAlign }}>
                {job.customerName} • {job.district}
              </Text>
              <View style={[styles.headerRow, { flexDirection: rowDir }]}>
                <Text style={{ color: palette.emerald, fontSize: 16, fontWeight: '800' }}>
                  {job.estimatedSar} SAR
                </Text>
                <Text style={{ color: palette.textSecondary, fontSize: 13, fontWeight: '700' }}>
                  {job.distanceKm} km
                </Text>
              </View>
              <View style={[styles.actionsRow, { flexDirection: rowDir }]}>
                <Pressable
                  onPress={() => declineIncomingJob(job.id)}
                  style={[styles.btn, { backgroundColor: palette.surfaceSoft }]}
                >
                  <Text style={{ color: palette.textPrimary, fontWeight: '700' }}>
                    {t(lang, 'تخطي', 'Decline')}
                  </Text>
                </Pressable>
                <Pressable
                  onPress={() => handleAccept(job.id)}
                  style={[styles.btn, { backgroundColor: palette.emerald }]}
                >
                  <Text style={{ color: '#FFFFFF', fontWeight: '800' }}>
                    {t(lang, 'قبول الطلب', 'Accept Job')}
                  </Text>
                </Pressable>
              </View>
            </View>
          ))
        )}
      </ScrollView>
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  safe: { flex: 1 },
  content: { padding: 16, gap: 14, paddingBottom: 32 },
  headerRow: { alignItems: 'center', justifyContent: 'space-between', gap: 10 },
  title: { fontSize: 24, fontWeight: '800' },
  iconBtn: { width: 42, height: 42, borderRadius: 21, borderWidth: 1, alignItems: 'center', justifyContent: 'center' },
  statusCard: { borderRadius: 22, padding: 18, gap: 10 },
  providerName: { color: '#FFFFFF', fontSize: 19, fontWeight: '800' },
  providerSub: { color: '#CBD5E1', fontSize: 12, marginTop: 2 },
  onlineText: { color: '#D1FAE5', fontSize: 13, fontWeight: '600' },
  sectionTitle: { fontSize: 17, fontWeight: '800', marginTop: 4 },
  emptyCard: { borderRadius: 18, borderWidth: 1, padding: 28, alignItems: 'center', gap: 8 },
  card: { borderRadius: 18, borderWidth: 1, padding: 16, gap: 10 },
  jobTitle: { fontSize: 16, fontWeight: '800' },
  slaBadge: { paddingHorizontal: 9, paddingVertical: 4, borderRadius: 10 },
  actionsRow: { gap: 10, marginTop: 4 },
  btn: { flex: 1, height: 44, borderRadius: 12, alignItems: 'center', justifyContent: 'center' },
});
