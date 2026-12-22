# Multi-stage build for Mosta'jel Rust Dispatch Microservice
FROM rust:1.82-slim AS builder

WORKDIR /usr/src/app
RUN apt-get update && apt-get install -y pkg-config libssl-dev && rm -rf /var/lib/apt/lists/*

COPY Cargo.toml ./
# Pre-warm dependency layer with dummy main, then replace with real sources
RUN mkdir -p src && echo "fn main() {}" > src/main.rs && cargo build --release || true
COPY src ./src
RUN touch src/main.rs && cargo build --release

FROM debian:bookworm-slim
RUN apt-get update && apt-get install -y ca-certificates libssl3 curl && rm -rf /var/lib/apt/lists/* \
    && useradd -m -u 10001 mostajel

WORKDIR /app
COPY --from=builder /usr/src/app/target/release/mostajel-dispatch-service /usr/local/bin/mostajel-dispatch-service
USER mostajel

EXPOSE 8080
HEALTHCHECK --interval=20s --timeout=5s --retries=3 CMD sh -c "curl -fsS http://127.0.0.1:${PORT:-8088}/health || exit 1"
CMD ["mostajel-dispatch-service"]
