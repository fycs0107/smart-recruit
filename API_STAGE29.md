# API Stage 29

## Scope

- Complete CP-42:
  - contract-oriented test strengthening
  - add negative-case smoke coverage for explicit API error codes

## New Script

- `scripts/contract-negative-smoke.ps1`

### Covered assertions

- `400 BAD_REQUEST`
  - `POST /sys/offer/create` with missing required payload field
- `403 FORBIDDEN`
  - candidate visits HR-only endpoint `GET /sys/hc/list`
- `404 NOT_FOUND`
  - `GET /sys/offer/detail/{nonExistingId}`
- `409 CONFLICT`
  - `POST /sys/hc/update/1` where seed request is non-`DRAFT`
- `503 EXTERNAL_DEPENDENCY_ERROR` (optional strict mode)
  - `POST /sys/application/generateCopilot`
  - default mode accepts `200` or `503` depending on DeepSeek availability
  - strict mode enforces `503` with `-ExpectDeepSeek503 1`

## Verification

- compile:
  - `mvnw.cmd -q -DskipTests compile` (JDK17)
  - result: passed

- full regression:
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1`
  - result: `total=7`, `passed=7`

- negative contract smoke:
  - launched latest code on temporary port `18080`
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1 -BaseUrl http://localhost:18080 -ExpectDeepSeek503 0`
  - snapshot:
    - `badRequestCode=400`
    - `forbiddenCode=403`
    - `notFoundCode=404`
    - `conflictCode=409`
    - `copilotCode=200` (upstream available in this run)
