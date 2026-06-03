# API Stage 144

## Scope

- Complete CP-157: offer, onboarding, and talent-pool state-machine refresh.

## Evidence

- See `MAINTENANCE_CYCLE_REFRESH_CP150_CP159_2026-06-03.md`.

## Result

- Offer idempotency returned `secondOfferCode=409`.
- Onboarding and talent-pool readback passed with `onboardingDetailStatus=VERIFIED` and `removeStatus=RESERVE`.

## Next Focus

- CP-158 should refresh AI/dashboard, final regression, and backend health evidence.
