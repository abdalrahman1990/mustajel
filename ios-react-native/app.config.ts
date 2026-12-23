import type { ExpoConfig, ConfigContext } from 'expo/config';

const applePayMerchantId = process.env.EXPO_PUBLIC_APPLE_PAY_MERCHANT_ID || 'merchant.sa.mostajel.pay';
const googleMapsIosApiKey = process.env.GOOGLE_MAPS_IOS_API_KEY || '';
const apiBaseUrl = process.env.EXPO_PUBLIC_API_BASE_URL || 'OFFLINE_SANDBOX';
const moyasarPublishableKey = process.env.EXPO_PUBLIC_MOYASAR_PUBLISHABLE_KEY || 'SANDBOX_MADA_GATEWAY_KEY';

export default ({ config }: ConfigContext): ExpoConfig => ({
  ...config,
  name: 'مستعجل',
  slug: 'mostajel-ios',
  version: '1.0.0',
  orientation: 'portrait',
  userInterfaceStyle: 'automatic',
  newArchEnabled: true,
  scheme: 'mostajel',
  ios: {
    supportsTablet: true,
    bundleIdentifier: 'sa.mostajel.ios',
    buildNumber: '1',
    config: googleMapsIosApiKey ? { googleMapsApiKey: googleMapsIosApiKey } : undefined,
    entitlements: {
      'com.apple.developer.in-app-payments': [applePayMerchantId],
    },
    infoPlist: {
      CFBundleDisplayName: 'مستعجل',
      CFBundleDevelopmentRegion: 'ar',
      CFBundleLocalizations: ['ar', 'en'],
      NSLocationWhenInUseUsageDescription:
        'يستخدم مستعجل موقعك لعرض أقرب السطحات وفنيي الصيانة وتتبع وصولهم في السعودية.',
      NSFaceIDUsageDescription:
        'يستخدم مستعجل Face ID لحماية محفظة الضمان بالريال السعودي.',
      ITSAppUsesNonExemptEncryption: false,
    },
  },
  android: {
    package: 'sa.mostajel.rn',
    permissions: ['ACCESS_COARSE_LOCATION', 'ACCESS_FINE_LOCATION'],
  },
  plugins: [
    [
      'expo-location',
      {
        locationWhenInUsePermission:
          'Allow Mosta’jel to show nearby tow trucks and maintenance technicians in Saudi Arabia.',
      },
    ],
    'expo-secure-store',
  ],
  extra: {
    apiBaseUrl,
    applePayMerchantId,
    moyasarPublishableKey,
  },
});
