# API Stage 79

## Scope

- Complete CP-92: core flow and negative contract refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1
```

## Result

- Negative contract smoke passed with `400/403/404/409` and `copilotCode=200`.
- Core smoke passed with login/jobs/dashboard/move/timeline/myList/kanban returning `200`.

## Next Focus

- CP-93 should refresh interview schedule, reminder, and HC approval evidence.
