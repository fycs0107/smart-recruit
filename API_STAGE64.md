# API Stage 64

## Scope

- Complete CP-77: offer flow idempotency refresh.

## Command

```powershell
powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke-idempotency-smoke.ps1
```

## Result

- `ok=true`
- `firstOfferCode=200`
- `firstOfferStatus=CANDIDATE_ACCEPTED`
- `firstApplicationId=100`
- `secondOfferCode=409`
- `secondOfferStatus=CANDIDATE_ACCEPTED`
- `secondApplicationId=100`
