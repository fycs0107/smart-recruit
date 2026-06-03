# API Stage 62

## Scope

- Complete CP-75: AI connectivity refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/ai-health-check.ps1
powershell -ExecutionPolicy Bypass -File scripts/java-deepseek-connectivity.ps1
```

## Result

- shell AI health:
  - `ok=true`
  - `statusCode=200`
  - `hasChoices=true`
- Java DeepSeek connectivity:
  - `ok=true`
  - `statusCode=200`
