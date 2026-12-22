use std::collections::HashMap;

use axum::{
    extract::{Query, State},
    http::StatusCode,
    Json,
};
use chrono::{DateTime, Duration, NaiveDateTime, Utc};
use sqlx::{MySqlPool, Row};

use crate::{
    geo::{
        aggregate_hourly_ksa_volume, classify_ksa_region, compute_ksa_heatmap,
        derive_provider_operational_status, estimate_eta_mins, haversine_km, wave_radius_km,
        RawGeoPoint,
    },
    models::{
        ActiveProviderTelemetryDto, ActiveProvidersQuery, ActiveProvidersResponse,
        AssignedJobSummaryDto, DispatchWaveRequest, DispatchWaveResponse, ErrorBody,
        HealthResponse, HeatmapResponse, HourlyVolumeQuery, HourlyVolumeResponse, NearbyProviderDto,
        NearbyProviderQuery,
    },
};

#[derive(Clone)]
pub struct AppState {
    pub db: MySqlPool,
    pub internal_secret: String,
}

pub async fn health_check(State(state): State<AppState>) -> (StatusCode, Json<HealthResponse>) {
    let db_ok = sqlx::query("SELECT 1")
        .fetch_one(&state.db)
        .await
        .is_ok();

    let status_code = if db_ok {
        StatusCode::OK
    } else {
        StatusCode::SERVICE_UNAVAILABLE
    };

    (
        status_code,
        Json(HealthResponse {
            status: if db_ok { "ok" } else { "degraded" },
            service: "mostajel-rust-dispatch",
            database_connected: db_ok,
            timestamp_utc: Utc::now().to_rfc3339(),
        }),
    )
}

pub async fn get_nearby_providers(
    State(state): State<AppState>,
    Query(params): Query<NearbyProviderQuery>,
) -> Result<Json<Vec<NearbyProviderDto>>, (StatusCode, Json<ErrorBody>)> {
    if !(-90.0..=90.0).contains(&params.lat) || !(-180.0..=180.0).contains(&params.lng) {
        return Err((
            StatusCode::BAD_REQUEST,
            Json(ErrorBody {
                error: "Invalid latitude or longitude coordinates".to_string(),
            }),
        ));
    }

    let radius_km = params.radius_km.unwrap_or(15.0).clamp(1.0, 100.0);

    let rows = if let Some(slug) = params.service_slug.as_deref().filter(|s| !s.trim().is_empty()) {
        sqlx::query(
            r#"
            SELECT
                p.id AS provider_id,
                p.display_name_ar,
                p.display_name_en,
                p.provider_type,
                CAST(p.rating_avg AS DOUBLE) AS rating_avg,
                p.estimated_arrival_mins,
                ST_Latitude(pl.coords) AS lat,
                ST_Longitude(pl.coords) AS lng
            FROM providers p
            INNER JOIN provider_locations pl ON pl.provider_id = p.id
            INNER JOIN provider_services ps ON ps.provider_id = p.id AND ps.is_enabled = 1
            INNER JOIN services s ON s.id = ps.service_id AND s.slug = ? AND s.is_active = 1
            WHERE p.status = 'APPROVED' AND p.is_online = 1
            "#,
        )
        .bind(slug.trim())
        .fetch_all(&state.db)
        .await
    } else {
        sqlx::query(
            r#"
            SELECT
                p.id AS provider_id,
                p.display_name_ar,
                p.display_name_en,
                p.provider_type,
                CAST(p.rating_avg AS DOUBLE) AS rating_avg,
                p.estimated_arrival_mins,
                ST_Latitude(pl.coords) AS lat,
                ST_Longitude(pl.coords) AS lng
            FROM providers p
            INNER JOIN provider_locations pl ON pl.provider_id = p.id
            WHERE p.status = 'APPROVED' AND p.is_online = 1
            "#,
        )
        .fetch_all(&state.db)
        .await
    }
    .map_err(|err| {
        tracing::error!("nearby providers query failed: {err}");
        (
            StatusCode::INTERNAL_SERVER_ERROR,
            Json(ErrorBody {
                error: "Database query failed".to_string(),
            }),
        )
    })?;

    let mut matches: Vec<NearbyProviderDto> = rows
        .into_iter()
        .filter_map(|row| {
            let lat: f64 = row.try_get("lat").ok()?;
            let lng: f64 = row.try_get("lng").ok()?;
            let distance_km = haversine_km(params.lat, params.lng, lat, lng);
            if distance_km > radius_km {
                return None;
            }
            let base_eta: u32 = row.try_get::<u32, _>("estimated_arrival_mins").unwrap_or(10);
            Some(NearbyProviderDto {
                provider_id: row.try_get("provider_id").ok()?,
                display_name_ar: row.try_get("display_name_ar").ok()?,
                display_name_en: row.try_get("display_name_en").ok()?,
                provider_type: row.try_get("provider_type").ok()?,
                rating_avg: row.try_get("rating_avg").unwrap_or(5.0),
                distance_km,
                eta_mins: estimate_eta_mins(distance_km, base_eta, 40.0),
                lat,
                lng,
            })
        })
        .collect();

    matches.sort_by(|a, b| a.distance_km.total_cmp(&b.distance_km));
    Ok(Json(matches))
}

