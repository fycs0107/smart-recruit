# API Stage 35

## Scope

- Complete CP-48:
  - first-round frontend joint-test API checklist
  - align frontend testing order with current backend flows and QA command center

## New Artifact

- `FRONTEND_JOINT_TEST_CHECKLIST.md`

## Covered Scenarios

- login and session
- resume OCR and AI parse
- candidate job list and apply flow
- HR application flow
- interview scheduling
- interview evaluation
- offer flow
- onboarding flow
- talent pool and blacklist
- HC approval flow
- support modules
- contract and error-code checks

## Verification

- document review:
  - first sections read from disk
- combined regression with contract matrix guard:
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1`
  - expected:
    - `businessModulePassed=7`
    - `contractEndpointCount=93`
