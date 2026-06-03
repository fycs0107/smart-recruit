# API Stage 33

## Scope

- Complete CP-46:
  - API contract snapshot readability pass
  - generate a human-readable Markdown summary from `API_CONTRACT_SNAPSHOT.json`

## New Artifacts

- `scripts/generate-api-contract-summary.ps1`
- `API_CONTRACT_SUMMARY.md`

## Summary Content

- Overview metrics:
  - snapshot version
  - endpoint count
  - controller count
  - public path count
- Role distribution table
- Controller distribution table
- Endpoint matrix grouped by controller:
  - method
  - path
  - role policy
  - possible codes
  - path variables
  - query params
  - body DTO
  - source file and line

## Verification

- summary generation:
  - `powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-summary.ps1`
  - result:
    - `endpointCount=93`
    - `controllerCount=13`
    - `rolePolicyCount=6`

- contract matrix smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/api-contract-matrix-smoke.ps1 -Regenerate 0`
  - result:
    - `endpointCount=93`
    - `sourceMappingCount=93`
    - `duplicateCount=0`
    - `unknownMethodCount=0`
    - `missingRoleCount=0`
