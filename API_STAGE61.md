# API Stage 61

## Scope

- Complete CP-74: negative contract refresh.

## Command

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1
```

## Result

- `adminLoginCode=200`
- `candidateLoginCode=200`
- `badRequestCode=400`
- `forbiddenCode=403`
- `notFoundCode=404`
- `conflictCode=409`
- `copilotCode=200`
- `copilotStrict503=0`
