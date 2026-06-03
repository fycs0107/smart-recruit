# API Stage 58

## Scope

- Complete CP-71: dedicated evidence refresh for quick apply duplicate and interview evaluation persistence.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/quick-apply-duplicate-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/interview-evaluation-smoke.ps1
```

## Result

- quick apply duplicate:
  - `ok=true`
  - `firstApplyCode=200`
  - `applicationId=100`
  - `duplicateApplyCode=409`
  - `createdInMyList=true`
- interview evaluation persistence:
  - `ok=true`
  - `evaluateCode=200`
  - `evaluationId=100`
  - `hasAiSuggestion=true`
  - `latestEvaluationId=100`
  - `listedEvaluationFound=true`
