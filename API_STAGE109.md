# API Stage 109

## Scope

- Complete CP-122: lifecycle, dict, resume-pool, and recommendation support refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/lifecycle-dict-pool-smoke.ps1
```

## Result

- Job lifecycle passed with `changeStatusCode=200`, `changedStatus=PAUSED`, `urgentFlag=1`.
- Candidate visibility stayed correct with `candidateCanSeePausedJob=false`.
- Dict CRUD and refresh returned `200`.
- Resume pool and recommendation returned `poolSearchCode=200`, `recommendCode=200`, `recommendCount=3`.

## Next Focus

- CP-123 should refresh quick-apply duplicate and interview-evaluation persistence evidence.
