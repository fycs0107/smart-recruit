# API Stage 16

## Scope

- Data-scale readiness optimization for dashboard status-based metrics.

## Optimization

### Status Count Aggregation Moved to SQL

- Added mapper query:
  - `BizApplicationMapper.selectStatusCounts()`
  - SQL: `SELECT status, COUNT(*) FROM biz_application GROUP BY status`

### Updated Service Paths

- `DashboardAnalyticsService.conversionMetrics()`
- `DashboardAnalyticsService.offerQualitySummary()`

Both now load grouped counts from DB and avoid full-list status scans for these two endpoints.

## Benefit

- Lower memory and CPU use in app service for status-summary endpoints.
- Better scalability when `biz_application` grows.

## Verification

- `mvnw.cmd -q -DskipTests compile` passed.
- Endpoint checks:
  - `GET /sys/dashboard/conversionMetrics` -> `code=200`
  - `GET /sys/dashboard/offerQualitySummary` -> `code=200`
