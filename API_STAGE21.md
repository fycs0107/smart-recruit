# API Stage 21

## Scope

- Complete CP-33 (Module-16 base):
  - talent pool management
  - blacklist flow
- Provide full one-click seed SQL for complete local recovery.

## SQL

- `sql/smart_recruit_v10_talent_pool.sql`
  - new table: `biz_talent_pool`
  - one-record-per-candidate unique rule (`uk_talent_candidate`)
  - status/blacklist query indexes
- `sql/seed_full_test_data.sql`
  - full reset + full data injection for all core business tables

## Talent Pool APIs

Base path: `/sys/talent` (HR/Admin only)

- `POST /sys/talent/upsert`
  - create/update candidate talent profile by `candidateUserId`
- `POST /sys/talent/moveStatus/{poolId}?status=ACTIVE|COMMUNICATING|RESERVE|BLACKLISTED`
- `POST /sys/talent/blacklist/{poolId}`
  - body: `{ "reason": "..." }`
- `POST /sys/talent/removeBlacklist/{poolId}`
- `GET /sys/talent/detail/{poolId}`
- `GET /sys/talent/list`
  - filters: `keyword`, `poolStatus`, `blacklistFlag`, `ownerUserId`, `pageNo`, `pageSize`

## Status Rules

- Talent statuses:
  - `ACTIVE`
  - `COMMUNICATING`
  - `RESERVE`
  - `BLACKLISTED`
- transition validation is enforced in service layer.

## Verification

- compile:
  - `mvnw.cmd -q -DskipTests compile` (JDK17)
- talent pool smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/talent-pool-smoke.ps1`
