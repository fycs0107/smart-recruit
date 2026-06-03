# Frontend/Backend Joint-Test Execution CP-64 (2026-06-02)

## Scope

- Consolidate the first execution pass after CP-61 through CP-63.
- Close two dedicated evidence gaps:
  - Candidate quick-apply duplicate behavior returns `409`.
  - Interview evaluation persists and is readable from detail/list endpoints.

## Baseline

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1
```

Result:

- `ok=true`
- `port=8080`
- `isCurrentWorkspace=true`
- `ready=true`

## Evidence Results

| Area | Command | Result | Key Signal |
| --- | --- | --- | --- |
| Candidate Job and Apply | `scripts/quick-apply-duplicate-smoke.ps1` | passed | `firstApplyCode=200`, `applicationId=100`, `duplicateApplyCode=409`, `createdInMyList=true` |
| Interview Evaluation | `scripts/interview-evaluation-smoke.ps1` | passed | `evaluateCode=200`, `evaluationId=100`, `hasAiSuggestion=true`, `latestEvaluationId=100`, `listedEvaluationFound=true` |
| Joint-Test Run Order | `scripts/frontend-joint-test-order.ps1 -Step 4/-Step 5/-Step 7` | passed | Step 4 and Step 7 now use dedicated evidence scripts; Step 5 remains core kanban |
| Joint-Test Order Smoke | `scripts/frontend-joint-test-order-smoke.ps1` | passed | `ok=true`, `total=12` |

## Notes For Frontend

- Use `scripts/quick-apply-duplicate-smoke.ps1` for `FE-004` duplicate apply triage.
- Use `scripts/interview-evaluation-smoke.ps1` for `FE-007` evaluation save/read triage.
- `scripts/interview-evaluation-smoke.ps1` depends on DeepSeek because the backend inserts an evaluation only after AI suggestion generation succeeds. If this smoke returns an upstream `503`, run `scripts/ai-health-check.ps1` before filing an application bug.
- No backend mismatch was found while closing the CP-64 evidence gaps.
