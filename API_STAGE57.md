# API Stage 57

## Scope

- Complete CP-70: contract review refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/api-contract-matrix-smoke.ps1
```

## Result

- contract snapshot review:
  - `ok=true`
  - `endpointCount=93`
  - `endpointDelta=0`
  - `duplicateCount=0`
  - `rolePolicyCount=6`
- contract matrix:
  - `endpointCount=93`
  - `sourceMappingCount=93`
  - `duplicateCount=0`
  - `unknownMethodCount=0`
  - `missingRoleCount=0`
