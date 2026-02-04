# Observability Demo (Spring Boot + Kotlin)

Practice project for hands-on observability with Prometheus, Grafana, and Micrometer.

## Stack
- Spring Boot 3 (Kotlin)
- Micrometer + Prometheus registry
- Grafana (dashboards + alert rules)
- Docker Compose (app + Prometheus + Grafana)

## Endpoints
- `GET /api/fast` — fast response
- `GET /api/slow` — slow response, sometimes returns 500
- `GET /actuator/prometheus` — Prometheus scrape endpoint

## How to run

### 1) Build app jar
```bash
./gradlew bootJar
```

### 2) Start stack
```bash
docker compose up -d
```

### 3) Open UIs
- Grafana: `http://localhost:3000` (admin/admin)
- Prometheus: `http://localhost:9090`

## Grafana provisioning
Datasource is provisioned with a fixed UID (`prometheus`) so dashboards/alerts stay stable across re-imports.

File:
```
grafana/provisioning/datasources/prometheus.yml
```

## Dashboards & Alerts
- Dashboard: `grafana/dashboards/observability-http-latency.json`
- Alert rules: `grafana/alerting/alert-rules.json`

## PromQL examples

### Latency percentiles (p50/p95/p99)
```
histogram_quantile(0.50, sum(rate(http_server_requests_seconds_bucket{uri="/api/slow"}[5m])) by (le))
histogram_quantile(0.95, sum(rate(http_server_requests_seconds_bucket{uri="/api/slow"}[5m])) by (le))
histogram_quantile(0.99, sum(rate(http_server_requests_seconds_bucket{uri="/api/slow"}[5m])) by (le))
```

### RPS
```
sum(rate(http_server_requests_seconds_count{uri="/api/slow"}[1m]))
```

### Error rate
```
(
  sum(rate(http_server_requests_seconds_count{uri="/api/slow",status=~"5.."}[5m]))
  or vector(0)
)
/
clamp_min(sum(rate(http_server_requests_seconds_count{uri="/api/slow"}[5m])), 1)
```

### SLO: % requests <= 1s
```
sum(rate(http_server_requests_seconds_bucket{uri="/api/slow",le="1.0"}[5m]))
/
sum(rate(http_server_requests_seconds_count{uri="/api/slow"}[5m]))
```

## Screenshots

![Dashboard](docs/images/dashboard.png)

![Alert rules](docs/images/alert_rules.png)

## Notes
- Grafana data is persisted via `grafana_data` volume.
