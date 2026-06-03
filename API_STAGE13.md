# API Stage 13

## Scope

- Add HR analytics drill-down for conversion and interviewer activity.

## New APIs

### 1) Conversion Metrics

- `GET /sys/dashboard/conversionMetrics`
- Auth: HR/Admin
- Returns:
  - `totalApplications`
  - `statusCount` by `{APPLIED, SCREENING, INTERVIEW, OFFERED, REJECTED}`
  - `funnelRate` (`screeningRate`, `interviewRate`, `offerRate`, `rejectRate`, in percentage)

### 2) Interviewer Leaderboard

- `GET /sys/dashboard/interviewerLeaderboard?limit=10`
- Auth: HR/Admin
- Returns top N by:
  1. `evaluationCount` desc
  2. `avgOverallScore` desc
  3. `interviewerUserId` asc
- Row fields:
  - `interviewerUserId`, `interviewerName`
  - `evaluationCount`
  - `avgTechnicalScore`
  - `avgCommunicationScore`
  - `avgPotentialScore`
  - `avgOverallScore`

## Internal Service

- Added `DashboardAnalyticsService` methods:
  - `conversionMetrics()`
  - `interviewerLeaderboard(limit)`

## Verification

- `mvnw.cmd -q -DskipTests compile` passed.
- Endpoint checks:
  - `GET /sys/dashboard/conversionMetrics` -> `code=200`
  - `GET /sys/dashboard/interviewerLeaderboard?limit=5` -> `code=200`
