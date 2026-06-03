# API Stage 38

## Scope

- Complete CP-51:
  - add a lightweight backend health bundle command
  - cover compile, API contract refresh, contract smoke, and full regression with contract guard in one entry point

## New Artifact

- `scripts/backend-health-bundle.ps1`

## Command

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-health-bundle.ps1
```

## Bundle Coverage

- Java 17 compile:
  - `mvnw.cmd -q -DskipTests compile`
- API contract refresh:
  - `scripts/generate-api-contract-matrix.ps1`
  - `scripts/generate-api-contract-summary.ps1`
- API contract matrix smoke:
  - `scripts/api-contract-matrix-smoke.ps1 -Regenerate 0`
- business regression with contract guard:
  - `scripts/full-regression-with-contract-smoke.ps1`

## Default Parameters

- `BaseUrl=http://localhost:8080`
- `DbUser=root`
- `DbPassword=0107`
- `DbName=smart_recruit`
- `ResetSeed=1`
- `JavaHome=C:\Program Files\Java\jdk-17`

## Verification

- backend health bundle:
  - `powershell -ExecutionPolicy Bypass -File scripts/backend-health-bundle.ps1`

