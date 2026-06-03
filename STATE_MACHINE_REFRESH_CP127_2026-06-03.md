# State Machine Refresh CP-127 (2026-06-03)

## Scope

- Refresh offer, onboarding, and talent-pool focused state-machine evidence.

## Evidence

| Check | Result |
| --- | --- |
| Offer idempotency | `firstOfferCode=200`, `firstOfferStatus=CANDIDATE_ACCEPTED`, `firstJobPostId=2`, `firstApplicationId=100`, `secondOfferCode=409`, `secondOfferStatus=CANDIDATE_ACCEPTED` |
| Onboarding | `submitCode=200`, `onboardingId=1`, `submitStatus=SUBMITTED`, `verifyCode=200`, `verifyStatus=VERIFIED`, `detailStatus=VERIFIED` |
| Talent pool | `upsertCode=200`, `poolId=1`, `moveStatus=COMMUNICATING`, `blacklistStatus=BLACKLISTED`, `removeStatus=RESERVE`, `detailBlacklistFlag=0` |
