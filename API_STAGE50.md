# API Stage 50

## Scope

- Complete CP-63:
  - execute frontend/backend joint-test backend evidence steps 9-12
  - cover onboarding, talent pool, HC approval, and contract negative cases

## New Artifact

- `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP63_2026-06-02.md`

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1
powershell -ExecutionPolicy Bypass -File scripts/onboarding-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/talent-pool-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/hc-approval-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1
```

## Result

- readiness baseline:
  - `ok=true`
  - `total=4`
  - `passed=4`
- onboarding:
  - `submitCode=200`
  - `verifyCode=200`
  - `detailStatus=VERIFIED`
- talent pool:
  - `upsertCode=200`
  - `blacklistStatus=BLACKLISTED`
  - `removeStatus=RESERVE`
- HC approval:
  - `createCode=200`
  - `approve2Status=APPROVED`
  - `detailStatus=APPROVED`
- contract negative cases:
  - `badRequestCode=400`
  - `forbiddenCode=403`
  - `notFoundCode=404`
  - `conflictCode=409`
  - `copilotCode=200`

## Next Focus

- CP-64 should consolidate the first execution pass and close evidence-command gaps:
  - dedicated quick-apply duplicate `409` smoke
  - dedicated interview evaluation persistence smoke
