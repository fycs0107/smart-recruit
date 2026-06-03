# API Stage 23

## Scope

- Complete CP-35 (Module-8 base):
  - HC request creation
  - multi-level approval flow (manager -> HRBP)
  - rejection/cancel/list capabilities

## SQL

- `sql/smart_recruit_v12_hc_request.sql`
  - new table: `biz_hc_request`
  - status machine:
    - `DRAFT`
    - `PENDING_MANAGER`
    - `PENDING_HRBP`
    - `APPROVED`
    - `REJECTED`
    - `CANCELLED`

## HC APIs

Base path: `/sys/hc` (HR/Admin)

- `POST /create`
- `POST /update/{requestId}`
- `POST /submit/{requestId}`
- `POST /approve/{requestId}`
- `POST /reject/{requestId}`
- `POST /cancel/{requestId}`
- `GET /detail/{requestId}`
- `GET /myList`
- `GET /list`

## Verification

- compile:
  - `mvnw.cmd -q -DskipTests compile` (JDK17)
- hc smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/hc-approval-smoke.ps1`
