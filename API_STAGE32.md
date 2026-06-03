# API Stage 32

## Scope

- Complete CP-45:
  - contract drift guard integration
  - add an optional combined regression script that runs business smoke plus API contract matrix smoke
  - keep the existing 7-module `full-regression-smoke.ps1` baseline unchanged

## New Artifact

- `scripts/full-regression-with-contract-smoke.ps1`

## Behavior

- Runs:
  - `scripts/full-regression-smoke.ps1`
  - `scripts/api-contract-matrix-smoke.ps1`
- Optional:
  - `scripts/contract-negative-smoke.ps1` with `-IncludeNegativeContract 1`
- Preserves original business smoke structure:
  - original full regression still reports `total=7`, `passed=7`
  - combined script reports an outer `total=2`, `passed=2`

## Verification

- combined regression:
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1`
  - result:
    - `total=2`
    - `passed=2`
    - `businessModuleTotal=7`
    - `businessModulePassed=7`
    - `contractEndpointCount=93`

- compile:
  - `mvnw.cmd -q -DskipTests compile` (JDK17)
  - result: passed
