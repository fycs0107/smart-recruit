# API Stage 12

## Scope

- Add HR analytics APIs independent from external AI dependency.
- Provide drill-down visibility for interview quality and job funnel conversion.

## New APIs

### 1) Interview Dimension Stats

- `GET /sys/dashboard/interviewStats`
- Auth: HR/Admin
- Response fields:
  - `evaluationCount`
  - `avgTechnicalScore`
  - `avgCommunicationScore`
  - `avgPotentialScore`
  - `avgOverallScore`

### 2) Job Funnel Stats

- `GET /sys/dashboard/jobFunnel?limit=10`
- Auth: HR/Admin
- Response fields per row:
  - `jobPostId`, `jobTitle`
  - `applicationCount`
  - `appliedCount`, `screeningCount`, `interviewCount`, `offeredCount`, `rejectedCount`
  - `avgMatchScore`

## Internal Refactor

- Added `DashboardAnalyticsService` for analytics aggregation.
- `DashboardController` remains thin and only handles permission + parameter shape.

## Verification

- `mvnw.cmd -q -DskipTests compile` passed.
- `GET /sys/dashboard/interviewStats` returned `code=200`.
- `GET /sys/dashboard/jobFunnel?limit=5` returned `code=200`.
