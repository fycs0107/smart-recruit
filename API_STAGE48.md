# API Stage 48

## Scope

- Complete CP-61:
  - execute frontend/backend joint-test backend evidence steps 1-4
  - cover login/session, dashboard, AI connectivity, and candidate job/apply evidence commands

## New Artifact

- `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP61_2026-06-02.md`

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/dashboard-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/ai-health-check.ps1
powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1
```

## Result

- readiness baseline:
  - `ok=true`
  - `total=4`
  - `passed=4`
- step 1 login/session guard:
  - `ok=true`
  - `isCurrentWorkspace=true`
  - `ready=true`
- step 2 dashboard:
  - all dashboard smoke codes returned `200`
  - row counts were non-null for funnel, leaderboard, dispersion, offer ranking, and aging buckets
- step 3 AI connectivity:
  - `ok=true`
  - `statusCode=200`
  - `hasChoices=true`
- step 4 candidate/apply evidence:
  - `loginCode=200`
  - `candidateJobsCode=200`
  - `jobListCode=200`
  - `moveCode=200`
  - `kanbanCode=200`

## Observation

- `scripts/smoke-test-core.ps1` currently reuses existing `applicationId=5` with `fromStatus=REJECTED`.
- CP-64 should add a dedicated quick-apply duplicate evidence smoke if frontend testing needs an explicit `409` proof for duplicate apply.
