import React, { useState } from 'react';
import { Pressable, ScrollView, StyleSheet, Text, TextInput, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import { useAppState } from '../context/AppStateContext';
import { mostajelApi } from '../api/mostajelApi';
import { normalizeSaudiPhone } from '../domain/otpRateLimiter';
import { SaudiCityCode, SAUDI_CITY_HUBS } from '../domain/liveSaudiFleet';
import { MOSTAJEL_SERVICES } from '../domain/servicesCatalog';
import { strings, t } from '../i18n/translations';

type AuthTab = 'OTP' | 'CLIENT' | 'PROVIDER';

interface Props {
  onClose: () => void;
}

export const AuthModalScreen: React.FC<Props> = ({ onClose }) => {
  const {
    lang,
    isRtl,
    palette,
    role,
    setRole,
    themeMode,
    setThemeMode,
    isSignedIn,
    userPhone,
    signOut,
    otpLimiter,
    completeSignIn,
    registerClientAccount,
    registerProviderAccount,
  } = useAppState();

  const [tab, setTab] = useState<AuthTab>('OTP');
  const [phone, setPhone] = useState('');
  const [otpCode, setOtpCode] = useState('');
  const [otpSent, setOtpSent] = useState(false);
  const [previewOtp, setPreviewOtp] = useState<string | null>(null);
  const [fullName, setFullName] = useState('');
  const [city, setCity] = useState<Exclude<SaudiCityCode, 'ALL'>>('RIYADH');
  const [district, setDistrict] = useState('');
  const [serviceSlug, setServiceSlug] = useState('towing');
  const [plate, setPlate] = useState('');
  const [feedback, setFeedback] = useState<string | null>(null);

  const rowDir = isRtl ? 'row-reverse' : 'row';
  const textAlign = isRtl ? 'right' : 'left';
  const cities = SAUDI_CITY_HUBS.filter((h) => h.code !== 'ALL');

  const handleSendOtp = () => {
    const res = otpLimiter.requestOtp(phone);
    if (res.type === 'invalid_phone') {
      setFeedback(t(lang, res.reasonAr, res.reasonEn));
      return;
    }
    if (res.type === 'rate_limited') {
      setFeedback(t(lang, `حاول بعد ${res.retryAfterSeconds} ثانية.`, `Retry in ${res.retryAfterSeconds}s.`));
      return;
    }
    setOtpSent(true);
    setPreviewOtp(res.devPreviewCode);
    setFeedback(t(lang, `تم إرسال الرمز إلى ${res.phoneE164}`, `Code sent to ${res.phoneE164}`));
    void mostajelApi.requestOtp(res.phoneE164);
  };

  const handleVerifyOtp = async () => {
    const res = otpLimiter.verifyOtp(phone, otpCode);
    if (res.type === 'verified') {
      const remote = await mostajelApi.verifyOtp(res.phoneE164, otpCode);
      await completeSignIn(res.phoneE164, remote?.token);
      onClose();
      return;
    }
    if (res.type === 'locked') {
      setFeedback(t(lang, `تم القفل مؤقتاً (${res.retryAfterSeconds}ث).`, `Locked (${res.retryAfterSeconds}s).`));
      return;
    }
    if (res.type === 'failed') {
      setFeedback(
        res.expired
          ? t(lang, 'انتهت صلاحية الرمز.', 'Code expired.')
          : t(lang, `رمز خاطئ — المتبقي ${res.attemptsLeft}`, `Invalid — ${res.attemptsLeft} left`),
      );
    }
  };

  const handleRegisterClient = async () => {
    const e164 = normalizeSaudiPhone(phone);
    if (!fullName.trim() || !e164) {
      setFeedback(t(lang, 'يرجى إدخال الاسم ورقم جوال سعودي صحيح.', 'Enter name and valid Saudi phone.'));
      return;
    }
    await registerClientAccount({
      fullName: fullName.trim(),
      phone: e164,
      city,
      district: district.trim() || 'حي العليا',
    });
    onClose();
  };

  const handleRegisterProvider = async () => {
    const e164 = normalizeSaudiPhone(phone);
    if (!fullName.trim() || !e164 || !plate.trim()) {
      setFeedback(t(lang, 'يرجى تعبئة الاسم والجوال ورقم اللوحة/الترخيص.', 'Enter name, phone, and plate/license.'));
      return;
    }
    await registerProviderAccount({
      fullName: fullName.trim(),
      phone: e164,
      cityHub: city,
      serviceSlug,
      plateOrLicense: plate.trim(),
    });
    onClose();
  };

  return (
    <SafeAreaView style={[styles.safe, { backgroundColor: palette.background }]}>
      <ScrollView contentContainerStyle={styles.container}>
        <View style={[styles.headerRow, { flexDirection: rowDir }]}>
          <Text style={[styles.headerTitle, { color: palette.textPrimary }]}>
            {t(lang, 'الحساب والإعدادات', 'Account & Settings')}
          </Text>
          <Pressable onPress={onClose} style={styles.closeBtn} accessibilityLabel="Close">
            <Ionicons name="close" size={26} color={palette.textPrimary} />
          </Pressable>
        </View>

        {/* Role & Theme Quick Controls */}
        <View style={[styles.card, { backgroundColor: palette.surface, borderColor: palette.border }]}>
          <Text style={[styles.cardLabel, { color: palette.textSecondary, textAlign }]}>
            {t(lang, 'وضع التطبيق', 'App Role Mode')}
          </Text>
          <View style={[styles.segRow, { flexDirection: rowDir }]}>
            {(['CUSTOMER', 'PROVIDER'] as const).map((r) => (
              <Pressable
                key={r}
                onPress={() => setRole(r)}
                style={[styles.segBtn, { backgroundColor: role === r ? palette.emerald : palette.surfaceSoft }]}
              >
                <Text style={[styles.segText, { color: role === r ? '#FFFFFF' : palette.textPrimary }]}>
                  {r === 'CUSTOMER' ? t(lang, 'عميل', 'Customer') : t(lang, 'مزود خدمة', 'Provider')}
                </Text>
              </Pressable>
            ))}
          </View>
          <Text style={[styles.cardLabel, { color: palette.textSecondary, textAlign, marginTop: 8 }]}>
            {t(lang, 'المظهر', 'Appearance')}
          </Text>
          <View style={[styles.segRow, { flexDirection: rowDir }]}>
            {(['SYSTEM', 'LIGHT', 'DARK'] as const).map((m) => (
              <Pressable
                key={m}
                onPress={() => setThemeMode(m)}
                style={[styles.segBtn, { backgroundColor: themeMode === m ? palette.navy : palette.surfaceSoft }]}
              >
                <Text style={[styles.segText, { color: themeMode === m ? '#FFFFFF' : palette.textPrimary }]}>
                  {m === 'SYSTEM' ? t(lang, 'تلقائي', 'Auto') : m === 'LIGHT' ? t(lang, 'فاتح', 'Light') : t(lang, 'داكن', 'Dark')}
                </Text>
              </Pressable>
            ))}
          </View>
          {isSignedIn ? (
            <Pressable onPress={() => void signOut()} style={[styles.signOutBtn, { borderColor: palette.danger }]}>
              <Text style={[styles.signOutText, { color: palette.danger }]}>
                {t(lang, `تسجيل الخروج (${userPhone})`, `Sign Out (${userPhone})`)}
              </Text>
            </Pressable>
          ) : null}
        </View>

        {/* Auth Portal Tabs */}
        <View style={[styles.segRow, { flexDirection: rowDir }]}>
          {([
            ['OTP', t(lang, 'دخول OTP', 'OTP Login')],
            ['CLIENT', t(lang, 'تسجيل عميل', 'Client')],
            ['PROVIDER', t(lang, 'تسجيل مزود', 'Provider')],
          ] as Array<[AuthTab, string]>).map(([key, label]) => (
            <Pressable
              key={key}
              onPress={() => { setTab(key); setFeedback(null); }}
              style={[
                styles.tabBtn,
                {
                  backgroundColor: tab === key ? palette.emerald : palette.surface,
                  borderColor: tab === key ? palette.emerald : palette.border,
                },
              ]}
            >
              <Text style={[styles.segText, { color: tab === key ? '#FFFFFF' : palette.textPrimary }]}>
                {label}
              </Text>
            </Pressable>
          ))}
        </View>

        <View style={[styles.card, { backgroundColor: palette.surface, borderColor: palette.border }]}>
          {tab === 'OTP' ? (
            <>
              <Text style={[styles.hint, { color: palette.textSecondary, textAlign }]}>
                {t(lang, strings.auth.sandboxHint.ar, strings.auth.sandboxHint.en)}
              </Text>
              <TextInput
                value={phone}
                onChangeText={setPhone}
                keyboardType="phone-pad"
                placeholder="05X XXX XXXX"
                placeholderTextColor={palette.textSecondary}
                style={[styles.input, { color: palette.textPrimary, borderColor: palette.border }]}
              />
              {!otpSent ? (
                <Pressable onPress={handleSendOtp} style={[styles.primaryBtn, { backgroundColor: palette.emerald }]}>
                  <Text style={styles.primaryBtnText}>{t(lang, strings.auth.sendOtp.ar, strings.auth.sendOtp.en)}</Text>
                </Pressable>
              ) : (
                <>
                  {previewOtp ? (
                    <Text style={[styles.previewText, { color: palette.gold }]}>
                      {t(lang, `رمز التجربة: ${previewOtp}`, `Preview OTP: ${previewOtp}`)}
                    </Text>
                  ) : null}
                  <TextInput
                    value={otpCode}
                    onChangeText={setOtpCode}
                    keyboardType="number-pad"
                    maxLength={6}
                    placeholder="482910"
                    placeholderTextColor={palette.textSecondary}
                    style={[styles.input, { color: palette.textPrimary, borderColor: palette.border, textAlign: 'center', letterSpacing: 6 }]}
                  />
                  <Pressable onPress={() => void handleVerifyOtp()} style={[styles.primaryBtn, { backgroundColor: palette.emerald }]}>
                    <Text style={styles.primaryBtnText}>{t(lang, strings.auth.verifyOtp.ar, strings.auth.verifyOtp.en)}</Text>
                  </Pressable>
                </>
              )}
            </>
          ) : (
            <>
              <TextInput
                value={fullName}
                onChangeText={setFullName}
                placeholder={t(lang, 'الاسم الكامل', 'Full Name')}
                placeholderTextColor={palette.textSecondary}
                style={[styles.input, { color: palette.textPrimary, borderColor: palette.border, textAlign }]}
              />
              <TextInput
                value={phone}
                onChangeText={setPhone}
                keyboardType="phone-pad"
                placeholder="05X XXX XXXX"
                placeholderTextColor={palette.textSecondary}
                style={[styles.input, { color: palette.textPrimary, borderColor: palette.border }]}
              />
              <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={{ gap: 8 }}>
                {cities.map((h) => (
                  <Pressable
                    key={h.code}
                    onPress={() => setCity(h.code as Exclude<SaudiCityCode, 'ALL'>)}
                    style={[styles.cityChip, { backgroundColor: city === h.code ? palette.navy : palette.surfaceSoft }]}
                  >
                    <Text style={{ color: city === h.code ? '#FFFFFF' : palette.textPrimary, fontSize: 12, fontWeight: '700' }}>
                      {t(lang, h.labelAr, h.labelEn)}
                    </Text>
                  </Pressable>
                ))}
              </ScrollView>
              {tab === 'CLIENT' ? (
                <>
                  <TextInput
                    value={district}
                    onChangeText={setDistrict}
                    placeholder={t(lang, 'الحي (مثال: حي العليا)', 'District (e.g. Al Olaya)')}
                    placeholderTextColor={palette.textSecondary}
                    style={[styles.input, { color: palette.textPrimary, borderColor: palette.border, textAlign }]}
                  />
                  <Pressable onPress={() => void handleRegisterClient()} style={[styles.primaryBtn, { backgroundColor: palette.emerald }]}>
                    <Text style={styles.primaryBtnText}>{t(lang, 'إنشاء حساب عميل', 'Create Client Account')}</Text>
                  </Pressable>
                </>
              ) : (
                <>
                  <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={{ gap: 8 }}>
                    {MOSTAJEL_SERVICES.map((svc) => (
                      <Pressable
                        key={svc.slug}
                        onPress={() => setServiceSlug(svc.slug)}
                        style={[styles.cityChip, { backgroundColor: serviceSlug === svc.slug ? palette.teal : palette.surfaceSoft }]}
                      >
                        <Text style={{ color: serviceSlug === svc.slug ? '#FFFFFF' : palette.textPrimary, fontSize: 12, fontWeight: '700' }}>
                          {t(lang, svc.nameAr, svc.nameEn)}
                        </Text>
                      </Pressable>
                    ))}
                  </ScrollView>
                  <TextInput
                    value={plate}
                    onChangeText={setPlate}
                    placeholder={t(lang, 'رقم اللوحة أو الترخيص', 'Vehicle Plate / License No.')}
                    placeholderTextColor={palette.textSecondary}
                    style={[styles.input, { color: palette.textPrimary, borderColor: palette.border, textAlign }]}
                  />
                  <Pressable onPress={() => void handleRegisterProvider()} style={[styles.primaryBtn, { backgroundColor: palette.teal }]}>
                    <Text style={styles.primaryBtnText}>{t(lang, 'إرسال طلب توثيق المزود', 'Submit Provider Application')}</Text>
                  </Pressable>
                </>
              )}
            </>
          )}
          {feedback ? (
            <Text style={[styles.feedback, { color: palette.gold, textAlign }]}>{feedback}</Text>
          ) : null}
        </View>
      </ScrollView>
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  safe: { flex: 1 },
  container: { padding: 18, gap: 14, paddingBottom: 32 },
  headerRow: { alignItems: 'center', justifyContent: 'space-between' },
  headerTitle: { fontSize: 22, fontWeight: '800' },
  closeBtn: { width: 44, height: 44, alignItems: 'center', justifyContent: 'center' },
  card: { borderRadius: 20, borderWidth: 1, padding: 16, gap: 10 },
  cardLabel: { fontSize: 12, fontWeight: '700' },
  segRow: { gap: 8 },
  segBtn: { flex: 1, height: 40, borderRadius: 12, alignItems: 'center', justifyContent: 'center' },
  tabBtn: { flex: 1, height: 42, borderRadius: 12, borderWidth: 1, alignItems: 'center', justifyContent: 'center' },
  segText: { fontSize: 13, fontWeight: '700' },
  signOutBtn: { marginTop: 6, height: 40, borderRadius: 12, borderWidth: 1, alignItems: 'center', justifyContent: 'center' },
  signOutText: { fontSize: 13, fontWeight: '700' },
  hint: { fontSize: 12, lineHeight: 18 },
  input: { height: 48, borderWidth: 1.4, borderRadius: 12, paddingHorizontal: 14, fontSize: 15, fontWeight: '600' },
  cityChip: { height: 34, paddingHorizontal: 12, borderRadius: 17, alignItems: 'center', justifyContent: 'center' },
  primaryBtn: { height: 48, borderRadius: 12, alignItems: 'center', justifyContent: 'center' },
  primaryBtnText: { color: '#FFFFFF', fontSize: 15, fontWeight: '800' },
  previewText: { fontSize: 13, fontWeight: '800', textAlign: 'center' },
  feedback: { fontSize: 12, fontWeight: '700' },
});
