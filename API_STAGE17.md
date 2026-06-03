# API Stage 17

## Scope

- Start Module-11 closure: enforce application status transition matrix and add batch move API.

## Changes

### 1) Transition Matrix Enforcement

- `ApplicationStatus.canMove(from, to)` introduced.
- `ApplicationFlowService.moveApplication(...)` now validates transition before update.

Allowed transitions:

- `APPLIED -> SCREENING | REJECTED`
- `SCREENING -> INTERVIEW | REJECTED`
- `INTERVIEW -> OFFERED | REJECTED`
- `OFFERED` terminal
- `REJECTED` terminal

### 2) Batch Move Endpoint

- New API: `POST /sys/application/batchMove`
- Auth: HR/Admin
- Request:
  - `applicationIds: Long[]`
  - `targetStatus: String`
  - `remark: String`
- Response:
  - `movedCount`
  - `applicationIds`
  - `targetStatus`

## Verification

- `mvnw.cmd -q -DskipTests compile` passed.
- Endpoint checks:
  - valid batch move to `REJECTED` -> `code=200`, `movedCount=1`
  - invalid backflow `REJECTED -> SCREENING` -> `code=500` with transition error message
