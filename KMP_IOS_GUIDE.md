# Mosta'jel (مستعجل) — Kotlin Multiplatform (KMP) iOS Guide

This repository now includes a **`:shared` Kotlin Multiplatform module** that runs pure Kotlin business logic on both **Android (`:app`)** and **iOS (`MostajelShared.framework`)**.

## Module Layout

- **`shared/src/commonMain/kotlin/com/mostajel/shared/`** — 100% platform-agnostic Kotlin (zero `android.*` / `java.*` imports):
  - `domain/SharedGeoMath.kt` — Haversine distance, compass bearing, towing range pricing, ETA estimation
  - `domain/SharedOrderRules.kt` — Order transition gates (price approval & towing before/after photos), SLA late credit, Saudi 15% VAT checkout breakdown
  - `auth/SharedOtpRateLimiter.kt` — Saudi `+966` E.164 normalization, sliding-window OTP limits, brute-force lockout
  - `payments/SharedMadaValidator.kt` — Saudi Mada BIN detection & Luhn card validation
  - `platform/PlatformBridges.kt` — `expect` clock/decimal helpers and native host contracts (`NativeMapBridge`, `NativePaymentBridge`, `NativePushBridge`)
- **`shared/src/jvmMain/`** — Android/JVM `actual` implementations
- **`shared/src/iosMain/`** — iOS `actual` implementations (`Foundation.NSDate`)
- **`shared/src/commonTest/`** — Cross-platform unit tests (`SharedDomainTest.kt`)

## Building the iOS Framework on macOS / Xcode

Android APKs build on Linux here; compiling the iOS binary requires a **Mac with Xcode** (or macOS CI such as Codemagic / GitHub Actions `macos-latest`):

1. Install Xcode Command Line Tools and JDK 17+.
2. Build the static XCFramework for iOS Simulator & Device:
   ```bash
   ./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
   ./gradlew :shared:linkReleaseFrameworkIosArm64
   ```
3. Create an Xcode SwiftUI (or Compose Multiplatform) app target (`iosApp/`) and embed `MostajelShared.framework`.
4. Implement the 3 thin Swift bridges conforming to the shared interfaces:
   - **`NativePaymentBridge`** using **Apple PassKit** (`PKPaymentAuthorizationController`) with Merchant ID `merchant.sa.mostajel.pay`.
   - **`NativeMapBridge`** using **Google Maps iOS SDK** or **Apple MapKit** + `CLLocationManager`.
   - **`NativePushBridge`** using **APNs** + Firebase Cloud Messaging iOS SDK.

## Next Recommended KMP Milestones

1. Replace Retrofit/Moshi with **Ktor Client + `kotlinx.serialization`** inside `:shared` so networking and DTOs are shared across Android and iOS.
2. Move `LiveSaudiFleetEngine` fleet catalog & `AppStrings` bilingual dictionaries into `shared/commonMain`.
3. Add **Compose Multiplatform (`org.jetbrains.compose`)** to share UI screens, keeping only native maps, Apple Pay PassKit, APNs, and photo picking as platform bindings.
