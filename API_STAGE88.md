# API Stage 88

## Scope

- Complete CP-101: lifecycle, dict, resume-pool, and recommendation refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/lifecycle-dict-pool-smoke.ps1
```

## Result

- Job lifecycle passed with `changeStatusCode=200`, `changedStatus=PAUSED`, `urgentFlag=1`.
- Candidate job list hid the paused job: `candidateCanSeePausedJob=false`.
- Dict CRUD and refresh passed.
- Resume pool and recommendation passed with `poolSearchCode=200`, `recommendCode=200`, `recommendCount=3`.

## Next Focus

- CP-102 should refresh quick-apply duplicate and interview evaluation persistence evidence.
