# State Machine Refresh CP-87 (2026-06-02)

## Scope

- Refresh offer, onboarding, and talent-pool focused state-machine evidence.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke-idempotency-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/onboarding-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/talent-pool-smoke.ps1
```

## Evidence

| Check | Result |
| --- | --- |
| Offer idempotency first run | `firstOfferCode=200`, `firstOfferStatus=CANDIDATE_ACCEPTED` |
| Offer idempotency second run | `secondOfferCode=409`, `secondOfferStatus=CANDIDATE_ACCEPTED` |
| Onboarding | `submitStatus=SUBMITTED`, `verifyStatus=VERIFIED`, `detailStatus=VERIFIED` |
| Talent pool | `moveStatus=COMMUNICATING`, `blacklistStatus=BLACKLISTED`, `removeStatus=RESERVE`, `detailBlacklistFlag=0` |

## Notes

- MySQL printed the expected command-line password warning during offer-flow seed reset.
