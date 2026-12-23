# Mosta'jel (مستعجل) — React Native (Expo) iOS App

A standalone React Native + Expo + TypeScript mobile app inside `ios-react-native/` designed for **iOS first** (and also runnable on Android). It keeps the existing native Android Kotlin + Compose project (`app/` and `:shared`) completely untouched.

## What's Included (Full Feature Parity with Android)
- **First-Install Onboarding (`OnboardingScreen`)**: 3-step intro with language switch, Skip, and persisted completion.
- **Account Portal & Settings (`AuthModalScreen`)**: Saudi `+966` OTP login (3/10min rate limit + lockout), **Client Registration**, **Provider Registration**, **Customer ↔ Provider Role Switch**, and **Auto/Light/Dark Theme Selector**.
- **Customer Home (`HomeScreen`)**: Hero escrow summary card, service search bar, category group chips (`All`, `Roadside`, `Emergency`, `Home Care`), unread notifications bell, and 2-column instant services.
- **Booking & Checkout (`OrderConfirmModalScreen`)**: Pickup & towing drop-off address, dynamic distance towing range (`calculateTowingRangeSar`), scheduling slot picker, **15% Saudi VAT breakdown**, and wallet-apply split toggle.
- **Live Saudi Fleet Tracker (`LiveFleetScreen`)**: `react-native-maps` (native **Apple MapKit** on iOS, or **Google Maps** when keyed), city hubs (`All KSA`, `Riyadh`, `Jeddah`, `Dammam & Khobar`, `Makkah`, `Madinah`), category filters, polyline trails, and live dispatch.
- **Orders (`OrdersScreen`)**: Itemized quote + 15% VAT, Approve/Reject Quote, Towing Before/After photo gates, **Dispute & 15% SLA Credit** escrow freeze, **In-Order Chat**, and **5-Star Post-Completion Rating**.
- **SAR Escrow Wallet (`WalletScreen`)**: Available + Escrow balances, preset top-ups, Apple Pay button (sandbox ready for PassKit/Moyasar), **Saudi Mada BIN + Luhn** validator (zero raw PAN stored), and transaction ledger.
- **Full Provider Mode (`ProviderRadarScreen`, `ProviderJobsScreen`, `ProviderEarningsScreen`)**: Online/Offline toggle, incoming job radar with Accept/Decline & SLA timers, **Quote Builder** (+15% VAT auto), towing photo proof, chat, and daily/weekly SAR earnings & verification status.
- **Notifications (`NotificationsModalScreen`) & Chat (`OrderChatModalScreen`)**: Categorized alerts with mark-all-read and per-order messaging with quick Saudi replies.
- **Backend API Client (`src/api/mostajelApi.ts`)**: Mirrors `MostajelApiService.kt` endpoints (`auth/*`, `services`, `orders/*/rating`, `dispatch/active-providers`, `payments/authorize`, `escrow/*`) with `X-Client-Platform: ios`.

## Run on an iPhone (Fastest — No Mac Needed)
1. Copy env defaults:
   ```bash
   cd ios-react-native
   cp .env.example .env
   npm install
   ```
2. Start Expo:
   ```bash
   npx expo start
   ```
3. Scan the QR code with **Expo Go** on your iPhone.

## Build an iOS `.ipa` or Simulator Build (EAS Cloud Build)
You can build for iOS from Linux, Windows, or Mac using Expo's cloud builders:
```bash
npm install -g eas-cli
eas login
eas build --platform ios --profile preview-simulator   # iOS Simulator
eas build --platform ios --profile production          # TestFlight / App Store
```

## Build Locally on a Mac with Xcode
```bash
npx expo prebuild --platform ios
npx expo run:ios
```

## Connect Live Production Services
Edit `.env` (never commit live secret keys):
- `EXPO_PUBLIC_API_BASE_URL` — Your deployed Laravel/Rust API (`https://api.mostajel.sa/api/v1/`).
- `EXPO_PUBLIC_MOYASAR_PUBLISHABLE_KEY` — Publishable key for Mada & Apple Pay tokenization.
- `EXPO_PUBLIC_APPLE_PAY_MERCHANT_ID` — Must match your Apple Developer Merchant ID entitlement.
- `GOOGLE_MAPS_IOS_API_KEY` — Optional; omit to use native Apple MapKit.

## Run Domain Unit Tests
```bash
npm test
```
