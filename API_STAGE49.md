# API Stage 49

## Scope

- Complete CP-62:
  - execute frontend/backend joint-test backend evidence steps 5-8
  - cover application kanban, interview schedule/reminder, interview evaluation evidence command, and offer flow
  - harden `scripts/offer-flow-smoke.ps1` so repeated execution can reuse an existing accepted offer

## New Artifacts

- `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP62_2026-06-02.md`
- `scripts/offer-flow-smoke-idempotency-smoke.ps1`

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1
powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1
powershell -ExecutionPolicy Bypass -File scripts/interview-schedule-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/interview-reminder-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1
powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke.ps1
```

## Offer Flow Idempotency Fix

- RED:
  - `powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke-idempotency-smoke.ps1`
  - failed on the second run with `Offer already exists for this application`
- Root cause:
  - `post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1` runs backend health, which runs full regression, which creates `applicationId=100` and an accepted offer.
  - A later standalone `offer-flow-smoke.ps1` reused the same application and tried to create a second offer.
- GREEN:
  - `offer-flow-smoke.ps1` now detects the existing-offer `409`, finds the existing offer, and verifies or advances it to `CANDIDATE_ACCEPTED`.
  - idempotency smoke passed with first run `createOfferCode=200` and second run `createOfferCode=409`, both ending at `CANDIDATE_ACCEPTED`.

## Result

- steps 5-8 evidence commands passed after the idempotency fix.
- offer flow after readiness passed with:
  - `reusedExistingOffer=true`
  - `createOfferCode=409`
  - `confirmStatus=CANDIDATE_ACCEPTED`

## Observation

- Step 7 currently uses `scripts/smoke-test-core.ps1`, which does not directly persist a new interview evaluation row.
- CP-64 should add a dedicated interview evaluation evidence smoke if frontend testing needs backend proof beyond the current core smoke.
