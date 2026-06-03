# API Stage 47

## Scope

- Complete CP-60:
  - run the first frontend/backend joint-test prep pass from `LOCAL_QA_QUICKSTART.md`
  - use the CP-59 contract snapshot review output to confirm endpoint and role drift status
  - publish a prep-pass evidence artifact for frontend handoff

## New Artifact

- `FRONTEND_BACKEND_PREP_PASS_2026-06-02.md`

## Prep Pass Commands

1. Backend process guard:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1
```

2. Seed reset and readiness bundle:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1
```

3. Contract snapshot review smoke:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review-smoke.ps1
```

4. Frontend joint-test order:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order.ps1
```

5. Full contract snapshot review:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review.ps1
```

## Result

- backend process guard:
  - `ok=true`
  - `isCurrentWorkspace=true`
  - `ready=true`
- post-seed readiness:
  - `ok=true`
  - `total=4`
  - `passed=4`
  - `seedReady=true`
  - `backendReady=true`
  - `contractReady=true`
  - `healthReady=true`
- contract snapshot review:
  - `endpointCount=93`
  - `endpointDelta=0`
  - `sourceMappingCount=93`
  - `sourceMappingDelta=0`
  - `duplicateCount=0`
  - `missingRoleCount=0`
  - `rolePolicyCount=6`
- frontend joint-test order:
  - `total=12`
  - first area: `Login and Session`

## Frontend Start Signal

- Start the first-round joint test from `FRONTEND_JOINT_TEST_RUN_ORDER.md` step 1.
- Use `FRONTEND_BACKEND_PREP_PASS_2026-06-02.md` as the backend prep evidence attachment.
- File any mismatch in `FRONTEND_TRIAGE_BOARD.md` with the matching issue template from `FRONTEND_ISSUE_TEMPLATES.md`.
