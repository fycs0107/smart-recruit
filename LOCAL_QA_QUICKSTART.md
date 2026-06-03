# Local QA Quickstart

This is the shortest path from local backend startup to first-round frontend joint testing.

## Shortest Path

1. Confirm the backend process is the current workspace:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1
```

2. Reset seed data and verify backend readiness:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1
```

3. Review the contract snapshot for endpoint or role drift:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review-smoke.ps1
```

4. Print the frontend joint-test order:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order.ps1
```

## If Something Fails

- old backend or port mismatch:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard.ps1 -Restart 1
```

- seed/data mismatch:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/seed-reset-verify-smoke.ps1 -ApplySeed 1
```

- contract code mismatch:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1
```

- endpoint/role drift:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review.ps1
```

- full backend readiness:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-health-bundle.ps1
```

## Frontend Joint-Test Files

- `FRONTEND_BACKEND_PREP_PASS_2026-06-02.md`
- `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP61_2026-06-02.md`
- `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP62_2026-06-02.md`
- `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP63_2026-06-02.md`
- `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP64_2026-06-02.md`
- `FRONTEND_BROWSER_JOINT_TEST_CP65_2026-06-02.md`
- `FRONTEND_JOINT_TEST_RUN_ORDER.md`
- `FRONTEND_JOINT_TEST_CHECKLIST.md`
- `FRONTEND_TRIAGE_BOARD.md`
- `FRONTEND_ISSUE_TEMPLATES.md`
- `QA_DRY_RUN_EVIDENCE_2026-06-02.md`

## Latest Prep Pass Evidence

- CP-60 evidence: `FRONTEND_BACKEND_PREP_PASS_2026-06-02.md`
- prep pass signals:
  - backend guard `ok=true`
  - post-seed readiness `passed=4/4`
  - contract review `endpointDelta=0`, `duplicateCount=0`, `missingRoleCount=0`
  - joint-test order `total=12`
- execution pass signals:
  - CP-61 steps 1-4 evidence passed
  - CP-62 steps 5-8 evidence passed after offer-flow repeatability fix
  - CP-63 steps 9-12 evidence passed
  - CP-64 dedicated evidence gaps passed:
    - quick apply duplicate `409`
    - interview evaluation persistence
  - CP-65 browser target discovery:
    - no current smart-recruit frontend target found
    - triage row `FE-013` tracks the missing frontend URL
  - CP-66 browser session/apply preflight:
    - backend and duplicate-apply evidence ready
    - real UI run still requires `-FrontendUrl`
  - CP-67 frontend URL retry:
    - `http://localhost:5173` is not reachable
    - `FE-013` remains open
  - CP-68 browser-track handoff:
    - browser UI checkpoints are paused while `FE-013` is open
    - resume with `scripts/frontend-browser-session-preflight.ps1 -FrontendUrl <frontend-url>`
  - CP-69 through CP-73 backend-side refresh:
    - backend readiness `passed=4/4`
    - contract endpoint count `93`, duplicate contracts `0`
    - dedicated quick apply duplicate `409`
    - full regression `passed=7/7`
  - CP-74 through CP-78 backend-side refresh:
    - negative contract codes `400/403/404/409`
    - shell and Java AI connectivity `200`
    - dashboard endpoints `200`
    - offer idempotency second run `409`
  - CP-79 through CP-83 backend-side refresh:
    - compile gate passed
    - contract artifacts refreshed at `endpointCount=93`
    - full regression with negative guard `passed=3/3`
    - backend health bundle `passed=3/3`
  - CP-84 through CP-88 backend-side refresh:
    - post-seed readiness `passed=4/4`
    - quick apply duplicate `409`
    - interview evaluation persistence readback
    - AI shell/Java connectivity `200`
    - dashboard endpoint codes `200`
    - offer/onboarding/talent focused smoke passed
    - browser preflight remains blocked until `FrontendUrl` is provided
  - CP-89 through CP-98 backend-side refresh:
    - backend guard ready, browser target still blocked by missing `FrontendUrl`
    - seed/readiness `passed=4/4`
    - contract artifacts refreshed at `endpointCount=93`
    - core flow and negative contracts passed
    - interview schedule/reminder/HC passed
    - AI shell/Java connectivity `200`
    - dashboard endpoint codes `200`
    - offer/onboarding/talent focused smoke passed
    - full regression with negative guard `passed=3/3`
    - backend health bundle `passed=3/3`
  - CP-99 through CP-108 backend-side refresh:
    - frontend run order `total=12`
    - browser preflight still blocked by missing `FrontendUrl`
    - seed/readiness `passed=4/4`
    - lifecycle/dict/pool/recommendation support modules passed
    - quick apply duplicate `409`
    - interview evaluation persistence readback
    - contract artifacts refreshed at `endpointCount=93`
    - core flow and negative contracts passed
    - interview schedule/reminder/HC passed
    - AI shell/Java connectivity `200`
    - dashboard endpoint codes `200`
    - full regression with negative guard `passed=3/3`
    - backend health bundle `passed=3/3`
  - CP-109 through CP-118 backend-side refresh:
    - frontend run order `total=12`
    - browser preflight still blocked by missing `FrontendUrl`
    - seed/readiness `passed=4/4`
    - lifecycle/dict/pool/recommendation support modules passed
    - quick apply duplicate `409`
    - interview evaluation persistence readback
    - contract artifacts refreshed at `endpointCount=93`
    - core flow and negative contracts passed
    - interview schedule/reminder/HC passed
    - offer/onboarding/talent focused smoke passed
    - AI shell/Java connectivity `200`
    - dashboard endpoint codes `200`
    - full regression with negative guard `passed=3/3`
    - backend health bundle `passed=3/3`
  - CP-119 resume gate refresh:
    - backend guard `ready=true`
    - contract snapshot `endpointCount=93`, `endpointDelta=0`
    - browser preflight still blocked by missing `FrontendUrl`
  - CP-120 through CP-129 backend-side refresh:
    - frontend run order `total=12`
    - browser preflight still blocked by missing `FrontendUrl`
    - seed/readiness `passed=4/4`
    - lifecycle/dict/pool/recommendation support modules passed
    - quick apply duplicate `409`
    - interview evaluation persistence readback
    - contract artifacts refreshed at `endpointCount=93`
    - core flow and negative contracts passed
    - interview schedule/reminder/HC passed
    - offer/onboarding/talent focused smoke passed
    - AI shell/Java connectivity `200`
    - dashboard endpoint codes `200`
    - full regression with negative guard `passed=3/3`
    - backend health bundle `passed=3/3`
  - CP-130 through CP-159 backend-side refresh:
    - three full maintenance cycles completed
    - frontend run order `total=12` in each cycle
    - browser preflight still blocked by missing `FrontendUrl`
    - seed/readiness `passed=4/4` in each cycle
    - quick apply duplicate `409`
    - contract artifacts stayed at `endpointCount=93`
    - negative contracts `400/403/404/409`
    - full regression with negative guard `passed=3/3`
    - backend health bundle `passed=3/3`

## Standard Recovery Order

If the test environment feels polluted, use this exact order:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard.ps1 -Restart 1
powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1
powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order.ps1
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-target-discovery-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight-smoke.ps1
```
