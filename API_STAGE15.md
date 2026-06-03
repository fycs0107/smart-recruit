# API Stage 15

## Scope

- Add pipeline health monitoring endpoints for offer quality and application aging.

## New APIs

### 1) Offer Quality Summary

- `GET /sys/dashboard/offerQualitySummary`
- Auth: HR/Admin
- Response fields:
  - `totalApplications`
  - `offeredCount`, `rejectedCount`, `interviewCount`, `screeningCount`
  - `offerRate`, `rejectRate`
  - `offerRejectDelta`
  - `activePipelineCount`

### 2) Application Aging Buckets

- `GET /sys/dashboard/applicationAgingBuckets`
- Auth: HR/Admin
- Response:
  - `rows` with bucket counts:
    - `0-3d`
    - `4-7d`
    - `8-14d`
    - `15d+`

## Internal Changes

- Extended `DashboardAnalyticsService`:
  - `offerQualitySummary()`
  - `applicationAgingBuckets()`

## Verification

- `mvnw.cmd -q -DskipTests compile` passed.
- Endpoint checks:
  - `GET /sys/dashboard/offerQualitySummary` -> `code=200`
  - `GET /sys/dashboard/applicationAgingBuckets` -> `code=200`
