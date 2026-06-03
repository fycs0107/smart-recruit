# API Stage 74

## Scope

- Complete CP-87: offer, onboarding, and talent-pool focused refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke-idempotency-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/onboarding-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/talent-pool-smoke.ps1
```

## Result

- Offer idempotency passed with `firstOfferStatus=CANDIDATE_ACCEPTED`, `secondOfferCode=409`, `secondOfferStatus=CANDIDATE_ACCEPTED`.
- Onboarding passed with `detailStatus=VERIFIED`.
- Talent pool passed with `blacklistStatus=BLACKLISTED`, `removeStatus=RESERVE`, `detailBlacklistFlag=0`.

## Next Focus

- CP-88 should consolidate CP-84 through CP-87 and keep the browser-track pause explicit.
