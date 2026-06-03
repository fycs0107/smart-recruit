# State Machine Refresh CP-95 (2026-06-02)

## Scope

- Refresh offer, onboarding, and talent-pool focused evidence.

## Evidence

| Check | Result |
| --- | --- |
| Offer idempotency | `firstOfferCode=200`, `firstOfferStatus=CANDIDATE_ACCEPTED`, `secondOfferCode=409`, `secondOfferStatus=CANDIDATE_ACCEPTED` |
| Onboarding | `submitStatus=SUBMITTED`, `verifyStatus=VERIFIED`, `detailStatus=VERIFIED` |
| Talent pool | `moveStatus=COMMUNICATING`, `blacklistStatus=BLACKLISTED`, `removeStatus=RESERVE`, `detailBlacklistFlag=0` |
