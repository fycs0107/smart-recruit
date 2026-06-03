# API Stage 101

## Scope

- Complete CP-114: core flow and negative contract refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1
```

## Result

- Negative contract smoke passed with `400/403/404/409`, `copilotCode=200`.
- Core flow passed with dashboard, move, timeline, myList, and kanban returning `200`.

## Next Focus

- CP-115 should refresh interview schedule/reminder and HC approval evidence.
