# API Stage 51

## Scope

- Complete CP-64:
  - consolidate the first frontend/backend evidence execution pass
  - add dedicated quick-apply duplicate `409` evidence
  - add dedicated interview evaluation persistence evidence
  - point run-order and triage-board evidence commands to the dedicated scripts

## New Artifacts

- `scripts/quick-apply-duplicate-smoke.ps1`
- `scripts/interview-evaluation-smoke.ps1`
- `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP64_2026-06-02.md`

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/quick-apply-duplicate-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/interview-evaluation-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order.ps1 -Step 4
powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order.ps1 -Step 5
powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order.ps1 -Step 7
powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order-smoke.ps1
```

## Result

- backend guard:
  - `ok=true`
  - `isCurrentWorkspace=true`
  - `ready=true`
- quick-apply duplicate:
  - `loginCode=200`
  - `jobsCode=200`
  - `recommendCode=200`
  - `firstApplyCode=200`
  - `applicationId=100`
  - `duplicateApplyCode=409`
  - `createdInMyList=true`
- interview evaluation persistence:
  - `loginCode=200`
  - `evaluateCode=200`
  - `evaluationId=100`
  - `hasAiSuggestion=true`
  - `latestEvaluationId=100`
  - `listCode=200`
  - `listedEvaluationFound=true`
- run order:
  - Step 4 uses `scripts/quick-apply-duplicate-smoke.ps1`
  - Step 5 remains on `scripts/smoke-test-core.ps1`
  - Step 7 uses `scripts/interview-evaluation-smoke.ps1`
  - checklist smoke returned `ok=true`, `total=12`

## Next Focus

- CP-65 should begin browser-side frontend joint testing against the updated evidence commands and keep any UI/API mismatch in `FRONTEND_TRIAGE_BOARD.md`.
