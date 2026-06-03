# API Stage 103

## Scope

- Complete CP-116: offer, onboarding, and talent-pool focused refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke-idempotency-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/onboarding-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/talent-pool-smoke.ps1
```

## Result

- Offer idempotency passed with `secondOfferCode=409`, `secondOfferStatus=CANDIDATE_ACCEPTED`.
- Onboarding passed with `detailStatus=VERIFIED`.
- Talent pool passed with `blacklistStatus=BLACKLISTED`, `removeStatus=RESERVE`.

## Next Focus

- CP-117 should refresh AI/dashboard, final regression, and backend health.
