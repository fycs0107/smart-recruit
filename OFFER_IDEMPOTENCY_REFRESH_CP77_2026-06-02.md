# Offer Idempotency Refresh CP-77 (2026-06-02)

## Evidence

| Check | Result |
| --- | --- |
| first offer flow | `firstOfferCode=200`, `firstOfferStatus=CANDIDATE_ACCEPTED` |
| repeated offer flow | `secondOfferCode=409`, `secondOfferStatus=CANDIDATE_ACCEPTED` |
| application | `firstApplicationId=100`, `secondApplicationId=100` |
