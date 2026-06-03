# API Stage 34

## Scope

- Complete CP-47:
  - QA handoff command center
  - provide a single Markdown guide for startup, seed reset, smoke levels, contract checks, and first-round frontend joint testing

## New Artifact

- `QA_COMMAND_CENTER.md`

## Covered Sections

- environment variables and required services
- full seed recovery
- contract edge-case seed overlay
- compile gate
- fast 5-minute check
- standard 15-minute backend check
- contract guard check
- error-code contract check
- AI connectivity checks
- first-round frontend joint test order
- recovery pointer

## Verification

- combined regression with contract matrix guard:
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1`
  - expected:
    - `businessModulePassed=7`
    - `contractEndpointCount=93`
