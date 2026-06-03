# Contract Artifact Refresh CP-80 (2026-06-02)

## Scope

- Regenerate the machine-readable and human-readable API contract artifacts.
- Verify the regenerated snapshot against source mappings and snapshot review expectations.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-matrix.ps1
powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-summary.ps1
powershell -ExecutionPolicy Bypass -File scripts/api-contract-matrix-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review-smoke.ps1
```

## Evidence

| Check | Result |
| --- | --- |
| Matrix generation | `endpointCount=93` |
| Summary generation | `endpointCount=93`, `controllerCount=13`, `rolePolicyCount=6` |
| Matrix smoke | `sourceMappingCount=93`, `duplicateCount=0`, `unknownMethodCount=0`, `missingRoleCount=0` |
| Snapshot review smoke | `ok=true`, `endpointDelta=0`, `duplicateCount=0`, `rolePolicyCount=6` |

## Artifacts

- `API_CONTRACT_SNAPSHOT.json`
- `API_CONTRACT_SUMMARY.md`
