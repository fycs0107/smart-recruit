# API Stage 30

## Scope

- Complete CP-43:
  - seed data evolution pack for contract/error-code regression scenarios
  - keep base seed stable, provide additive overlay seed for edge cases

## New SQL Artifact

- `sql/seed_contract_edge_cases.sql`

### Design

- Overlay mode (run after `seed_full_test_data.sql`)
- High-range IDs (`>=9000`) to avoid colliding with baseline smoke data
- Idempotent re-run with cleanup-first deletes
- Adds dedicated records for:
  - candidate + resume edge case
  - offered application + pending-approval offer
  - onboarding shell record
  - draft HC request
  - cancelled interview schedule baseline
  - reserve talent-pool baseline

## Validation

- applied full baseline seed:
  - `cmd /c "mysql -uroot -p0107 smart_recruit < sql\\seed_full_test_data.sql"`
- applied edge overlay seed:
  - `cmd /c "mysql -uroot -p0107 smart_recruit < sql\\seed_contract_edge_cases.sql"`
- regression guard:
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1`
  - result: `total=7`, `passed=7`

## Docs Sync

- `SMOKE_TEST.md` updated with edge seed usage command.
