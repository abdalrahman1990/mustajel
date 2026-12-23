import React from 'react';
import { NavigationContainer, DefaultTheme, DarkTheme } from '@react-navigation/native';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { SafeAreaProvider } from 'react-native-safe-area-context';
import { StatusBar } from 'expo-status-bar';
import { Ionicons } from '@expo/vector-icons';
import { AppStateProvider, useAppState } from './src/context/AppStateContext';
import { ServiceItem } from './src/domain/servicesCatalog';
import { OnboardingScreen } from './src/screens/OnboardingScreen';
import { HomeScreen } from './src/screens/HomeScreen';
import { LiveFleetScreen } from './src/screens/LiveFleetScreen';
import { OrdersScreen } from './src/screens/OrdersScreen';
import { WalletScreen } from './src/screens/WalletScreen';
import { ProviderRadarScreen } from './src/screens/ProviderRadarScreen';
import { ProviderJobsScreen } from './src/screens/ProviderJobsScreen';
import { ProviderEarningsScreen } from './src/screens/ProviderEarningsScreen';
import { AuthModalScreen } from './src/screens/AuthModalScreen';
import { OrderConfirmModalScreen } from './src/screens/OrderConfirmModalScreen';
import { OrderChatModalScreen } from './src/screens/OrderChatModalScreen';
import { NotificationsModalScreen } from './src/screens/NotificationsModalScreen';
import { strings, t } from './src/i18n/translations';

type RootStackParamList = {
  MainTabs: undefined;
  AuthModal: undefined;
  NotificationsModal: undefined;
  OrderConfirmModal: { service: ServiceItem };
  OrderChatModal: { orderCode: string };
};

type CustomerTabParamList = {
  Home: undefined;
  LiveMap: undefined;
  Orders: undefined;
  Wallet: undefined;
};

type ProviderTabParamList = {
  Radar: undefined;
  Jobs: undefined;
  Earnings: undefined;
};

const Stack = createNativeStackNavigator<RootStackParamList>();
const CustomerTab = createBottomTabNavigator<CustomerTabParamList>();
const ProviderTab = createBottomTabNavigator<ProviderTabParamList>();

const CustomerTabs: React.FC<{
  onOpenAuth: () => void;
  onOpenNotifications: () => void;
  onSelectService: (svc: ServiceItem) => void;
  onOpenChat: (orderCode: string) => void;
}> = ({ onOpenAuth, onOpenNotifications, onSelectService, onOpenChat }) => {
  const { lang, palette } = useAppState();
  return (
    <CustomerTab.Navigator
      screenOptions={({ route }) => ({
        headerShown: false,
        tabBarActiveTintColor: palette.emerald,
        tabBarInactiveTintColor: palette.textSecondary,
        tabBarStyle: {
          backgroundColor: palette.surface,
          borderTopColor: palette.border,
          height: 82,
          paddingBottom: 24,
          paddingTop: 8,
        },
        tabBarIcon: ({ color, size, focused }) => {
          const iconName: keyof typeof Ionicons.glyphMap =
            route.name === 'Home'
              ? focused ? 'home' : 'home-outline'
              : route.name === 'LiveMap'
                ? focused ? 'map' : 'map-outline'
                : route.name === 'Orders'
                  ? focused ? 'receipt' : 'receipt-outline'
                  : focused ? 'wallet' : 'wallet-outline';
          return <Ionicons name={iconName} size={size} color={color} />;
        },
      })}
    >
      <CustomerTab.Screen name="Home" options={{ title: t(lang, strings.tabs.home.ar, strings.tabs.home.en) }}>
        {({ navigation }) => (
          <HomeScreen
            onOpenLiveMap={() => navigation.navigate('LiveMap')}
            onOpenWallet={() => navigation.navigate('Wallet')}
            onOpenAuth={onOpenAuth}
            onOpenNotifications={onOpenNotifications}
            onSelectService={onSelectService}
          />
        )}
      </CustomerTab.Screen>
      <CustomerTab.Screen name="LiveMap" options={{ title: t(lang, strings.tabs.liveMap.ar, strings.tabs.liveMap.en) }}>
        {({ navigation }) => <LiveFleetScreen onOpenOrders={() => navigation.navigate('Orders')} />}
      </CustomerTab.Screen>
      <CustomerTab.Screen name="Orders" options={{ title: t(lang, strings.tabs.orders.ar, strings.tabs.orders.en) }}>
        {() => <OrdersScreen onOpenChat={onOpenChat} />}
      </CustomerTab.Screen>
      <CustomerTab.Screen name="Wallet" component={WalletScreen} options={{ title: t(lang, strings.tabs.wallet.ar, strings.tabs.wallet.en) }} />
    </CustomerTab.Navigator>
  );
};

