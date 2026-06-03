# API Stage 81

## Scope

- Complete CP-94: AI connectivity and dashboard refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/ai-health-check.ps1
powershell -ExecutionPolicy Bypass -File scripts/java-deepseek-connectivity.ps1
powershell -ExecutionPolicy Bypass -File scripts/dashboard-smoke.ps1
```

## Result

- Shell AI health passed with `ok=true`, `statusCode=200`, `hasChoices=true`.
- Java DeepSeek connectivity passed with `ok=true`, `statusCode=200`.
- Dashboard smoke passed with all endpoint codes `200`.

## Next Focus

- CP-95 should refresh offer, onboarding, and talent-pool focused smoke evidence.
