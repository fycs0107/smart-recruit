# Release Notes (CP-13 to CP-23)

Date: 2026-06-01

## Highlights

1. OCR/AI chain resilience and service-layer refactor completed.
2. Major controller slimming and query-path optimization completed.
3. Dashboard analytics expanded from basic summary to multi-dimensional HR insights.
4. External AI dependency now has explicit contract (`503`) and diagnostics tooling.

## Functional Additions

- Interview module service extraction and transactional boundary.
- Resume match and copilot services extracted.
- Candidate/application/job list query paths optimized with DB-side paging.
- New dashboard endpoints:
  - interview stats
  - job funnel
  - conversion metrics
  - interviewer leaderboard
  - interviewer score dispersion
  - job offer conversion ranking
  - offer quality summary
  - application aging buckets

## Reliability / Ops

- Added DeepSeek retry/backoff in AI utility.
- Added scripts:
  - `ai-health-check.ps1`
  - `java-deepseek-connectivity.ps1`
  - `smoke-test-core.ps1`
- Added runbook and quickstart docs.

## Contract Changes

- Upstream AI unavailability now returns `ResultDTO.code=503` via `BizException`.

## Known Constraint

- In current local environment, shell-level DeepSeek check may pass while Java runtime connectivity can still timeout.
- Core business chain remains verifiable via `smoke-test-core.ps1`.

## Suggested Next Focus

1. SQL-level aggregation for additional heavy dashboard endpoints.
2. Data export endpoint design for analytics consumption.
3. Continue requirement-driven business modules (post requirement-doc alignment).
