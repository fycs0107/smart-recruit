# API Stage 77

## Scope

- Complete CP-90: seed reset and post-seed readiness refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/seed-reset-verify-smoke.ps1 -ApplySeed 1
powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1
```

## Result

- Seed reset verification passed with `requiredAccountsPresent=true`, `coreTablesReady=true`, `checkedTables=15`.
- Post-seed readiness passed with `total=4`, `passed=4`; seed/backend/contract/health flags were all ready.

## Next Focus

- CP-91 should refresh API contract artifacts and snapshot review.
