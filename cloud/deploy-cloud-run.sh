#!/usr/bin/env bash
set -euo pipefail

# ==============================================================================
# Mosta'jel (مستعجل) — Google Cloud Run + Cloud SQL MySQL Deployment Script
# Deploys:
#   1) mostajel-rust-dispatch (Rust Axum + SQLx geospatial service)
#   2) mostajel-admin-laravel (Laravel 11 Admin Console + Recharts + REST API)
#
# Required environment variables (never hardcode secrets in repo):
#   GCP_PROJECT_ID            e.g. my-mostajel-prod
#   GCP_REGION                e.g. me-central2 (Dammam) or europe-west2
#   CLOUD_SQL_CONNECTION_NAME e.g. my-mostajel-prod:me-central2:mostajel-mysql
#
# Required Secret Manager secrets in GCP_PROJECT_ID:
#   mostajel-db-url           mysql://user:pass@127.0.0.1:3306/mostajel_db?socket=/cloudsql/...
#   mostajel-db-password      MySQL user password
#   mostajel-laravel-app-key  base64:... Laravel APP_KEY
#   mostajel-internal-secret  32+ char shared secret between Laravel & Rust
# ==============================================================================

: "${GCP_PROJECT_ID:?Set GCP_PROJECT_ID}"
: "${GCP_REGION:=me-central2}"
: "${CLOUD_SQL_CONNECTION_NAME:?Set CLOUD_SQL_CONNECTION_NAME}"
: "${DB_USERNAME:=mostajel_user}"
: "${DB_DATABASE:=mostajel_db}"

AR_REPO="${GCP_REGION}-docker.pkg.dev/${GCP_PROJECT_ID}/mostajel"
RUST_IMAGE="${AR_REPO}/rust-dispatch:latest"
LARAVEL_IMAGE="${AR_REPO}/admin-laravel:latest"

echo "1. Ensuring Artifact Registry repository exists..."
gcloud artifacts repositories describe mostajel \
  --location="${GCP_REGION}" --project="${GCP_PROJECT_ID}" >/dev/null 2>&1 || \
gcloud artifacts repositories create mostajel \
  --repository-format=docker \
  --location="${GCP_REGION}" \
  --project="${GCP_PROJECT_ID}"

echo "2. Building & pushing Rust Dispatch Microservice image..."
gcloud builds submit ./rust-dispatch-service \
  --tag "${RUST_IMAGE}" \
  --project="${GCP_PROJECT_ID}"

echo "3. Building & pushing Laravel 11 Admin Dashboard image..."
gcloud builds submit ./admin-laravel \
  --tag "${LARAVEL_IMAGE}" \
  --project="${GCP_PROJECT_ID}"

echo "4. Deploying Rust Dispatch Microservice to Cloud Run..."
gcloud run deploy mostajel-rust-dispatch \
  --image "${RUST_IMAGE}" \
  --region "${GCP_REGION}" \
  --project="${GCP_PROJECT_ID}" \
  --platform managed \
  --allow-unauthenticated \
  --add-cloudsql-instances "${CLOUD_SQL_CONNECTION_NAME}" \
  --set-secrets "DATABASE_URL=mostajel-db-url:latest,INTERNAL_SERVICE_SECRET=mostajel-internal-secret:latest" \
  --min-instances 0 \
  --max-instances 5

RUST_URL="$(gcloud run services describe mostajel-rust-dispatch --region "${GCP_REGION}" --project "${GCP_PROJECT_ID}" --format='value(status.url)')"

echo "5. Deploying Laravel 11 Admin Dashboard to Cloud Run..."
gcloud run deploy mostajel-admin-laravel \
  --image "${LARAVEL_IMAGE}" \
  --region "${GCP_REGION}" \
  --project="${GCP_PROJECT_ID}" \
  --platform managed \
  --allow-unauthenticated \
  --add-cloudsql-instances "${CLOUD_SQL_CONNECTION_NAME}" \
  --set-env-vars "APP_ENV=production,APP_DEBUG=false,DB_CONNECTION=mysql,DB_DATABASE=${DB_DATABASE},DB_USERNAME=${DB_USERNAME},DB_SOCKET=/cloudsql/${CLOUD_SQL_CONNECTION_NAME},SESSION_SECURE_COOKIE=true,MOSTAJEL_RUST_URL=${RUST_URL}" \
  --set-secrets "APP_KEY=mostajel-laravel-app-key:latest,DB_PASSWORD=mostajel-db-password:latest,INTERNAL_SERVICE_SECRET=mostajel-internal-secret:latest" \
  --min-instances 0 \
  --max-instances 10

LARAVEL_URL="$(gcloud run services describe mostajel-admin-laravel --region "${GCP_REGION}" --project "${GCP_PROJECT_ID}" --format='value(status.url)')"

echo "6. Updating Laravel APP_URL & CORS origin + Rust ALLOWED_ORIGIN..."
gcloud run services update mostajel-admin-laravel \
  --region "${GCP_REGION}" \
  --project="${GCP_PROJECT_ID}" \
  --update-env-vars "APP_URL=${LARAVEL_URL},CORS_ALLOWED_ORIGIN=${LARAVEL_URL}"

gcloud run services update mostajel-rust-dispatch \
  --region "${GCP_REGION}" \
  --project="${GCP_PROJECT_ID}" \
  --update-env-vars "ALLOWED_ORIGIN=${LARAVEL_URL}"

echo ""
echo "================================================================="
echo "Mosta'jel Cloud Deployment Complete!"
echo "Admin Dashboard URL : ${LARAVEL_URL}/admin"
echo "Android API Base URL: ${LARAVEL_URL}/api/v1/"
echo "Rust Health URL     : ${RUST_URL}/health"
echo "================================================================="
