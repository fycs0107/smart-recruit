# Frontend/Backend Joint-Test Execution CP-61 (2026-06-02)

## Scope

- Steps covered: 1-4 from `FRONTEND_JOINT_TEST_RUN_ORDER.md`
- Areas:
  1. Login and Session
  2. Dashboard Summary
  3. Resume OCR and AI Parse
  4. Candidate Job and Apply

## Baseline

```powershell
powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1
```

Result:

- `ok=true`
- `total=4`
- `passed=4`
- `seedReady=true`
- `backendReady=true`
- `contractReady=true`
- `healthReady=true`

## Evidence Results

| Step | Area | Command | Result | Key Signal |
| --- | --- | --- | --- | --- |
| 1 | Login and Session | `scripts/backend-process-guard-smoke.ps1` | passed | `ok=true`, `isCurrentWorkspace=true`, `ready=true` |
| 2 | Dashboard Summary | `scripts/dashboard-smoke.ps1` | passed | all dashboard codes `200`, `jobFunnelRows=4`, `agingRows=4` |
| 3 | Resume OCR and AI Parse | `scripts/ai-health-check.ps1` | passed | `statusCode=200`, `hasChoices=true`, `durationMs=927` |
| 4 | Candidate Job and Apply | `scripts/smoke-test-core.ps1` | passed | `loginCode=200`, `candidateJobsCode=200`, `jobListCode=200`, `kanbanCode=200` |

## Notes For Frontend

- No backend mismatch was found in steps 1-4 evidence commands.
- The candidate/apply evidence command used existing `applicationId=5` and returned `fromStatus=REJECTED`, `targetStatus=REJECTED`.
- Use `FRONTEND_TRIAGE_BOARD.md` row `FE-004` if frontend needs explicit duplicate apply behavior validated during browser testing.
