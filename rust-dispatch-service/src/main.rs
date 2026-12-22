mod config;
mod geo;
mod handlers;
mod models;

use std::net::SocketAddr;

use axum::{
    extract::{Request, State},
    http::{HeaderName, HeaderValue, Method, StatusCode},
    middleware::{self, Next},
    response::Response,
    routing::{get, post},
    Json, Router,
};
use sqlx::mysql::MySqlPoolOptions;
use subtle::ConstantTimeEq;
use tower_http::{cors::CorsLayer, trace::TraceLayer};
use tracing_subscriber::{layer::SubscriberExt, util::SubscriberInitExt};

use crate::{
    config::AppConfig,
    handlers::{
        get_active_providers, get_heatmap, get_hourly_volume, get_nearby_providers, health_check,
        trigger_dispatch_wave, AppState,
    },
    models::ErrorBody,
};

async fn require_internal_secret(
    State(state): State<AppState>,
    req: Request,
    next: Next,
) -> Result<Response, (StatusCode, Json<ErrorBody>)> {
    let provided = req
        .headers()
        .get("x-internal-secret")
        .and_then(|v| v.to_str().ok())
        .unwrap_or("");

    let expected_bytes = state.internal_secret.as_bytes();
    let provided_bytes = provided.as_bytes();
    let authorized =
        expected_bytes.len() == provided_bytes.len() && bool::from(expected_bytes.ct_eq(provided_bytes));

    if !authorized {
        return Err((
            StatusCode::UNAUTHORIZED,
            Json(ErrorBody {
                error: "Missing or invalid X-Internal-Secret header".to_string(),
            }),
        ));
    }

    Ok(next.run(req).await)
}

#[tokio::main]
async fn main() -> Result<(), Box<dyn std::error::Error>> {
    tracing_subscriber::registry()
        .with(tracing_subscriber::EnvFilter::try_from_default_env().unwrap_or_else(|_| "info".into()))
        .with(tracing_subscriber::fmt::layer())
        .init();

    let cfg = AppConfig::from_env()?;
    let pool = MySqlPoolOptions::new()
        .max_connections(16)
        .connect(&cfg.database_url)
        .await?;

    let state = AppState {
        db: pool,
        internal_secret: cfg.internal_secret.clone(),
    };

    let allowed_origin = HeaderValue::from_str(&cfg.allowed_origin)
        .unwrap_or_else(|_| HeaderValue::from_static("http://localhost:8000"));

    let cors = CorsLayer::new()
        .allow_origin(allowed_origin)
        .allow_methods([Method::GET, Method::POST])
        .allow_headers([
            HeaderName::from_static("content-type"),
            HeaderName::from_static("x-internal-secret"),
        ]);

    let protected_dispatch_routes = Router::new()
        .route("/api/v1/dispatch/nearby", get(get_nearby_providers))
        .route("/api/v1/dispatch/heatmap", get(get_heatmap))
        .route("/api/v1/dispatch/hourly-volume", get(get_hourly_volume))
        .route("/api/v1/dispatch/active-providers", get(get_active_providers))
        .route("/api/v1/dispatch/waves", post(trigger_dispatch_wave))
        .route_layer(middleware::from_fn_with_state(
            state.clone(),
            require_internal_secret,
        ));

    let app = Router::new()
        .route("/health", get(health_check))
        .merge(protected_dispatch_routes)
        .with_state(state)
        .layer(cors)
        .layer(TraceLayer::new_for_http());

    let addr: SocketAddr = format!("{}:{}", cfg.host, cfg.port).parse()?;
    tracing::info!("Mosta'jel Rust Dispatch Service listening on http://{}", addr);

    let listener = tokio::net::TcpListener::bind(addr).await?;
    axum::serve(listener, app).await?;
    Ok(())
}
