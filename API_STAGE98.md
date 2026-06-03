# API Stage 98

## Scope

- Complete CP-111: lifecycle, dict, resume-pool, and recommendation refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/lifecycle-dict-pool-smoke.ps1
```

## Result

- Job lifecycle passed with `changedStatus=PAUSED`, `urgentFlag=1`.
- Candidate visibility passed with `candidateCanSeePausedJob=false`.
- Dict CRUD/refresh, resume pool, and recommendation all returned `200`.

## Next Focus

- CP-112 should refresh dedicated quick-apply and interview evaluation evidence.
