import React from 'react';
import { Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import { useAppState } from '../context/AppStateContext';
import { t } from '../i18n/translations';

interface Props {
  onClose: () => void;
}

export const NotificationsModalScreen: React.FC<Props> = ({ onClose }) => {
  const { lang, isRtl, palette, notifications, markAllNotificationsRead } = useAppState();
  const rowDir = isRtl ? 'row-reverse' : 'row';
  const textAlign = isRtl ? 'right' : 'left';

  const iconFor = (cat: string): keyof typeof Ionicons.glyphMap =>
    cat === 'ESCROW' ? 'wallet' : cat === 'SLA' ? 'time' : cat === 'PROVIDER' ? 'shield-checkmark' : 'receipt';

  return (
    <SafeAreaView style={[styles.safe, { backgroundColor: palette.background }]}>
      <View style={[styles.header, { borderBottomColor: palette.border, flexDirection: rowDir }]}>
        <Text style={[styles.title, { color: palette.textPrimary }]}>
          {t(lang, 'الإشعارات', 'Notifications')}
        </Text>
        <View style={{ flexDirection: 'row', alignItems: 'center', gap: 6 }}>
          <Pressable onPress={markAllNotificationsRead} style={styles.markBtn}>
            <Text style={{ color: palette.emerald, fontSize: 12, fontWeight: '700' }}>
              {t(lang, 'قراءة الكل', 'Read All')}
            </Text>
          </Pressable>
          <Pressable onPress={onClose} style={styles.closeBtn}>
            <Ionicons name="close" size={26} color={palette.textPrimary} />
          </Pressable>
        </View>
      </View>

      <ScrollView contentContainerStyle={styles.list}>
        {notifications.map((n) => (
          <View
            key={n.id}
            style={[
              styles.card,
              {
                backgroundColor: n.read ? palette.surface : palette.emeraldSoft,
                borderColor: n.read ? palette.border : palette.emerald,
                flexDirection: rowDir,
              },
            ]}
          >
            <View style={[styles.iconWrap, { backgroundColor: palette.surface }]}>
              <Ionicons name={iconFor(n.category)} size={20} color={palette.emerald} />
            </View>
            <View style={{ flex: 1, gap: 4 }}>
              <View style={[styles.rowBetween, { flexDirection: rowDir }]}>
                <Text style={[styles.itemTitle, { color: palette.textPrimary, textAlign }]}>
                  {t(lang, n.titleAr, n.titleEn)}
                </Text>
                <Text style={{ color: palette.textSecondary, fontSize: 11 }}>{n.timeLabel}</Text>
              </View>
              <Text style={[styles.itemBody, { color: palette.textSecondary, textAlign }]}>
                {t(lang, n.bodyAr, n.bodyEn)}
              </Text>
            </View>
          </View>
        ))}
      </ScrollView>
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  safe: { flex: 1 },
  header: { paddingHorizontal: 16, paddingVertical: 10, alignItems: 'center', justifyContent: 'space-between', borderBottomWidth: 1 },
  title: { fontSize: 20, fontWeight: '800' },
  markBtn: { paddingHorizontal: 10, height: 36, justifyContent: 'center' },
  closeBtn: { width: 44, height: 44, alignItems: 'center', justifyContent: 'center' },
  list: { padding: 16, gap: 10 },
  card: { borderRadius: 16, borderWidth: 1, padding: 14, gap: 12, alignItems: 'flex-start' },
  iconWrap: { width: 40, height: 40, borderRadius: 12, alignItems: 'center', justifyContent: 'center' },
  rowBetween: { justifyContent: 'space-between', alignItems: 'center' },
  itemTitle: { fontSize: 14, fontWeight: '800', flex: 1 },
  itemBody: { fontSize: 12, lineHeight: 18 },
});
