# Dedicated Evidence Refresh CP-85 (2026-06-02)

## Scope

- Refresh the dedicated frontend-joint-test evidence commands for candidate apply and interview evaluation.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/quick-apply-duplicate-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/interview-evaluation-smoke.ps1
```

## Evidence

| Check | Result |
| --- | --- |
| Quick apply login/jobs/recommend | `loginCode=200`, `jobsCode=200`, `recommendCode=200` |
| Quick apply create | `firstApplyCode=200`, `applicationId=100`, `applicationStatus=APPLIED` |
| Quick apply duplicate | `duplicateApplyCode=409`, `createdInMyList=true` |
| Interview evaluation create | `evaluateCode=200`, `evaluationId=100` |
| Interview evaluation readback | `hasAiSuggestion=true`, `latestEvaluationId=100`, `listedEvaluationFound=true` |

## Notes

- MySQL printed the expected command-line password warning during seed reset.
