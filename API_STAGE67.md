# API Stage 67

## Scope

- Complete CP-80: regenerate API contract matrix and summary artifacts, then verify the snapshot.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-matrix.ps1
powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-summary.ps1
powershell -ExecutionPolicy Bypass -File scripts/api-contract-matrix-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review-smoke.ps1
```

## Result

- `API_CONTRACT_SNAPSHOT.json` refreshed with `endpointCount=93`.
- `API_CONTRACT_SUMMARY.md` refreshed with `endpointCount=93`, `controllerCount=13`, `rolePolicyCount=6`.
- Contract matrix smoke passed with `sourceMappingCount=93`, `duplicateCount=0`, `unknownMethodCount=0`, `missingRoleCount=0`.
- Contract snapshot review smoke passed with `ok=true`, `endpointDelta=0`, `rolePolicyCount=6`.

## Next Focus

- CP-81 should run full regression with contract and negative guard enabled.