const ProviderTabs: React.FC<{
  onOpenAuth: () => void;
  onOpenChat: (orderCode: string) => void;
}> = ({ onOpenAuth, onOpenChat }) => {
  const { lang, palette } = useAppState();
  return (
    <ProviderTab.Navigator
      screenOptions={({ route }) => ({
        headerShown: false,
        tabBarActiveTintColor: palette.emerald,
        tabBarInactiveTintColor: palette.textSecondary,
        tabBarStyle: {
          backgroundColor: palette.surface,
          borderTopColor: palette.border,
          height: 82,
          paddingBottom: 24,
          paddingTop: 8,
        },
        tabBarIcon: ({ color, size, focused }) => {
          const iconName: keyof typeof Ionicons.glyphMap =
            route.name === 'Radar'
              ? focused ? 'radio' : 'radio-outline'
              : route.name === 'Jobs'
                ? focused ? 'briefcase' : 'briefcase-outline'
                : focused ? 'stats-chart' : 'stats-chart-outline';
          return <Ionicons name={iconName} size={size} color={color} />;
        },
      })}
    >
      <ProviderTab.Screen name="Radar" options={{ title: t(lang, 'الرادار', 'Radar') }}>
        {({ navigation }) => (
          <ProviderRadarScreen
            onOpenAuth={onOpenAuth}
            onAcceptedJob={() => navigation.navigate('Jobs')}
          />
        )}
      </ProviderTab.Screen>
      <ProviderTab.Screen name="Jobs" options={{ title: t(lang, 'مهامي', 'Jobs') }}>
        {() => <ProviderJobsScreen onOpenChat={onOpenChat} />}
      </ProviderTab.Screen>
      <ProviderTab.Screen name="Earnings" component={ProviderEarningsScreen} options={{ title: t(lang, 'الأرباح', 'Earnings') }} />
    </ProviderTab.Navigator>
  );
};

const RootNavigator: React.FC = () => {
  const { palette, hasSeenOnboarding, role } = useAppState();
  if (!hasSeenOnboarding) {
    return <OnboardingScreen />;
  }

  const baseTheme = palette.isDark ? DarkTheme : DefaultTheme;
  const navTheme = {
    ...baseTheme,
    colors: {
      ...baseTheme.colors,
      background: palette.background,
      card: palette.surface,
      text: palette.textPrimary,
      border: palette.border,
      primary: palette.emerald,
    },
  };

  return (
    <NavigationContainer theme={navTheme}>
      <StatusBar style={palette.isDark ? 'light' : 'dark'} />
      <Stack.Navigator screenOptions={{ headerShown: false }}>
        <Stack.Screen name="MainTabs">
          {({ navigation }) =>
            role === 'CUSTOMER' ? (
              <CustomerTabs
                onOpenAuth={() => navigation.navigate('AuthModal')}
                onOpenNotifications={() => navigation.navigate('NotificationsModal')}
                onSelectService={(service) => navigation.navigate('OrderConfirmModal', { service })}
                onOpenChat={(orderCode) => navigation.navigate('OrderChatModal', { orderCode })}
              />
            ) : (
              <ProviderTabs
                onOpenAuth={() => navigation.navigate('AuthModal')}
                onOpenChat={(orderCode) => navigation.navigate('OrderChatModal', { orderCode })}
              />
            )
          }
        </Stack.Screen>
        <Stack.Screen name="AuthModal" options={{ presentation: 'modal' }}>
          {({ navigation }) => <AuthModalScreen onClose={() => navigation.goBack()} />}
        </Stack.Screen>
        <Stack.Screen name="NotificationsModal" options={{ presentation: 'modal' }}>
          {({ navigation }) => <NotificationsModalScreen onClose={() => navigation.goBack()} />}
        </Stack.Screen>
        <Stack.Screen name="OrderConfirmModal" options={{ presentation: 'modal' }}>
          {({ route, navigation }) => (
            <OrderConfirmModalScreen
              service={route.params.service}
              onClose={() => navigation.goBack()}
              onBooked={() => navigation.goBack()}
            />
          )}
        </Stack.Screen>
        <Stack.Screen name="OrderChatModal" options={{ presentation: 'modal' }}>
          {({ route, navigation }) => (
            <OrderChatModalScreen
              orderCode={route.params.orderCode}
              onClose={() => navigation.goBack()}
            />
          )}
        </Stack.Screen>
      </Stack.Navigator>
    </NavigationContainer>
  );
};

export default function App() {
  return (
    <SafeAreaProvider>
      <AppStateProvider>
        <RootNavigator />
      </AppStateProvider>
    </SafeAreaProvider>
  );
}
