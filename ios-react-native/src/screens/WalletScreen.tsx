import React, { useState } from 'react';
import {
  Alert,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { LinearGradient } from 'expo-linear-gradient';
import { Ionicons } from '@expo/vector-icons';
import * as Haptics from 'expo-haptics';
import { useAppState } from '../context/AppStateContext';
import { formatMaskedLast4, isMadaCardNumber, passesLuhnCheck } from '../domain/madaValidator';
import { strings, t } from '../i18n/translations';

const TOP_UP_PRESETS = [100, 250, 500, 1000];

export const WalletScreen: React.FC = () => {
  const {
    lang,
    isRtl,
    palette,
    walletAvailableSar,
    walletEscrowSar,
    ledger,
    topUpWallet,
  } = useAppState();
  const [amountSar, setAmountSar] = useState<number>(250);
  const [cardNumber, setCardNumber] = useState('');

  const cleanedDigits = cardNumber.replace(/\D/g, '');
  const isMada = isMadaCardNumber(cleanedDigits);
  const isLuhnValid = passesLuhnCheck(cleanedDigits);

  const rowDir = isRtl ? 'row-reverse' : 'row';
  const textAlign = isRtl ? 'right' : 'left';

  const handleApplePay = () => {
    void Haptics.notificationAsync(Haptics.NotificationFeedbackType.Success);
    topUpWallet(amountSar, 'APPLE_PAY');
    Alert.alert(
      t(lang, 'تم الشحن عبر Apple Pay', 'Apple Pay Top-Up Complete'),
      t(
        lang,
        `تمت إضافة ${amountSar} ر.س إلى محفظتك (وضع تجربة).`,
        `${amountSar} SAR added to your wallet (sandbox mode).`,
      ),
    );
  };

  const handleMadaTopUp = () => {
    if (!isMada || !isLuhnValid) {
      Alert.alert(
        t(lang, 'تحقق من بطاقة مدى', 'Check Mada Card'),
        t(lang, strings.wallet.invalidCard.ar, strings.wallet.invalidCard.en),
      );
      return;
    }
    const masked = formatMaskedLast4(cleanedDigits);
    // Immediately clear raw card input so PAN is never retained in state or storage.
    setCardNumber('');
    void Haptics.notificationAsync(Haptics.NotificationFeedbackType.Success);
    topUpWallet(amountSar, 'MADA', masked);
    Alert.alert(
      t(lang, 'تم الشحن عبر مدى', 'Mada Top-Up Complete'),
      t(lang, `تمت إضافة ${amountSar} ر.س بنجاح.`, `${amountSar} SAR added successfully.`),
    );
  };

  return (
    <SafeAreaView style={[styles.safe, { backgroundColor: palette.background }]} edges={['top']}>
      <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
        <Text style={[styles.title, { color: palette.textPrimary, textAlign }]}>
          {t(lang, strings.wallet.title.ar, strings.wallet.title.en)}
        </Text>

        {/* Escrow Card */}
        <LinearGradient
          colors={[palette.emeraldDark, palette.emerald, palette.teal]}
          start={{ x: 0, y: 0 }}
          end={{ x: 1, y: 1 }}
          style={styles.walletCard}
        >
          <View style={[styles.cardTop, { flexDirection: rowDir }]}>
            <View>
              <Text style={styles.balanceLabel}>
                {t(lang, strings.wallet.available.ar, strings.wallet.available.en)}
              </Text>
              <Text style={styles.balanceValue}>{walletAvailableSar.toFixed(2)} SAR</Text>
            </View>
            <Ionicons name="shield-checkmark" size={32} color="#D1FAE5" />
          </View>
          <View style={[styles.escrowStrip, { flexDirection: rowDir }]}>
            <Text style={styles.escrowLabel}>
              {t(lang, strings.wallet.heldInEscrow.ar, strings.wallet.heldInEscrow.en)}
            </Text>
            <Text style={styles.escrowValue}>{walletEscrowSar.toFixed(2)} SAR</Text>
          </View>
        </LinearGradient>

        {/* Top-up Preset Selector */}
        <View style={[styles.presetRow, { flexDirection: rowDir }]}>
          {TOP_UP_PRESETS.map((amt) => {
            const active = amountSar === amt;
            return (
              <Pressable
                key={amt}
                onPress={() => setAmountSar(amt)}
                style={[
                  styles.presetBtn,
                  {
                    backgroundColor: active ? palette.navy : palette.surface,
                    borderColor: active ? palette.navy : palette.border,
                  },
                ]}
              >
                <Text style={[styles.presetText, { color: active ? '#FFFFFF' : palette.textPrimary }]}>
                  {amt}
                </Text>
              </Pressable>
            );
          })}
        </View>

        {/* Apple Pay Button */}
        <Pressable onPress={handleApplePay} style={styles.applePayBtn}>
          <Ionicons name="logo-apple" size={20} color="#FFFFFF" />
          <Text style={styles.applePayText}>
            {t(lang, strings.wallet.topUpApplePay.ar, strings.wallet.topUpApplePay.en)} ({amountSar} SAR)
          </Text>
        </Pressable>

        {/* Mada Card Validator Form */}
        <View
          style={[styles.madaBox, { backgroundColor: palette.surface, borderColor: palette.border }]}
        >
          <Text style={[styles.madaTitle, { color: palette.textPrimary, textAlign }]}>
            {t(lang, strings.wallet.topUpMada.ar, strings.wallet.topUpMada.en)}
          </Text>
          <TextInput
            value={cardNumber}
            onChangeText={setCardNumber}
            keyboardType="number-pad"
            maxLength={19}
            placeholder={t(lang, strings.wallet.cardPlaceholder.ar, strings.wallet.cardPlaceholder.en)}
            placeholderTextColor={palette.textSecondary}
            style={[
              styles.input,
              {
                color: palette.textPrimary,
                borderColor:
                  cleanedDigits.length >= 6
                    ? isMada && isLuhnValid
                      ? palette.emerald
                      : palette.danger
                    : palette.border,
                textAlign: 'left',
              },
            ]}
          />
          {cleanedDigits.length >= 6 ? (
            <Text
              style={[
                styles.validationMsg,
                { color: isMada && isLuhnValid ? palette.emerald : palette.danger, textAlign },
              ]}
            >
              {isMada && isLuhnValid
                ? t(lang, strings.wallet.validMada.ar, strings.wallet.validMada.en)
                : t(lang, strings.wallet.invalidCard.ar, strings.wallet.invalidCard.en)}
            </Text>
          ) : null}
          <Pressable
            onPress={handleMadaTopUp}
            style={[styles.madaBtn, { backgroundColor: palette.emerald }]}
          >
            <Text style={styles.madaBtnText}>
              {t(lang, `ادفع ${amountSar} ر.س بمدى`, `Pay ${amountSar} SAR via Mada`)}
            </Text>
          </Pressable>
          <Text style={[styles.sandboxNote, { color: palette.textSecondary, textAlign }]}>
            {t(lang, strings.wallet.sandboxPaymentNote.ar, strings.wallet.sandboxPaymentNote.en)}
          </Text>
        </View>

        {/* Ledger */}
        <Text style={[styles.sectionTitle, { color: palette.textPrimary, textAlign }]}>
          {t(lang, 'سجل العمليات', 'Transaction Ledger')}
        </Text>
        {ledger.map((item) => (
          <View
            key={item.id}
            style={[styles.ledgerRow, { backgroundColor: palette.surface, borderColor: palette.border, flexDirection: rowDir }]}
          >
            <View style={{ flex: 1 }}>
              <Text style={[styles.ledgerTitle, { color: palette.textPrimary, textAlign }]}>
                {t(lang, item.titleAr, item.titleEn)}
              </Text>
              <Text style={[styles.ledgerSub, { color: palette.textSecondary, textAlign }]}>
                {item.method}
              </Text>
            </View>
            <Text
              style={[
                styles.ledgerAmount,
                { color: item.amountSar >= 0 ? palette.emerald : palette.textPrimary },
              ]}
            >
              {item.amountSar >= 0 ? `+${item.amountSar}` : item.amountSar} SAR
            </Text>
          </View>
        ))}
      </ScrollView>
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  safe: { flex: 1 },
  content: { padding: 16, gap: 14, paddingBottom: 32 },
  title: { fontSize: 22, fontWeight: '800' },
  walletCard: {
    borderRadius: 22,
    padding: 20,
    gap: 16,
  },
  cardTop: { alignItems: 'center', justifyContent: 'space-between' },
  balanceLabel: { color: '#D1FAE5', fontSize: 13, fontWeight: '600' },
  balanceValue: { color: '#FFFFFF', fontSize: 30, fontWeight: '800', marginTop: 2 },
  escrowStrip: {
    backgroundColor: 'rgba(255,255,255,0.14)',
    borderRadius: 12,
    paddingHorizontal: 14,
    paddingVertical: 10,
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  escrowLabel: { color: '#E2E8F0', fontSize: 13, fontWeight: '600' },
  escrowValue: { color: '#FDE68A', fontSize: 15, fontWeight: '800' },
  presetRow: { gap: 8 },
  presetBtn: {
    flex: 1,
    height: 42,
    borderRadius: 12,
    borderWidth: 1,
    alignItems: 'center',
    justifyContent: 'center',
  },
  presetText: { fontSize: 14, fontWeight: '800' },
  applePayBtn: {
    height: 50,
    borderRadius: 14,
    backgroundColor: '#000000',
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 8,
  },
  applePayText: { color: '#FFFFFF', fontSize: 15, fontWeight: '700' },
  madaBox: {
    borderRadius: 18,
    borderWidth: 1,
    padding: 16,
    gap: 10,
  },
  madaTitle: { fontSize: 15, fontWeight: '800' },
  input: {
    height: 48,
    borderWidth: 1.5,
    borderRadius: 12,
    paddingHorizontal: 14,
    fontSize: 15,
    fontWeight: '600',
  },
  validationMsg: { fontSize: 12, fontWeight: '700' },
  madaBtn: {
    height: 46,
    borderRadius: 12,
    alignItems: 'center',
    justifyContent: 'center',
  },
  madaBtnText: { color: '#FFFFFF', fontSize: 14, fontWeight: '800' },
  sandboxNote: { fontSize: 11, lineHeight: 16 },
  sectionTitle: { fontSize: 17, fontWeight: '800', marginTop: 4 },
  ledgerRow: {
    borderRadius: 14,
    borderWidth: 1,
    padding: 14,
    alignItems: 'center',
    gap: 12,
  },
  ledgerTitle: { fontSize: 14, fontWeight: '700' },
  ledgerSub: { fontSize: 11, marginTop: 2 },
  ledgerAmount: { fontSize: 15, fontWeight: '800' },
});