pub async fn get_heatmap(
    State(state): State<AppState>,
) -> Result<Json<HeatmapResponse>, (StatusCode, Json<ErrorBody>)> {
    let order_rows = sqlx::query(
        r#"
        SELECT
            ST_Latitude(pickup_coords) AS lat,
            ST_Longitude(pickup_coords) AS lng,
            sla_late_credit_applied
        FROM orders
        WHERE status IN ('NEW', 'ACCEPTED', 'ON_THE_WAY', 'INSPECTING', 'AWAITING_PRICE_APPROVAL', 'IN_PROGRESS', 'DISPUTED')
        "#,
    )
    .fetch_all(&state.db)
    .await
    .map_err(|err| {
        tracing::error!("heatmap order query failed: {err}");
        (
            StatusCode::INTERNAL_SERVER_ERROR,
            Json(ErrorBody {
                error: "Failed to read order coordinates".to_string(),
            }),
        )
    })?;

    let provider_rows = sqlx::query(
        r#"
        SELECT
            ST_Latitude(pl.coords) AS lat,
            ST_Longitude(pl.coords) AS lng
        FROM providers p
        INNER JOIN provider_locations pl ON pl.provider_id = p.id
        WHERE p.status = 'APPROVED' AND p.is_online = 1
        "#,
    )
    .fetch_all(&state.db)
    .await
    .map_err(|err| {
        tracing::error!("heatmap provider query failed: {err}");
        (
            StatusCode::INTERNAL_SERVER_ERROR,
            Json(ErrorBody {
                error: "Failed to read provider locations".to_string(),
            }),
        )
    })?;

    let active_orders: Vec<RawGeoPoint> = order_rows
        .into_iter()
        .filter_map(|row| {
            let lat: f64 = row.try_get("lat").ok()?;
            let lng: f64 = row.try_get("lng").ok()?;
            let is_late: i8 = row.try_get("sla_late_credit_applied").unwrap_or(0);
            Some(RawGeoPoint {
                lat,
                lng,
                is_late_sla: is_late == 1,
            })
        })
        .collect();

    let online_providers: Vec<(f64, f64)> = provider_rows
        .into_iter()
        .filter_map(|row| {
            let lat: f64 = row.try_get("lat").ok()?;
            let lng: f64 = row.try_get("lng").ok()?;
            Some((lat, lng))
        })
        .collect();

    let zones = compute_ksa_heatmap(&active_orders, &online_providers);

    Ok(Json(HeatmapResponse {
        generated_at_utc: Utc::now().to_rfc3339(),
        total_active_orders: active_orders.len(),
        total_online_providers: online_providers.len(),
        zones,
    }))
}

