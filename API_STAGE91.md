# API Stage 91

## Scope

- Complete CP-104: core flow and negative contract refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1
```

## Result

- Negative contract smoke passed with `badRequestCode=400`, `forbiddenCode=403`, `notFoundCode=404`, `conflictCode=409`, `copilotCode=200`.
- Core flow passed with login/jobs/dashboard/move/timeline/myList/kanban returning `200`.

## Next Focus

- CP-105 should refresh interview schedule/reminder and HC approval evidence.
