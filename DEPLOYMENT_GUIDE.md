# مستعجل (Mosta'jel) — Backend & Play Store Deployment Guide

## 1. Local Offline Mode vs. Live MySQL Backend

By default, the Android app operates end-to-end on the local Room database mirror (`mostajel_local.db`) using the seeded Saudi Arabia catalog, `+966` OTP rate limiter, Haversine/SLA engine, and Admin RBAC audit trail.

To connect the Android app to your live REST API:
1. Provision a **MySQL 8.0+** database and run the DDL migration scripts bundled at (or run `php artisan migrate --force` from `/admin-laravel/`):
   - `app/src/main/assets/mysql/V1__mostajel_mysql_schema.sql` (Core users, OTP challenges, spatial `provider_locations` SRID 4326, services, orders, wallets, disputes, audit logs).
   - `app/src/main/assets/mysql/V2__mostajel_accounts_auth.sql` (`client_profiles`, `auth_sessions`, and `account_authorizations` matrix for Client vs Provider role gating).
   - `app/src/main/assets/mysql/V3__mostajel_regions_spatial_dispatch.sql` (`regions` SRID 4326 spatial boundaries/centers, `provider_regions`, and high-performance composite dispatch indexes; mirrored in `/admin-laravel/database/migrations/` and `/rust-dispatch-service/migrations/`).
2. Deploy the included **Laravel 11 + Rust Axum** backend & operations stack:
   - **Rust Geospatial Dispatch Engine (`/rust-dispatch-service/`)**: Axum + SQLx (`SRID 4326` spatial queries, Haversine nearest-provider matching, 60s progressive wave dispatch, and live KSA demand heatmap).
   - **Laravel 11 Admin Dashboard & REST API (`/admin-laravel/`)**: Ninja-branded RTL/LTR Blade Operations Console + Bearer-protected `/api/v1/admin/*` endpoints matching `MostajelApiService.kt`.
   - **Docker Compose Quickstart (Local / VPS)**: Copy `.env.example` in `/admin-laravel/` and `/rust-dispatch-service/`, supply required environment secrets (`MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `LARAVEL_APP_KEY`, `INTERNAL_SERVICE_SECRET`), then run:
     ```bash
     docker compose -f docker-compose.laravel-rust.yml up --build
     ```
     The Laravel Admin Console opens at `http://localhost:8000/admin` (with first-run `SUPER_ADMIN` setup claim if `ADMIN_BOOTSTRAP_PASSCODE` is unset) and the Rust engine listens on `http://localhost:8088/health`.
   - **Cloud Run + Cloud SQL Deployment (GCP / GitHub Actions)**: Store secrets in Google Secret Manager (`mostajel-db-url`, `mostajel-db-password`, `mostajel-laravel-app-key`, `mostajel-internal-secret`), export `GCP_PROJECT_ID`, `GCP_REGION=me-central2`, and `CLOUD_SQL_CONNECTION_NAME`, then run `bash ./cloud/deploy-cloud-run.sh` (or push to `main` using `.github/workflows/deploy-cloud-run.yml` / `cloudbuild.yaml`).
3. In **AI Studio -> Settings -> Secrets**, add:
   - `MOSTAJEL_API_BASE_URL=https://api.your-domain.sa/api/v1/` (or your deployed Cloud Run Laravel URL + `/api/v1/`)
   - TLS (`https://`) is enforced automatically for all non-debug builds in `ApiClientFactory.isRemoteApiConfigured()`.

## 2. Payments, OTP & Notifications Integration

- **Payments (Mada / Apple Pay / Visa-Mastercard)**: Never store card PANs or CVVs on-device or in MySQL. Only store tokenized gateway references (`gateway_tx_ref`) returned by your payment processor (e.g., Moyasar / HyperPay / Tap).
- **Saudi `+966` OTP**: `OtpRateLimiter` enforces `max 3 requests / 10 min / phone`, `5-min TTL`, and `5-attempt lockout`. Back this endpoint with an SMS provider (e.g., Unifonic or Twilio Verify) on your API server.
- **Firebase Cloud Messaging (FCM Push Notifications)**:
  1. Download `google-services.json` for package `com.aistudio.mostajel.vqrkmp` from your Firebase Console and place it at `app/google-services.json`.
  2. The app automatically creates two high-importance channels (`mostajel_order_updates`, `mostajel_chat_messages`), requests `POST_NOTIFICATIONS` on Android 13+, and registers tokens via `PATCH /api/v1/users/me/fcm-token` (`{ fcm_token, platform: "android", preferred_lang }`).
  3. Send FCM `data` payloads with `type: "order_status"` (`order_code`, `status`, optional `sla_credit_sar`, `target_route`) or `type: "chat_message"` (`order_code`, `sender_name`, `from_customer`, `message`, optional `attachment_label`).

## 3. Google Play & Security Checklist

- **App Title & Icon**: App label is `مستعجل` (6 characters), aligned across `strings.xml` and `metadata.json`, with custom adaptive launcher icons in `res/mipmap-anydpi-v26/`.
- **Permissions Minimization**:
  - Uses zero-permission Android Photo Picker (`ActivityResultContracts.PickVisualMedia`) for KYC docs, Towing before/after photos, and chat attachments (no `READ_EXTERNAL_STORAGE` or `READ_MEDIA_*`).
  - Uses foreground-only location (`ACCESS_COARSE_LOCATION` and `ACCESS_FINE_LOCATION`; no `ACCESS_BACKGROUND_LOCATION`).
- **Data Protection**: `android:allowBackup="false"` is configured in `AndroidManifest.xml` to prevent unencrypted cloud backups of local wallet/audit records.
- **Verification**: Run the full JVM + Robolectric test suite before exporting your release APK/AAB:
  ```bash
  ./gradlew :app:testDebugUnitTest
  ```

## 4. Copyright, Intellectual Property & Proprietary License (`UNLICENSED`)

- **Copyright Owner & Developer / المالك والمطور**: **Blue Byte Company (شركة بلو بايت)**
- **License / الترخيص**: `UNLICENSED` — Strict Proprietary, All Rights Reserved (ترخيص خاص صارم — جميع الحقوق محفوظة).
- **Protected Scope**: All original source code, illustrations, designs, audio, curriculum content, branding, and documentation are exclusively owned by **Blue Byte Company (شركة بلو بايت)** (see [`LICENSE`](./LICENSE) and [`COPYRIGHT.md`](./COPYRIGHT.md)).
- **Bilingual Notice**:
  - **EN**: `© 2026 Blue Byte Company (شركة بلو بايت). All Rights Reserved. UNLICENSED proprietary software.`
  - **AR**: `جميع الحقوق محفوظة © ٢٠٢٦ شركة بلو بايت (Blue Byte Company). برمجيات خاصة غير مرخصة للعامة (UNLICENSED).`
- **Protection Recommendations**: Set GitHub repository visibility to **Private**, restrict collaborator access, and consult an intellectual property attorney for jurisdiction-specific enforcement.
