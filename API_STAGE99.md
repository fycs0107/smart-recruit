# API Stage 99

## Scope

- Complete CP-112: dedicated quick-apply and interview-evaluation evidence refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/quick-apply-duplicate-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/interview-evaluation-smoke.ps1
```

## Result

- Quick apply duplicate passed with `duplicateApplyCode=409`, `createdInMyList=true`.
- Interview evaluation persistence passed with `evaluationId=100`, `latestEvaluationId=100`, `listedEvaluationFound=true`.

## Next Focus

- CP-113 should refresh contract artifacts and snapshot review.
