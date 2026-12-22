use chrono::{DateTime, Duration, Timelike, Utc};

use crate::models::{HeatmapZoneDto, HourlyRegionPointDto};

const EARTH_RADIUS_KM: f64 = 6371.0;

#[derive(Clone, Debug)]
pub struct HubDefinition {
    pub code: &'static str,
    pub city_ar: &'static str,
    pub city_en: &'static str,
    pub lat: f64,
    pub lng: f64,
    pub radius_km: f64,
}

pub const KSA_HUBS: [HubDefinition; 6] = [
    HubDefinition {
        code: "RUH",
        city_ar: "الرياض",
        city_en: "Riyadh",
        lat: 24.7136,
        lng: 46.6753,
        radius_km: 55.0,
    },
    HubDefinition {
        code: "JED",
        city_ar: "جدة",
        city_en: "Jeddah",
        lat: 21.4858,
        lng: 39.1925,
        radius_km: 45.0,
    },
    HubDefinition {
        code: "DMM",
        city_ar: "الدمام",
        city_en: "Dammam",
        lat: 26.4207,
        lng: 50.0888,
        radius_km: 35.0,
    },
    HubDefinition {
        code: "KHB",
        city_ar: "الخبر",
        city_en: "Khobar",
        lat: 26.2172,
        lng: 50.1971,
        radius_km: 30.0,
    },
    HubDefinition {
        code: "MKH",
        city_ar: "مكة المكرمة",
        city_en: "Makkah",
        lat: 21.3891,
        lng: 39.8579,
        radius_km: 35.0,
    },
    HubDefinition {
        code: "MDN",
        city_ar: "المدينة المنورة",
        city_en: "Madinah",
        lat: 24.5247,
        lng: 39.5692,
        radius_km: 35.0,
    },
];

/// Great-circle Haversine distance in kilometers.
pub fn haversine_km(lat1: f64, lng1: f64, lat2: f64, lng2: f64) -> f64 {
    let d_lat = (lat2 - lat1).to_radians();
    let d_lng = (lng2 - lng1).to_radians();
    let lat1_rad = lat1.to_radians();
    let lat2_rad = lat2.to_radians();

    let a = (d_lat / 2.0).sin().powi(2)
        + lat1_rad.cos() * lat2_rad.cos() * (d_lng / 2.0).sin().powi(2);
    let c = 2.0 * a.sqrt().atan2((1.0 - a).sqrt());
    (EARTH_RADIUS_KM * c * 100.0).round() / 100.0
}

/// Estimates total arrival time (minutes) based on urban Saudi road speed and dispatch buffer.
pub fn estimate_eta_mins(distance_km: f64, provider_base_eta: u32, urban_speed_kmh: f64) -> u32 {
    let speed = urban_speed_kmh.max(15.0);
    let travel_mins = ((distance_km / speed) * 60.0).ceil() as u32;
    (travel_mins + provider_base_eta.min(10)).clamp(5, 90)
}

/// Progressive 60-second wave dispatch radius expansion matching Mosta'jel SLA engine.
pub fn wave_radius_km(wave_no: u8) -> u16 {
    match wave_no {
        0 | 1 => 5,
        2 => 12,
        3 => 25,
        _ => 45,
    }
}

#[derive(Clone, Debug)]
pub struct RawGeoPoint {
    pub lat: f64,
    pub lng: f64,
    pub is_late_sla: bool,
}

/// Aggregates real MySQL order & provider coordinates into KSA operational heatmap zones.
pub fn compute_ksa_heatmap(
    active_orders: &[RawGeoPoint],
    online_providers: &[(f64, f64)],
) -> Vec<HeatmapZoneDto> {
    let mut zones: Vec<HeatmapZoneDto> = KSA_HUBS
        .iter()
        .map(|hub| {
            let mut order_count = 0_u32;
            let mut late_count = 0_u32;
            for order in active_orders {
                if haversine_km(hub.lat, hub.lng, order.lat, order.lng) <= hub.radius_km {
                    order_count += 1;
                    if order.is_late_sla {
                        late_count += 1;
                    }
                }
            }

            let mut provider_count = 0_u32;
            for (plat, plng) in online_providers {
                if haversine_km(hub.lat, hub.lng, *plat, *plng) <= hub.radius_km {
                    provider_count += 1;
                }
            }

            let supply_ratio = if order_count == 0 {
                1.0
            } else {
                (provider_count as f64) / (order_count as f64)
            };

            let raw_pressure = if order_count == 0 {
                0.0
            } else {
                let demand_factor = ((order_count as f64) / 25.0).min(1.0);
                let deficit_boost = if supply_ratio < 1.0 {
                    (1.0 - supply_ratio) * 0.35
                } else {
                    0.0
                };
                (demand_factor + deficit_boost).clamp(0.05, 1.0)
            };

            let sla_risk_pct = if order_count == 0 {
                0
            } else {
                (((late_count as f64) / (order_count as f64)) * 100.0).round() as u32
            };

            HeatmapZoneDto {
                hub_code: hub.code.to_string(),
                city_ar: hub.city_ar.to_string(),
                city_en: hub.city_en.to_string(),
                center_lat: hub.lat,
                center_lng: hub.lng,
                active_orders: order_count,
                online_providers: provider_count,
                demand_intensity: (raw_pressure * 100.0).round() / 100.0,
                sla_risk_pct,
            }
        })
        .collect();

    zones.sort_by(|a, b| {
        b.active_orders
            .cmp(&a.active_orders)
            .then_with(|| b.demand_intensity.total_cmp(&a.demand_intensity))
    });
    zones
}

