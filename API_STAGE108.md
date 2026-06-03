# API Stage 108

## Scope

- Complete CP-121: seed reset and post-seed readiness refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/seed-reset-verify-smoke.ps1 -ApplySeed 1
powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1
```

## Result

- Seed reset verification passed with `ok=true`, `applySeed=1`, `requiredAccountsPresent=true`, `coreTablesReady=true`, `checkedTables=15`.
- Post-seed readiness passed with `total=4`, `passed=4`, and all readiness flags true.

## Next Focus

- CP-122 should refresh lifecycle, dict, resume-pool, and recommendation support evidence.
