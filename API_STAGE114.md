# API Stage 114

## Scope

- Complete CP-127: offer, onboarding, and talent-pool state-machine refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke-idempotency-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/onboarding-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/talent-pool-smoke.ps1
```

## Result

- Offer idempotency passed with `firstOfferCode=200`, `firstOfferStatus=CANDIDATE_ACCEPTED`, `secondOfferCode=409`, `secondOfferStatus=CANDIDATE_ACCEPTED`.
- Onboarding passed with `submitStatus=SUBMITTED`, `verifyStatus=VERIFIED`, `detailStatus=VERIFIED`.
- Talent pool passed with `moveStatus=COMMUNICATING`, `blacklistStatus=BLACKLISTED`, `removeStatus=RESERVE`, `detailBlacklistFlag=0`.

## Next Focus

- CP-128 should refresh AI/dashboard, final regression, and backend health evidence.
