# API Stage 46

## Scope

- Complete CP-59:
  - add a contract snapshot delta review helper
  - summarize endpoint-count drift, duplicate routes, missing role policies, and role distribution as JSON
  - provide a smoke script for fast pre-frontend verification

## New Artifacts

- `scripts/contract-snapshot-review.ps1`
- `scripts/contract-snapshot-review-smoke.ps1`

## Review JSON

- top-level readiness fields:
  - `ok`
  - `expectedEndpointCount`
  - `endpointCount`
  - `endpointDelta`
  - `sourceMappingCount`
  - `sourceMappingDelta`
- nested drift summaries:
  - `endpoint`
  - `duplicate`
  - `missingRole`
  - `roleCounts`
- compatibility counters:
  - `duplicateCount`
  - `missingRoleCount`
  - `unknownMethodCount`
  - `rolePolicyCount`

## Usage

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review.ps1
powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review-smoke.ps1
```

To refresh the snapshot before review:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review.ps1 -Regenerate 1
```

## Verification

- contract snapshot review smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review-smoke.ps1`
  - result:
    - `ok=true`
    - `endpointCount=93`
    - `endpointDelta=0`
    - `duplicateCount=0`
    - `rolePolicyCount=6`

- temporary drift fixture:
  - duplicated one endpoint and removed one `rolePolicy` in a temp snapshot
  - result:
    - `ok=false`
    - `endpointCount=94`
    - `endpointDelta=1`
    - `duplicateCount=1`
    - `missingRoleCount=1`