/// Maps pickup coordinates to the closest Saudi metropolitan hub within operational radius.
pub fn classify_ksa_region(lat: f64, lng: f64) -> &'static str {
    let mut best: Option<(&'static str, f64)> = None;
    for hub in KSA_HUBS.iter() {
        let dist = haversine_km(hub.lat, hub.lng, lat, lng);
        if dist <= hub.radius_km {
            if best.map_or(true, |(_, best_dist)| dist < best_dist) {
                best = Some((hub.code, dist));
            }
        }
    }
    match best {
        Some(("RUH", _)) => "riyadh",
        Some(("JED", _)) => "jeddah",
        Some(("DMM", _)) => "dammam",
        Some(("KHB", _)) => "khobar",
        Some(("MKH", _)) => "makkah",
        Some(("MDN", _)) => "madinah",
        _ => "other",
    }
}

/// Aggregates order timestamps + coordinates into continuous hourly regional buckets for Recharts.
pub fn aggregate_hourly_ksa_volume(
    orders: &[(DateTime<Utc>, f64, f64)],
    now_utc: DateTime<Utc>,
    hours_window: u8,
) -> (Vec<HourlyRegionPointDto>, u32, Option<String>, Option<String>) {
    let clamped_hours = hours_window.clamp(1, 48);
    let end_hour = now_utc
        .with_minute(0)
        .and_then(|dt| dt.with_second(0))
        .and_then(|dt| dt.with_nanosecond(0))
        .unwrap_or(now_utc);
    let start_hour = end_hour - Duration::hours(i64::from(clamped_hours - 1));

    let mut buckets: Vec<HourlyRegionPointDto> = (0..clamped_hours)
        .map(|offset| {
            let bucket_dt = start_hour + Duration::hours(i64::from(offset));
            HourlyRegionPointDto {
                hour_utc: bucket_dt.format("%Y-%m-%d %H:00").to_string(),
                hour_label: bucket_dt.format("%H:00").to_string(),
                riyadh: 0,
                jeddah: 0,
                dammam: 0,
                khobar: 0,
                makkah: 0,
                madinah: 0,
                other: 0,
                total: 0,
            }
        })
        .collect();

    let mut region_totals = [0_u32; 7];
    let mut total_requests = 0_u32;

    for (created_at, lat, lng) in orders {
        let diff_hours = (*created_at - start_hour).num_hours();
        if diff_hours >= 0 && diff_hours < i64::from(clamped_hours) {
            let idx = diff_hours as usize;
            let bucket = &mut buckets[idx];
            match classify_ksa_region(*lat, *lng) {
                "riyadh" => {
                    bucket.riyadh += 1;
                    region_totals[0] += 1;
                }
                "jeddah" => {
                    bucket.jeddah += 1;
                    region_totals[1] += 1;
                }
                "dammam" => {
                    bucket.dammam += 1;
                    region_totals[2] += 1;
                }
                "khobar" => {
                    bucket.khobar += 1;
                    region_totals[3] += 1;
                }
                "makkah" => {
                    bucket.makkah += 1;
                    region_totals[4] += 1;
                }
                "madinah" => {
                    bucket.madinah += 1;
                    region_totals[5] += 1;
                }
                _ => {
                    bucket.other += 1;
                    region_totals[6] += 1;
                }
            }
            bucket.total += 1;
            total_requests += 1;
        }
    }

    let peak_hour_label = buckets
        .iter()
        .filter(|b| b.total > 0)
        .max_by_key(|b| b.total)
        .map(|b| b.hour_label.clone());

    let region_names = [
        "Riyadh", "Jeddah", "Dammam", "Khobar", "Makkah", "Madinah", "Other",
    ];
    let peak_region = region_totals
        .iter()
        .enumerate()
        .filter(|(_, count)| **count > 0)
        .max_by_key(|(_, count)| *count)
        .map(|(idx, _)| region_names[idx].to_string());

    (buckets, total_requests, peak_hour_label, peak_region)
}

