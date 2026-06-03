# API Stage 44

## Scope

- Complete CP-57:
  - add a post-seed backend readiness bundle
  - run seed verification, backend process guard, contract negative smoke, and backend health bundle in one sequence

## New Artifacts

- `scripts/post-seed-readiness-bundle.ps1`
- `scripts/post-seed-readiness-bundle-smoke.ps1`

## Commands

Optional current-state check without applying seed. Use this only when the database is already known to be clean:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 0
```

Standard frontend-test readiness command. Apply seed and verify full readiness:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1
```

## Bundle Steps

1. `scripts/seed-reset-verify-smoke.ps1`
2. `scripts/backend-process-guard-smoke.ps1`
3. `scripts/contract-negative-smoke.ps1`
4. `scripts/backend-health-bundle.ps1 -ResetSeed 0`

## Verification

- RED:
  - smoke failed while `scripts/post-seed-readiness-bundle.ps1` was missing
- GREEN:
  - `-ApplySeed 0` passed
  - `-ApplySeed 1` passed
  - `total=4`
  - `passed=4`
  - all readiness flags true