pub async fn get_hourly_volume(
    State(state): State<AppState>,
    Query(params): Query<HourlyVolumeQuery>,
) -> Result<Json<HourlyVolumeResponse>, (StatusCode, Json<ErrorBody>)> {
    let hours_window = params.hours.unwrap_or(24).clamp(1, 48);
    let now_utc = Utc::now();

    let rows = sqlx::query(
        r#"
        SELECT
            created_at,
            ST_Latitude(pickup_coords) AS lat,
            ST_Longitude(pickup_coords) AS lng
        FROM orders
        WHERE created_at >= DATE_SUB(UTC_TIMESTAMP(), INTERVAL ? HOUR)
        ORDER BY created_at ASC
        "#,
    )
    .bind(i32::from(hours_window))
    .fetch_all(&state.db)
    .await
    .map_err(|err| {
        tracing::error!("hourly volume query failed: {err}");
        (
            StatusCode::INTERNAL_SERVER_ERROR,
            Json(ErrorBody {
                error: "Failed to query hourly regional volume".to_string(),
            }),
        )
    })?;

    let parsed_orders: Vec<(DateTime<Utc>, f64, f64)> = rows
        .into_iter()
        .filter_map(|row| {
            let naive_dt: NaiveDateTime = row.try_get("created_at").ok()?;
            let lat: f64 = row.try_get("lat").ok()?;
            let lng: f64 = row.try_get("lng").ok()?;
            Some((DateTime::<Utc>::from_naive_utc_and_offset(naive_dt, Utc), lat, lng))
        })
        .collect();

    let (series, total_requests, peak_hour_label, peak_region) =
        aggregate_hourly_ksa_volume(&parsed_orders, now_utc, hours_window);

    Ok(Json(HourlyVolumeResponse {
        generated_at_utc: now_utc.to_rfc3339(),
        hours_window,
        total_requests,
        peak_hour_label,
        peak_region,
        series,
    }))
}

