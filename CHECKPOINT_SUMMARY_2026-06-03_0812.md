# Checkpoint Summary (CP-127)

## Scope

- Offer, onboarding, and talent-pool state-machine refresh.

## Result

- Offer idempotency passed; the second run returned `409` while preserving `CANDIDATE_ACCEPTED`.
- Onboarding submit/verify/detail passed with `detailStatus=VERIFIED`.
- Talent-pool move/blacklist/remove/detail passed with `detailBlacklistFlag=0`.

## Next checkpoint

- CP-128: AI/dashboard, final regression, and backend health refresh.
