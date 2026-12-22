use std::env;

#[derive(Clone, Debug)]
pub struct AppConfig {
    pub host: String,
    pub port: u16,
    pub database_url: String,
    pub internal_secret: String,
    pub allowed_origin: String,
}

impl AppConfig {
    pub fn from_env() -> Result<Self, String> {
        let _ = dotenvy::dotenv();

        let host = env::var("RUST_DISPATCH_HOST").unwrap_or_else(|_| "0.0.0.0".to_string());
        let port = env::var("PORT")
            .ok()
            .filter(|v| !v.trim().is_empty())
            .or_else(|| env::var("RUST_DISPATCH_PORT").ok())
            .unwrap_or_else(|| "8088".to_string())
            .parse::<u16>()
            .map_err(|_| "PORT / RUST_DISPATCH_PORT must be a valid u16 port".to_string())?;

        let database_url = env::var("DATABASE_URL")
            .map_err(|_| "DATABASE_URL is required to connect to mostajel_db".to_string())?;

        let internal_secret = env::var("INTERNAL_SERVICE_SECRET").unwrap_or_default();
        if internal_secret.trim().len() < 16 {
            return Err(
                "INTERNAL_SERVICE_SECRET must be configured with at least 16 characters".to_string(),
            );
        }

        let allowed_origin =
            env::var("ALLOWED_ORIGIN").unwrap_or_else(|_| "http://localhost:8000".to_string());

        Ok(Self {
            host,
            port,
            database_url,
            internal_secret,
            allowed_origin,
        })
    }
}