pub async fn get_active_providers(
    State(state): State<AppState>,
    Query(params): Query<ActiveProvidersQuery>,
) -> Result<Json<ActiveProvidersResponse>, (StatusCode, Json<ErrorBody>)> {
    let provider_rows = sqlx::query(
        r#"
        SELECT
            p.id AS provider_id,
            p.display_name_ar,
            p.display_name_en,
            p.provider_type,
            p.status AS approval_status,
            p.is_online,
            CAST(p.rating_avg AS DOUBLE) AS rating_avg,
            u.phone_e164,
            u.city,
            ST_Latitude(pl.coords) AS lat,
            ST_Longitude(pl.coords) AS lng,
            pl.heading_deg,
            pl.updated_at AS loc_updated_at
        FROM providers p
        INNER JOIN users u ON u.id = p.user_id
        INNER JOIN provider_locations pl ON pl.provider_id = p.id
        WHERE p.status = 'APPROVED'
          AND (
              p.is_online = 1
              OR EXISTS (
                  SELECT 1 FROM orders o
                  WHERE o.provider_id = p.id
                    AND o.status IN ('ACCEPTED', 'ON_THE_WAY', 'INSPECTING', 'AWAITING_PRICE_APPROVAL', 'IN_PROGRESS')
              )
          )
        ORDER BY pl.updated_at DESC
        "#,
    )
    .fetch_all(&state.db)
    .await
    .map_err(|err| {
        tracing::error!("active providers query failed: {err}");
        (
            StatusCode::INTERNAL_SERVER_ERROR,
            Json(ErrorBody {
                error: "Failed to query active providers".to_string(),
            }),
        )
    })?;

    let active_order_rows = sqlx::query(
        r#"
        SELECT
            o.id AS order_id,
            o.order_code,
            o.provider_id,
            o.status AS order_status,
            o.pickup_address_ar,
            o.pickup_address_en,
            s.slug AS service_slug,
            s.name_ar AS service_name_ar,
            s.name_en AS service_name_en
        FROM orders o
        INNER JOIN services s ON s.id = o.service_id
        WHERE o.provider_id IS NOT NULL
          AND o.status IN ('ACCEPTED', 'ON_THE_WAY', 'INSPECTING', 'AWAITING_PRICE_APPROVAL', 'IN_PROGRESS')
        ORDER BY o.created_at DESC
        "#,
    )
    .fetch_all(&state.db)
    .await
    .map_err(|err| {
        tracing::error!("active jobs query failed: {err}");
        (
            StatusCode::INTERNAL_SERVER_ERROR,
            Json(ErrorBody {
                error: "Failed to query assigned jobs".to_string(),
            }),
        )
    })?;

    let mut jobs_by_provider: HashMap<u64, Vec<AssignedJobSummaryDto>> = HashMap::new();
    for row in active_order_rows {
        let Some(provider_id) = row.try_get::<u64, _>("provider_id").ok() else {
            continue;
        };
        let Some(order_id) = row.try_get::<u64, _>("order_id").ok() else {
            continue;
        };
        let job = AssignedJobSummaryDto {
            order_id,
            order_code: row.try_get("order_code").unwrap_or_default(),
            order_status: row.try_get("order_status").unwrap_or_default(),
            service_slug: row.try_get("service_slug").unwrap_or_default(),
            service_name_ar: row.try_get("service_name_ar").unwrap_or_default(),
            service_name_en: row.try_get("service_name_en").unwrap_or_default(),
            pickup_address_ar: row.try_get("pickup_address_ar").unwrap_or_default(),
            pickup_address_en: row.try_get("pickup_address_en").unwrap_or_default(),
        };
        jobs_by_provider.entry(provider_id).or_default().push(job);
    }

    let region_filter = params
        .region
        .as_deref()
        .map(|s| s.trim().to_ascii_lowercase())
        .filter(|s| !s.is_empty() && s != "all");
    let status_filter = params
        .status
        .as_deref()
        .map(|s| s.trim().to_ascii_uppercase())
        .filter(|s| !s.is_empty() && s != "ALL");

    let mut providers: Vec<ActiveProviderTelemetryDto> = Vec::new();
    let mut available_count = 0_usize;
    let mut on_job_count = 0_usize;

    for row in provider_rows {
        let Some(provider_id) = row.try_get::<u64, _>("provider_id").ok() else {
            continue;
        };
        let lat: f64 = row.try_get("lat").unwrap_or(0.0);
        let lng: f64 = row.try_get("lng").unwrap_or(0.0);
        let is_online_raw: i8 = row.try_get("is_online").unwrap_or(0);
        let is_online = is_online_raw == 1;
        let heading_raw: u16 = row.try_get("heading_deg").unwrap_or(0);
        let updated_naive: NaiveDateTime = row
            .try_get("loc_updated_at")
            .unwrap_or_else(|_| Utc::now().naive_utc());
        let updated_utc = DateTime::<Utc>::from_naive_utc_and_offset(updated_naive, Utc);

        let assigned_jobs = jobs_by_provider.remove(&provider_id).unwrap_or_default();
        let status_refs: Vec<&str> = assigned_jobs
            .iter()
            .map(|j| j.order_status.as_str())
            .collect();
        let operational_status = derive_provider_operational_status(is_online, &status_refs);
        let region_hub = classify_ksa_region(lat, lng);

        if let Some(ref rf) = region_filter {
            if region_hub != rf.as_str() {
                continue;
            }
        }
        if let Some(ref sf) = status_filter {
            let matches = match sf.as_str() {
                "AVAILABLE" => operational_status == "AVAILABLE",
                "ON_JOB" => operational_status != "AVAILABLE" && operational_status != "OFFLINE",
                exact => operational_status == exact,
            };
            if !matches {
                continue;
            }
        }

        if operational_status == "AVAILABLE" {
            available_count += 1;
        } else if operational_status != "OFFLINE" {
            on_job_count += 1;
        }

        providers.push(ActiveProviderTelemetryDto {
            provider_id,
            display_name_ar: row.try_get("display_name_ar").unwrap_or_default(),
            display_name_en: row.try_get("display_name_en").unwrap_or_default(),
            provider_type: row.try_get("provider_type").unwrap_or_default(),
            phone_e164: row.try_get("phone_e164").unwrap_or_default(),
            city: row.try_get("city").unwrap_or_default(),
            region_hub: region_hub.to_string(),
            approval_status: row.try_get("approval_status").unwrap_or_default(),
            is_online,
            operational_status: operational_status.to_string(),
            lat: (lat * 100000.0).round() / 100000.0,
            lng: (lng * 100000.0).round() / 100000.0,
            heading_deg: heading_raw % 360,
            location_updated_at_utc: updated_utc.to_rfc3339(),
            rating_avg: row.try_get("rating_avg").unwrap_or(5.0),
            active_jobs_count: assigned_jobs.len(),
            assigned_jobs,
        });
    }

    Ok(Json(ActiveProvidersResponse {
        generated_at_utc: Utc::now().to_rfc3339(),
        total_active_providers: providers.len(),
        available_count,
        on_job_count,
        providers,
    }))
}

