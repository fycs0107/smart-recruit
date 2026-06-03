# API Stage 10

## Scope

- Consolidate request pagination validation.
- Continue controller slimming for job query path.
- Add resilience and verification utilities around external DeepSeek dependency.

## Changes

### 1) Common Pagination/Limit Utility

- Added `PageRequestUtil`:
  - `normalize(pageNo, pageSize)` for standard page requests
  - `normalizeLimit(limit, defaultLimit, maxLimit)` for top-N endpoints

Updated endpoints:

- `GET /sys/candidate/jobs`
- `GET /sys/application/myList`
- `GET /sys/job/list`
- `GET /sys/job/matchTop/{jobPostId}`

### 2) Job Query Service Extraction

- Added `JobQueryService`:
  - DB-side pagination for job list
  - batched resume loading for match-top endpoint
- `JobPostController` now delegates list/match queries to service layer.

### 3) DeepSeek Resilience

- `AIResumeUtil` now retries DeepSeek requests with backoff (3 attempts).
- When retries are exhausted, returns business code `503` via `BizException`.
- Added runtime verification script:
  - `scripts/ai-health-check.ps1`
  - `scripts/java-deepseek-connectivity.ps1`

### 4) Smoke Strategy Split

- Added core smoke script that excludes AI endpoints:
  - `scripts/smoke-test-core.ps1`
- Full script remains:
  - `scripts/smoke-test.ps1`

## Operational Notes

- In current local environment, business core chain is stable.
- AI chain may still fail due Java outbound connectivity to DeepSeek.
- Use:
  1. `ai-health-check.ps1` for endpoint accessibility
  2. `smoke-test-core.ps1` for business-regression baseline
  3. `smoke-test.ps1` for full-chain validation when AI path is healthy
