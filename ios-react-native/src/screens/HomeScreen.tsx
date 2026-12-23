import React, { useMemo, useState } from 'react';
import { Pressable, ScrollView, StyleSheet, Text, TextInput, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { LinearGradient } from 'expo-linear-gradient';
import { Ionicons } from '@expo/vector-icons';
import { useAppState } from '../context/AppStateContext';
import { MOSTAJEL_SERVICES, SERVICE_GROUPS, ServiceGroup, ServiceItem } from '../domain/servicesCatalog';
import { strings, t } from '../i18n/translations';

interface Props {
  onOpenLiveMap: () => void;
  onOpenWallet: () => void;
  onOpenAuth: () => void;
  onOpenNotifications: () => void;
  onSelectService: (service: ServiceItem) => void;
}

export const HomeScreen: React.FC<Props> = ({
  onOpenLiveMap,
  onOpenWallet,
  onOpenAuth,
  onOpenNotifications,
  onSelectService,
}) => {
  const {
    lang,
    isRtl,
    toggleLang,
    palette,
    isSignedIn,
    userPhone,
    walletAvailableSar,
    walletEscrowSar,
    fleet,
    unreadNotificationsCount,
  } = useAppState();

  const [query, setQuery] = useState('');
  const [group, setGroup] = useState<ServiceGroup>('ALL');

  const services = useMemo(() => {
    const q = query.trim().toLowerCase();
    return MOSTAJEL_SERVICES.filter((svc) => {
      const groupOk = group === 'ALL' || svc.group === group;
      const queryOk =
        !q ||
        svc.nameAr.includes(q) ||
        svc.nameEn.toLowerCase().includes(q) ||
        svc.descEn.toLowerCase().includes(q);
      return groupOk && queryOk;
    });
  }, [group, query]);

  const textAlign = isRtl ? 'right' : 'left';
  const rowDir = isRtl ? 'row-reverse' : 'row';

  return (
    <SafeAreaView style={[styles.safe, { backgroundColor: palette.background }]} edges={['top']}>
      <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
        {/* Header Bar */}
        <View style={[styles.headerRow, { flexDirection: rowDir }]}>
          <View style={{ flex: 1 }}>
            <Text style={[styles.brand, { color: palette.textPrimary, textAlign }]}>
              {t(lang, strings.appName.ar, strings.appName.en)}
            </Text>
            <Text style={[styles.subtitle, { color: palette.textSecondary, textAlign }]}>
              {t(lang, 'الرياض • المملكة العربية السعودية', 'Riyadh • Saudi Arabia')}
            </Text>
          </View>
          <View style={[styles.headerActions, { flexDirection: rowDir }]}>
            <Pressable
              onPress={onOpenNotifications}
              accessibilityLabel="Notifications"
              style={[styles.iconBtn, { backgroundColor: palette.surface, borderColor: palette.border }]}
            >
              <Ionicons name="notifications-outline" size={20} color={palette.textPrimary} />
              {unreadNotificationsCount > 0 ? (
                <View style={styles.badge}>
                  <Text style={styles.badgeText}>{unreadNotificationsCount}</Text>
                </View>
              ) : null}
            </Pressable>
            <Pressable
              onPress={toggleLang}
              accessibilityLabel="Switch language"
              style={[styles.pillBtn, { backgroundColor: palette.surface, borderColor: palette.border }]}
            >
              <Text style={[styles.pillBtnText, { color: palette.textPrimary }]}>
                {lang === 'ar' ? 'EN' : 'عربي'}
              </Text>
            </Pressable>
            <Pressable
              onPress={onOpenAuth}
              accessibilityLabel="Account and settings"
              style={[styles.iconBtn, { backgroundColor: palette.surface, borderColor: palette.border }]}
            >
              <Ionicons
                name={isSignedIn ? 'shield-checkmark' : 'person-outline'}
                size={20}
                color={isSignedIn ? palette.emerald : palette.textPrimary}
              />
            </Pressable>
          </View>
        </View>

        {/* Flagship Obsidian Hero Card */}
        <LinearGradient
          colors={[palette.navy, palette.navyEnd, palette.emeraldDark]}
          start={{ x: 0, y: 0 }}
          end={{ x: 1, y: 1 }}
          style={styles.heroCard}
        >
          <View style={[styles.heroTopRow, { flexDirection: rowDir }]}>
            <View style={styles.liveBadge}>
              <View style={styles.liveDot} />
              <Text style={styles.liveBadgeText}>
                {t(lang, `${fleet.length} مركبة نشطة الآن`, `${fleet.length} Active Units`)}
              </Text>
            </View>
            {userPhone ? (
              <Text style={styles.heroPhone}>{userPhone}</Text>
            ) : (
              <Pressable onPress={onOpenAuth}>
                <Text style={styles.heroSignIn}>{t(lang, 'دخول / تبديل الدور', 'Sign In / Role')}</Text>
              </Pressable>
            )}
          </View>

          <Text style={[styles.heroTitle, { textAlign }]}>
            {t(lang, 'فزعة فورية وضمان كامل للريال', 'Rapid Dispatch. Full SAR Escrow.')}
          </Text>
          <Text style={[styles.heroDesc, { textAlign }]}>
            {t(lang, strings.tagline.ar, strings.tagline.en)}
          </Text>

          <View style={[styles.heroStatsRow, { flexDirection: rowDir }]}>
            <Pressable onPress={onOpenWallet} style={styles.heroStatBox}>
              <Text style={styles.heroStatLabel}>{t(lang, 'المحفظة', 'Wallet')}</Text>
              <Text style={styles.heroStatValue}>{walletAvailableSar.toFixed(0)} SAR</Text>
            </Pressable>
            <Pressable onPress={onOpenWallet} style={styles.heroStatBox}>
              <Text style={styles.heroStatLabel}>{t(lang, 'الضمان', 'Escrow')}</Text>
              <Text style={styles.heroStatValue}>{walletEscrowSar.toFixed(0)} SAR</Text>
            </Pressable>
          </View>

          <Pressable onPress={onOpenLiveMap} style={[styles.heroCta, { flexDirection: rowDir }]}>
            <Ionicons name="navigate" size={18} color="#FFFFFF" style={styles.softIconShadow} />
            <Text style={styles.heroCtaText}>
              {t(lang, 'افتح خريطة التتبع الحي', 'Open Live Saudi Fleet Map')}
            </Text>
          </Pressable>
        </LinearGradient>

        {/* Search & Group Filters */}
        <View style={[styles.searchBox, { backgroundColor: palette.surface, borderColor: palette.border, flexDirection: rowDir }]}>
          <Ionicons name="search" size={18} color={palette.textSecondary} />
          <TextInput
            value={query}
            onChangeText={setQuery}
            placeholder={t(lang, 'ابحث عن خدمة (سطحة، سباكة، تكييف)...', 'Search service (towing, plumbing, AC)...')}
            placeholderTextColor={palette.textSecondary}
            style={[styles.searchInput, { color: palette.textPrimary, textAlign }]}
          />
        </View>

        <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={styles.groupRow}>
          {SERVICE_GROUPS.map((g) => {
            const active = group === g.code;
            return (
              <Pressable
                key={g.code}
                onPress={() => setGroup(g.code)}
                style={[
                  styles.groupChip,
                  {
                    backgroundColor: active ? palette.emerald : palette.surface,
                    borderColor: active ? palette.emerald : palette.border,
                  },
                ]}
              >
                <Text style={{ color: active ? '#FFFFFF' : palette.textPrimary, fontSize: 12, fontWeight: '700' }}>
                  {t(lang, g.labelAr, g.labelEn)}
                </Text>
              </Pressable>
            );
          })}
        </ScrollView>

        {/* Services Grid */}
        <View style={[styles.grid, { flexDirection: rowDir }]}>
          {services.map((svc) => (
            <Pressable
              key={svc.slug}
              onPress={() => onSelectService(svc)}
              style={({ pressed }) => [
                styles.serviceCard,
                { backgroundColor: palette.surface, borderColor: palette.border, opacity: pressed ? 0.92 : 1 },
              ]}
            >
              <View style={[styles.serviceIconWrap, { backgroundColor: `${svc.accentHex}18` }]}>
                <Ionicons name={svc.icon} size={24} color={svc.accentHex} style={styles.softIconShadow} />
              </View>
              <Text style={[styles.serviceName, { color: palette.textPrimary, textAlign }]}>
                {t(lang, svc.nameAr, svc.nameEn)}
              </Text>
              <Text numberOfLines={2} style={[styles.serviceDesc, { color: palette.textSecondary, textAlign }]}>
                {t(lang, svc.descAr, svc.descEn)}
              </Text>
              <View style={[styles.serviceMetaRow, { flexDirection: rowDir }]}>
                <Text style={[styles.servicePrice, { color: palette.emerald }]}>{svc.basePriceSar} SAR</Text>
                <Text style={[styles.serviceEta, { color: palette.textSecondary }]}>
                  ~{svc.etaMins} {t(lang, 'د', 'm')}
                </Text>
              </View>
            </Pressable>
          ))}
        </View>
      </ScrollView>
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  safe: { flex: 1 },
  content: { padding: 16, paddingBottom: 32, gap: 14 },
  headerRow: { alignItems: 'center', justifyContent: 'space-between', gap: 10 },
  brand: { fontSize: 26, fontWeight: '800', letterSpacing: -0.4 },
  subtitle: { fontSize: 13, marginTop: 2 },
  headerActions: { alignItems: 'center', gap: 8 },
  pillBtn: { minWidth: 48, height: 42, paddingHorizontal: 11, borderRadius: 21, borderWidth: 1, alignItems: 'center', justifyContent: 'center' },
  pillBtnText: { fontSize: 13, fontWeight: '700' },
  iconBtn: { width: 42, height: 42, borderRadius: 21, borderWidth: 1, alignItems: 'center', justifyContent: 'center' },
  badge: { position: 'absolute', top: -2, right: -2, minWidth: 18, height: 18, borderRadius: 9, backgroundColor: '#C81E1E', alignItems: 'center', justifyContent: 'center', paddingHorizontal: 4 },
  badgeText: { color: '#FFFFFF', fontSize: 10, fontWeight: '800' },
  heroCard: { borderRadius: 24, padding: 20, gap: 12, shadowColor: '#063D2C', shadowOffset: { width: 0, height: 10 }, shadowOpacity: 0.22, shadowRadius: 18, elevation: 6 },
  heroTopRow: { alignItems: 'center', justifyContent: 'space-between' },
  liveBadge: { flexDirection: 'row', alignItems: 'center', gap: 6, backgroundColor: 'rgba(16,185,129,0.2)', paddingHorizontal: 10, paddingVertical: 5, borderRadius: 99 },
  liveDot: { width: 8, height: 8, borderRadius: 4, backgroundColor: '#34D399' },
  liveBadgeText: { color: '#D1FAE5', fontSize: 12, fontWeight: '700' },
  heroPhone: { color: '#E2E8F0', fontSize: 12, fontWeight: '600' },
  heroSignIn: { color: '#FDE68A', fontSize: 13, fontWeight: '700' },
  heroTitle: { color: '#FFFFFF', fontSize: 21, fontWeight: '800', marginTop: 2 },
  heroDesc: { color: '#CBD5E1', fontSize: 13, lineHeight: 19 },
  heroStatsRow: { gap: 10 },
  heroStatBox: { flex: 1, backgroundColor: 'rgba(255,255,255,0.1)', borderRadius: 14, paddingVertical: 10, paddingHorizontal: 12 },
  heroStatLabel: { color: '#CBD5E1', fontSize: 11, fontWeight: '600' },
  heroStatValue: { color: '#FFFFFF', fontSize: 17, fontWeight: '800', marginTop: 2 },
  heroCta: { backgroundColor: '#0B8274', height: 48, borderRadius: 14, alignItems: 'center', justifyContent: 'center', gap: 8 },
  heroCtaText: { color: '#FFFFFF', fontSize: 15, fontWeight: '700' },
  searchBox: { height: 46, borderRadius: 14, borderWidth: 1, paddingHorizontal: 14, alignItems: 'center', gap: 8 },
  searchInput: { flex: 1, fontSize: 14 },
  groupRow: { gap: 8 },
  groupChip: { height: 34, paddingHorizontal: 14, borderRadius: 17, borderWidth: 1, alignItems: 'center', justifyContent: 'center' },
  grid: { flexWrap: 'wrap', gap: 12, justifyContent: 'space-between' },
  serviceCard: { width: '48%', borderRadius: 18, borderWidth: 1, padding: 14, gap: 8 },
  serviceIconWrap: { width: 48, height: 48, borderRadius: 14, alignItems: 'center', justifyContent: 'center' },
  serviceName: { fontSize: 15, fontWeight: '800' },
  serviceDesc: { fontSize: 12, lineHeight: 16, minHeight: 32 },
  serviceMetaRow: { alignItems: 'center', justifyContent: 'space-between' },
  servicePrice: { fontSize: 13, fontWeight: '800' },
  serviceEta: { fontSize: 12, fontWeight: '600' },
  softIconShadow: { textShadowColor: 'rgba(0,0,0,0.22)', textShadowOffset: { width: 0, height: 2 }, textShadowRadius: 4 },
});