/// Derives real-time operational state for an active provider from online flag & active order statuses.
pub fn derive_provider_operational_status(is_online: bool, active_order_statuses: &[&str]) -> &'static str {
    if active_order_statuses.iter().any(|s| *s == "ON_THE_WAY") {
        "EN_ROUTE"
    } else if active_order_statuses
        .iter()
        .any(|s| *s == "INSPECTING" || *s == "AWAITING_PRICE_APPROVAL")
    {
        "INSPECTING"
    } else if active_order_statuses
        .iter()
        .any(|s| *s == "IN_PROGRESS" || *s == "ACCEPTED")
    {
        "ON_JOB"
    } else if is_online {
        "AVAILABLE"
    } else {
        "OFFLINE"
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use chrono::TimeZone;

    #[test]
    fn haversine_riyadh_olaya_to_airport_is_realistic() {
        // Olaya (24.7136, 46.6753) to KKIA (24.9576, 46.6988) ~ 27.2 km
        let dist = haversine_km(24.7136, 46.6753, 24.9576, 46.6988);
        assert!(dist > 25.0 && dist < 30.0, "unexpected distance: {}", dist);
    }

    #[test]
    fn eta_clamps_within_operational_bounds() {
        assert_eq!(estimate_eta_mins(0.2, 2, 40.0), 5);
        assert_eq!(estimate_eta_mins(120.0, 15, 35.0), 90);
        let mid = estimate_eta_mins(8.0, 6, 40.0);
        assert_eq!(mid, 18);
    }

    #[test]
    fn wave_radius_expands_monotonically() {
        assert_eq!(wave_radius_km(1), 5);
        assert_eq!(wave_radius_km(2), 12);
        assert_eq!(wave_radius_km(3), 25);
        assert_eq!(wave_radius_km(4), 45);
    }

    #[test]
    fn heatmap_aggregates_riyadh_and_jeddah_demand() {
        let orders = vec![
            RawGeoPoint {
                lat: 24.7200,
                lng: 46.6800,
                is_late_sla: true,
            },
            RawGeoPoint {
                lat: 24.7000,
                lng: 46.6500,
                is_late_sla: false,
            },
            RawGeoPoint {
                lat: 21.5000,
                lng: 39.2000,
                is_late_sla: false,
            },
        ];
        let providers = vec![(24.7136, 46.6753)];
        let heatmap = compute_ksa_heatmap(&orders, &providers);
        let riyadh = heatmap.iter().find(|z| z.hub_code == "RUH").unwrap();
        let jeddah = heatmap.iter().find(|z| z.hub_code == "JED").unwrap();

        assert_eq!(riyadh.active_orders, 2);
        assert_eq!(riyadh.online_providers, 1);
        assert_eq!(riyadh.sla_risk_pct, 50);
        assert_eq!(jeddah.active_orders, 1);
        assert_eq!(jeddah.online_providers, 0);
    }

    #[test]
    fn hourly_volume_bins_orders_by_saudi_region_and_hour() {
        let now = Utc.with_ymd_and_hms(2026, 12, 15, 18, 25, 0).unwrap();
        let orders = vec![
            (Utc.with_ymd_and_hms(2026, 12, 15, 18, 10, 0).unwrap(), 24.7136, 46.6753), // Riyadh
            (Utc.with_ymd_and_hms(2026, 12, 15, 18, 12, 0).unwrap(), 24.7200, 46.6800), // Riyadh
            (Utc.with_ymd_and_hms(2026, 12, 15, 17, 45, 0).unwrap(), 21.4858, 39.1925), // Jeddah
            (Utc.with_ymd_and_hms(2026, 12, 15, 16, 05, 0).unwrap(), 26.4207, 50.0888), // Dammam
        ];

        let (series, total, peak_hour, peak_region) = aggregate_hourly_ksa_volume(&orders, now, 6);
        assert_eq!(series.len(), 6);
        assert_eq!(total, 4);
        assert_eq!(peak_hour.as_deref(), Some("18:00"));
        assert_eq!(peak_region.as_deref(), Some("Riyadh"));
        assert_eq!(series.last().unwrap().riyadh, 2);
        assert_eq!(series[4].jeddah, 1);
        assert_eq!(series[3].dammam, 1);
    }

    #[test]
    fn provider_operational_status_prioritizes_live_order_phase() {
        assert_eq!(derive_provider_operational_status(true, &[]), "AVAILABLE");
        assert_eq!(derive_provider_operational_status(false, &[]), "OFFLINE");
        assert_eq!(
            derive_provider_operational_status(true, &["ACCEPTED", "ON_THE_WAY"]),
            "EN_ROUTE"
        );
        assert_eq!(
            derive_provider_operational_status(true, &["INSPECTING"]),
            "INSPECTING"
        );
        assert_eq!(
            derive_provider_operational_status(false, &["IN_PROGRESS"]),
            "ON_JOB"
        );
    }
}
