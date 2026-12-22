use serde::{Deserialize, Serialize};

#[derive(Serialize)]
pub struct HealthResponse {
    pub status: &'static str,
    pub service: &'static str,
    pub database_connected: bool,
    pub timestamp_utc: String,
}

#[derive(Deserialize)]
pub struct NearbyProviderQuery {
    pub lat: f64,
    pub lng: f64,
    pub service_slug: Option<String>,
    pub radius_km: Option<f64>,
}

#[derive(Serialize)]
pub struct NearbyProviderDto {
    pub provider_id: u64,
    pub display_name_ar: String,
    pub display_name_en: String,
    pub provider_type: String,
    pub rating_avg: f64,
    pub distance_km: f64,
    pub eta_mins: u32,
    pub lat: f64,
    pub lng: f64,
}

#[derive(Serialize)]
pub struct HeatmapZoneDto {
    pub hub_code: String,
    pub city_ar: String,
    pub city_en: String,
    pub center_lat: f64,
    pub center_lng: f64,
    pub active_orders: u32,
    pub online_providers: u32,
    pub demand_intensity: f64,
    pub sla_risk_pct: u32,
}

#[derive(Serialize)]
pub struct HeatmapResponse {
    pub generated_at_utc: String,
    pub total_active_orders: usize,
    pub total_online_providers: usize,
    pub zones: Vec<HeatmapZoneDto>,
}

#[derive(Deserialize)]
pub struct HourlyVolumeQuery {
    pub hours: Option<u8>,
}

#[derive(Clone, Debug, PartialEq, Eq, Serialize)]
pub struct HourlyRegionPointDto {
    pub hour_utc: String,
    pub hour_label: String,
    pub riyadh: u32,
    pub jeddah: u32,
    pub dammam: u32,
    pub khobar: u32,
    pub makkah: u32,
    pub madinah: u32,
    pub other: u32,
    pub total: u32,
}

#[derive(Serialize)]
pub struct HourlyVolumeResponse {
    pub generated_at_utc: String,
    pub hours_window: u8,
    pub total_requests: u32,
    pub peak_hour_label: Option<String>,
    pub peak_region: Option<String>,
    pub series: Vec<HourlyRegionPointDto>,
}

#[derive(Deserialize)]
pub struct ActiveProvidersQuery {
    pub region: Option<String>,
    pub status: Option<String>,
}

#[derive(Clone, Debug, Serialize)]
pub struct AssignedJobSummaryDto {
    pub order_id: u64,
    pub order_code: String,
    pub order_status: String,
    pub service_slug: String,
    pub service_name_ar: String,
    pub service_name_en: String,
    pub pickup_address_ar: String,
    pub pickup_address_en: String,
}

#[derive(Clone, Debug, Serialize)]
pub struct ActiveProviderTelemetryDto {
    pub provider_id: u64,
    pub display_name_ar: String,
    pub display_name_en: String,
    pub provider_type: String,
    pub phone_e164: String,
    pub city: String,
    pub region_hub: String,
    pub approval_status: String,
    pub is_online: bool,
    pub operational_status: String,
    pub lat: f64,
    pub lng: f64,
    pub heading_deg: u16,
    pub location_updated_at_utc: String,
    pub rating_avg: f64,
    pub active_jobs_count: usize,
    pub assigned_jobs: Vec<AssignedJobSummaryDto>,
}

#[derive(Serialize)]
pub struct ActiveProvidersResponse {
    pub generated_at_utc: String,
    pub total_active_providers: usize,
    pub available_count: usize,
    pub on_job_count: usize,
    pub providers: Vec<ActiveProviderTelemetryDto>,
}

#[derive(Deserialize)]
pub struct DispatchWaveRequest {
    pub order_id: u64,
    pub wave_no: Option<u8>,
}

#[derive(Serialize)]
pub struct DispatchWaveResponse {
    pub order_id: u64,
    pub wave_no: u8,
    pub radius_km: u16,
    pub offers_sent: usize,
    pub ttl_seconds: i64,
}

#[derive(Serialize)]
pub struct ErrorBody {
    pub error: String,
}
