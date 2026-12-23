import React, { useState } from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { LinearGradient } from 'expo-linear-gradient';
import { Ionicons } from '@expo/vector-icons';
import { useAppState } from '../context/AppStateContext';
import { t } from '../i18n/translations';

const SLIDES: Array<{
  icon: keyof typeof Ionicons.glyphMap;
  accent: string;
  titleAr: string;
  titleEn: string;
  bodyAr: string;
  bodyEn: string;
}> = [
  {
    icon: 'car-sport',
    accent: '#0A5C43',
    titleAr: 'سطحات وفنيون خلال دقائق',
    titleEn: 'Tow Trucks & Pros in Minutes',
    bodyAr: 'تتبّع مباشر على الخريطة عبر الرياض وجدة والشرقية ومكة والمدينة مع وقت وصول دقيق.',
    bodyEn: 'Live map tracking across Riyadh, Jeddah, Eastern Province, Makkah & Madinah.',
  },
  {
    icon: 'shield-checkmark',
    accent: '#0B8274',
    titleAr: 'محفظة ضمان بالريال السعودي',
    titleEn: 'SAR Escrow Wallet Protection',
    bodyAr: 'اشحن عبر Apple Pay أو مدى. يُحجز المبلغ بأمان ولا يُحوّل إلا بعد اعتمادك وإتمام الخدمة.',
    bodyEn: 'Pay via Apple Pay or Mada. Funds release only after you approve and confirm completion.',
  },
  {
    icon: 'time',
    accent: '#B58320',
    titleAr: 'التزام بالوقت أو تعويض فوري',
    titleEn: 'On-Time SLA or Instant Credit',
    bodyAr: 'توثيق بصور قبل/بعد للسطحة، محادثة داخل الطلب، وتعويض تلقائي 15٪ عند التأخير.',
    bodyEn: 'Before/after towing photo proof, in-order chat, and 15% auto SLA credit if delayed.',
  },
];

export const OnboardingScreen: React.FC = () => {
  const { lang, toggleLang, completeOnboarding, palette } = useAppState();
  const [index, setIndex] = useState(0);
  const slide = SLIDES[index];
  const isLast = index === SLIDES.length - 1;

  return (
    <SafeAreaView style={[styles.safe, { backgroundColor: palette.background }]}>
      <View style={styles.topRow}>
        <Pressable
          onPress={toggleLang}
          style={[styles.topPill, { backgroundColor: palette.surface, borderColor: palette.border }]}
        >
          <Text style={[styles.topPillText, { color: palette.textPrimary }]}>
            {lang === 'ar' ? 'EN' : 'عربي'}
          </Text>
        </Pressable>
        <Pressable onPress={() => void completeOnboarding()} style={styles.skipBtn}>
          <Text style={[styles.skipText, { color: palette.textSecondary }]}>
            {t(lang, 'تخطي', 'Skip')}
          </Text>
        </Pressable>
      </View>

      <View style={styles.body}>
        <LinearGradient
          colors={[slide.accent, palette.navy]}
          start={{ x: 0, y: 0 }}
          end={{ x: 1, y: 1 }}
          style={styles.heroBadge}
        >
          <Ionicons name={slide.icon} size={64} color="#FFFFFF" />
        </LinearGradient>

        <Text style={[styles.title, { color: palette.textPrimary }]}>
          {t(lang, slide.titleAr, slide.titleEn)}
        </Text>
        <Text style={[styles.desc, { color: palette.textSecondary }]}>
          {t(lang, slide.bodyAr, slide.bodyEn)}
        </Text>

        <View style={styles.dots}>
          {SLIDES.map((_, i) => (
            <View
              key={i}
              style={[
                styles.dot,
                {
                  width: i === index ? 28 : 8,
                  backgroundColor: i === index ? slide.accent : palette.border,
                },
              ]}
            />
          ))}
        </View>
      </View>

      <View style={styles.footer}>
        <Pressable
          onPress={() => {
            if (isLast) void completeOnboarding();
            else setIndex((prev) => prev + 1);
          }}
          style={[styles.cta, { backgroundColor: slide.accent }]}
        >
          <Text style={styles.ctaText}>
            {isLast ? t(lang, 'ابدأ الآن', 'Get Started') : t(lang, 'التالي', 'Next')}
          </Text>
          <Ionicons name="arrow-forward" size={18} color="#FFFFFF" />
        </Pressable>
      </View>
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  safe: { flex: 1, paddingHorizontal: 24, justifyContent: 'space-between' },
  topRow: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', paddingTop: 12 },
  topPill: { height: 38, paddingHorizontal: 14, borderRadius: 19, borderWidth: 1, justifyContent: 'center' },
  topPillText: { fontSize: 13, fontWeight: '700' },
  skipBtn: { height: 44, paddingHorizontal: 8, justifyContent: 'center' },
  skipText: { fontSize: 14, fontWeight: '700' },
  body: { alignItems: 'center', gap: 18, paddingHorizontal: 8 },
  heroBadge: {
    width: 148,
    height: 148,
    borderRadius: 42,
    alignItems: 'center',
    justifyContent: 'center',
    shadowColor: '#063D2C',
    shadowOffset: { width: 0, height: 14 },
    shadowOpacity: 0.25,
    shadowRadius: 20,
    marginBottom: 8,
  },
  title: { fontSize: 26, fontWeight: '800', textAlign: 'center', lineHeight: 34 },
  desc: { fontSize: 15, textAlign: 'center', lineHeight: 23, maxWidth: 320 },
  dots: { flexDirection: 'row', gap: 8, marginTop: 8 },
  dot: { height: 8, borderRadius: 4 },
  footer: { paddingBottom: 24 },
  cta: {
    height: 54,
    borderRadius: 16,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 8,
  },
  ctaText: { color: '#FFFFFF', fontSize: 16, fontWeight: '800' },
});
