# API Stage 14

## Scope

- Add process intelligence metrics for interviewer scoring stability and job offer conversion ranking.

## New APIs

### 1) Interviewer Score Dispersion

- `GET /sys/dashboard/interviewerScoreDispersion?limit=10`
- Auth: HR/Admin
- Purpose:
  - Identify interviewers with high score volatility across evaluations.
- Row fields:
  - `interviewerUserId`, `interviewerName`
  - `evaluationCount`
  - `technicalStd`, `communicationStd`, `potentialStd`
  - `overallStd`

### 2) Job Offer Conversion Ranking

- `GET /sys/dashboard/jobOfferConversionRanking?limit=10`
- Auth: HR/Admin
- Purpose:
  - Rank jobs by conversion quality from applications to offers.
- Row fields:
  - `jobPostId`, `jobTitle`
  - `applicationCount`, `interviewCount`, `offeredCount`, `rejectedCount`
  - `offerConversionRate` (percentage)

## Internal Changes

- Extended `DashboardAnalyticsService`:
  - `interviewerScoreDispersion(limit)`
  - `jobOfferConversionRanking(limit)`

## Verification

- `mvnw.cmd -q -DskipTests compile` passed.
- Endpoint checks:
  - `GET /sys/dashboard/interviewerScoreDispersion?limit=5` -> `code=200`
  - `GET /sys/dashboard/jobOfferConversionRanking?limit=5` -> `code=200`
