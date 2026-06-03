# API Stage 31

## Scope

- Complete CP-44:
  - API contract matrix automation
  - generate a machine-readable endpoint/code/role snapshot from current controllers
  - provide a smoke script for diff-based regression confidence

## New Artifacts

- `scripts/generate-api-contract-matrix.ps1`
- `scripts/api-contract-matrix-smoke.ps1`
- `API_CONTRACT_SNAPSHOT.json`

## Snapshot Fields

- `controller`
- `methodName`
- `httpMethod`
- `path`
- `sourceFile`
- `sourceLine`
- `returnType`
- `authRequired`
- `rolePolicy`
- `possibleCodes`
- `errorSources`
- `pathVariables`
- `requestParams`
- `requestBodies`
- `usesCurrentUser`

## Role Policies

- `PUBLIC`
- `AUTHENTICATED`
- `AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK`
- `OWNER_OR_HR_ADMIN`
- `HR_OR_ADMIN`
- `ADMIN`

## Verification

- contract matrix smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/api-contract-matrix-smoke.ps1`
  - result:
    - `endpointCount=93`
    - `sourceMappingCount=93`
    - `duplicateCount=0`
    - `unknownMethodCount=0`
    - `missingRoleCount=0`

- compile:
  - `mvnw.cmd -q -DskipTests compile` (JDK17)
  - result: passed

- full regression:
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1`
  - result: `total=7`, `passed=7`