pub async fn trigger_dispatch_wave(
    State(state): State<AppState>,
    Json(payload): Json<DispatchWaveRequest>,
) -> Result<Json<DispatchWaveResponse>, (StatusCode, Json<ErrorBody>)> {
    let wave_no = payload.wave_no.unwrap_or(1).clamp(1, 5);
    let radius_km = wave_radius_km(wave_no);

    let mut tx = state.db.begin().await.map_err(|_| {
        (
            StatusCode::INTERNAL_SERVER_ERROR,
            Json(ErrorBody {
                error: "Failed to open dispatch transaction".to_string(),
            }),
        )
    })?;

    let order_row = sqlx::query(
        r#"
        SELECT
            id,
            service_id,
            status,
            ST_Latitude(pickup_coords) AS lat,
            ST_Longitude(pickup_coords) AS lng
        FROM orders
        WHERE id = ?
        FOR UPDATE
        "#,
    )
    .bind(payload.order_id)
    .fetch_optional(&mut *tx)
    .await
    .map_err(|_| {
        (
            StatusCode::INTERNAL_SERVER_ERROR,
            Json(ErrorBody {
                error: "Failed to load target order".to_string(),
            }),
        )
    })?;

    let Some(order) = order_row else {
        return Err((
            StatusCode::NOT_FOUND,
            Json(ErrorBody {
                error: "Order not found".to_string(),
            }),
        ));
    };

    let status: String = order.try_get("status").unwrap_or_default();
    if status != "NEW" {
        return Err((
            StatusCode::CONFLICT,
            Json(ErrorBody {
                error: format!("Order cannot be dispatched in status {}", status),
            }),
        ));
    }

    let service_id: u64 = order.try_get("service_id").unwrap_or(0);
    let pickup_lat: f64 = order.try_get("lat").unwrap_or(24.7136);
    let pickup_lng: f64 = order.try_get("lng").unwrap_or(46.6753);

    let wave_seconds: i64 = sqlx::query_scalar::<_, serde_json::Value>(
        "SELECT setting_value_json FROM platform_settings WHERE setting_key = 'dispatch_wave_seconds'",
    )
    .fetch_optional(&mut *tx)
    .await
    .ok()
    .flatten()
    .and_then(|v| v.get("value").and_then(|n| n.as_i64()))
    .unwrap_or(60)
    .clamp(20, 300);

    let candidate_rows = sqlx::query(
        r#"
        SELECT
            p.id AS provider_id,
            ST_Latitude(pl.coords) AS lat,
            ST_Longitude(pl.coords) AS lng
        FROM providers p
        INNER JOIN provider_locations pl ON pl.provider_id = p.id
        INNER JOIN provider_services ps ON ps.provider_id = p.id AND ps.service_id = ? AND ps.is_enabled = 1
        WHERE p.status = 'APPROVED'
          AND p.is_online = 1
          AND NOT EXISTS (
              SELECT 1 FROM order_dispatch_waves odw
              WHERE odw.order_id = ? AND odw.provider_id = p.id
          )
        "#,
    )
    .bind(service_id)
    .bind(payload.order_id)
    .fetch_all(&mut *tx)
    .await
    .map_err(|_| {
        (
            StatusCode::INTERNAL_SERVER_ERROR,
            Json(ErrorBody {
                error: "Failed to load eligible providers".to_string(),
            }),
        )
    })?;

    let expires_at = (Utc::now() + Duration::seconds(wave_seconds)).naive_utc();
    let mut offers_sent = 0_usize;

    for row in candidate_rows {
        let provider_id: u64 = row.try_get("provider_id").unwrap_or(0);
        let plat: f64 = row.try_get("lat").unwrap_or(0.0);
        let plng: f64 = row.try_get("lng").unwrap_or(0.0);
        if haversine_km(pickup_lat, pickup_lng, plat, plng) <= f64::from(radius_km) {
            sqlx::query(
                r#"
                INSERT INTO order_dispatch_waves (order_id, wave_no, radius_km, provider_id, offer_status, expires_at)
                VALUES (?, ?, ?, ?, 'SENT', ?)
                "#,
            )
            .bind(payload.order_id)
            .bind(wave_no)
            .bind(radius_km)
            .bind(provider_id)
            .bind(expires_at)
            .execute(&mut *tx)
            .await
            .map_err(|_| {
                (
                    StatusCode::INTERNAL_SERVER_ERROR,
                    Json(ErrorBody {
                        error: "Failed to record dispatch wave offer".to_string(),
                    }),
                )
            })?;
            offers_sent += 1;
        }
    }

    tx.commit().await.map_err(|_| {
        (
            StatusCode::INTERNAL_SERVER_ERROR,
            Json(ErrorBody {
                error: "Failed to commit dispatch transaction".to_string(),
            }),
        )
    })?;

    Ok(Json(DispatchWaveResponse {
        order_id: payload.order_id,
        wave_no,
        radius_km,
        offers_sent,
        ttl_seconds: wave_seconds,
    }))
}
