# Dashboard Analytics API Index

This index lists all `/sys/dashboard/*` analytics endpoints and their dependency level.

## Auth Rule

All endpoints below require HR/Admin:

- `role_type = 1` (Admin)
- `role_type = 2` (HR)

## Endpoints

1. `GET /sys/dashboard/summary`
- Purpose: global counts + status overview
- Dependency: internal DB only

2. `GET /sys/dashboard/interviewStats`
- Purpose: interview score dimension averages
- Dependency: internal DB only

3. `GET /sys/dashboard/jobFunnel?limit=10`
- Purpose: per-job application funnel + avg match score
- Dependency: internal DB only

4. `GET /sys/dashboard/conversionMetrics`
- Purpose: overall stage conversion snapshot
- Dependency: internal DB only

5. `GET /sys/dashboard/interviewerLeaderboard?limit=10`
- Purpose: interviewer activity and average scoring profile
- Dependency: internal DB only

6. `GET /sys/dashboard/interviewerScoreDispersion?limit=10`
- Purpose: interviewer score volatility view
- Dependency: internal DB only

7. `GET /sys/dashboard/jobOfferConversionRanking?limit=10`
- Purpose: job-level offer conversion ranking
- Dependency: internal DB only

8. `GET /sys/dashboard/offerQualitySummary`
- Purpose: offer/reject balance and active pipeline snapshot
- Dependency: internal DB only

9. `GET /sys/dashboard/applicationAgingBuckets`
- Purpose: aging bucket monitoring for stale applications
- Dependency: internal DB only

## Notes

- Dashboard APIs do **not** depend on DeepSeek runtime.
- They remain available even when AI endpoints (`generateCopilot`, `interview/evaluate`) return `503`.
