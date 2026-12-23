import React, { useState } from 'react';
import {
  KeyboardAvoidingView,
  Platform,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import { useAppState } from '../context/AppStateContext';
import { t } from '../i18n/translations';

interface Props {
  orderCode: string;
  onClose: () => void;
}

const QUICK_REPLIES_AR = ['أنا في طريقي إليك', 'وصلت للموقع', 'بانتظارك عند المدخل', 'شكراً لك'];
const QUICK_REPLIES_EN = ['On my way', 'Arrived at location', 'Waiting at entrance', 'Thank you'];

export const OrderChatModalScreen: React.FC<Props> = ({ orderCode, onClose }) => {
  const { lang, isRtl, palette, role, chatMessages, sendChatMessage } = useAppState();
  const [draft, setDraft] = useState('');
  const thread = chatMessages.filter((m) => m.orderCode === orderCode);
  const quickReplies = lang === 'ar' ? QUICK_REPLIES_AR : QUICK_REPLIES_EN;
  const rowDir = isRtl ? 'row-reverse' : 'row';

  const handleSend = (textToSend?: string) => {
    const content = (textToSend ?? draft).trim();
    if (!content) return;
    sendChatMessage(orderCode, content);
    if (!textToSend) setDraft('');
  };

  return (
    <SafeAreaView style={[styles.safe, { backgroundColor: palette.background }]}>
      <KeyboardAvoidingView
        style={{ flex: 1 }}
        behavior={Platform.OS === 'ios' ? 'padding' : undefined}
      >
        <View style={[styles.header, { borderBottomColor: palette.border, flexDirection: rowDir }]}>
          <Text style={[styles.title, { color: palette.textPrimary }]}>
            {t(lang, `محادثة الطلب ${orderCode}`, `Order Chat ${orderCode}`)}
          </Text>
          <Pressable onPress={onClose} style={styles.closeBtn}>
            <Ionicons name="close" size={26} color={palette.textPrimary} />
          </Pressable>
        </View>

        <ScrollView contentContainerStyle={styles.messages}>
          {thread.length === 0 ? (
            <Text style={{ color: palette.textSecondary, textAlign: 'center', marginTop: 40 }}>
              {t(lang, 'ابدأ المحادثة مع الطرف الآخر.', 'Start chatting about this order.')}
            </Text>
          ) : null}
          {thread.map((msg) => {
            const isMine = msg.fromRole === role;
            return (
              <View
                key={msg.id}
                style={[
                  styles.bubble,
                  {
                    alignSelf: isMine ? 'flex-end' : 'flex-start',
                    backgroundColor: isMine ? palette.emerald : palette.surface,
                    borderColor: palette.border,
                    borderWidth: isMine ? 0 : 1,
                  },
                ]}
              >
                <Text style={[styles.sender, { color: isMine ? '#D1FAE5' : palette.textSecondary }]}>
                  {msg.senderName} • {msg.timeLabel}
                </Text>
                <Text style={[styles.body, { color: isMine ? '#FFFFFF' : palette.textPrimary }]}>
                  {msg.text}
                </Text>
              </View>
            );
          })}
        </ScrollView>

        <ScrollView
          horizontal
          showsHorizontalScrollIndicator={false}
          contentContainerStyle={styles.quickRow}
        >
          {quickReplies.map((reply) => (
            <Pressable
              key={reply}
              onPress={() => handleSend(reply)}
              style={[styles.quickChip, { backgroundColor: palette.surface, borderColor: palette.border }]}
            >
              <Text style={[styles.quickText, { color: palette.emerald }]}>{reply}</Text>
            </Pressable>
          ))}
        </ScrollView>

        <View style={[styles.composer, { borderTopColor: palette.border, flexDirection: rowDir }]}>
          <TextInput
            value={draft}
            onChangeText={setDraft}
            placeholder={t(lang, 'اكتب رسالة...', 'Write a message...')}
            placeholderTextColor={palette.textSecondary}
            style={[
              styles.input,
              { backgroundColor: palette.surface, borderColor: palette.border, color: palette.textPrimary, textAlign: isRtl ? 'right' : 'left' },
            ]}
          />
          <Pressable onPress={() => handleSend()} style={[styles.sendBtn, { backgroundColor: palette.emerald }]}>
            <Ionicons name="send" size={18} color="#FFFFFF" />
          </Pressable>
        </View>
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  safe: { flex: 1 },
  header: { paddingHorizontal: 16, paddingVertical: 10, alignItems: 'center', justifyContent: 'space-between', borderBottomWidth: 1 },
  title: { fontSize: 17, fontWeight: '800' },
  closeBtn: { width: 44, height: 44, alignItems: 'center', justifyContent: 'center' },
  messages: { padding: 16, gap: 10, flexGrow: 1 },
  bubble: { maxWidth: '82%', borderRadius: 16, paddingHorizontal: 14, paddingVertical: 10, gap: 4 },
  sender: { fontSize: 11, fontWeight: '600' },
  body: { fontSize: 14, lineHeight: 20 },
  quickRow: { paddingHorizontal: 14, paddingVertical: 8, gap: 8 },
  quickChip: { height: 34, paddingHorizontal: 12, borderRadius: 17, borderWidth: 1, justifyContent: 'center' },
  quickText: { fontSize: 12, fontWeight: '700' },
  composer: { padding: 12, gap: 8, borderTopWidth: 1, alignItems: 'center' },
  input: { flex: 1, height: 44, borderWidth: 1, borderRadius: 22, paddingHorizontal: 16, fontSize: 14 },
  sendBtn: { width: 44, height: 44, borderRadius: 22, alignItems: 'center', justifyContent: 'center' },
});
