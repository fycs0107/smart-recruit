# API Stage 112

## Scope

- Complete CP-125: core flow and negative contract refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1
```

## Result

- Negative contract smoke passed with `badRequestCode=400`, `forbiddenCode=403`, `notFoundCode=404`, `conflictCode=409`, `copilotCode=200`.
- Core flow passed with login, candidate jobs, job list, dashboard, move, my-list, and kanban all returning `200`.
- Core readback returned `timelineCount=3`, `myListCount=1`.

## Next Focus

- CP-126 should refresh interview schedule/reminder and HC approval evidence.
