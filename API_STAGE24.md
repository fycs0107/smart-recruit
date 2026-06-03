# API Stage 24

## Scope

- Complete CP-36 (Module-5 closure):
  - onboarding profile unlocked after offer accepted
  - candidate onboarding submit
  - HR/Admin verify or reject

## SQL

- `sql/smart_recruit_v13_onboarding_profile.sql`
  - new table: `biz_onboarding_profile`
  - status machine:
    - `PENDING_SUBMISSION`
    - `SUBMITTED`
    - `VERIFIED`
    - `REJECTED`

## Onboarding APIs

Base path: `/sys/onboarding`

- `POST /submit/{offerId}`
- `POST /verify/{onboardingId}` (HR/Admin)
- `POST /reject/{onboardingId}` (HR/Admin)
- `GET /detail/{onboardingId}`
- `GET /detailByOffer/{offerId}`
- `GET /myList`
- `GET /list` (HR/Admin)

## Integration

- `OfferService#candidateConfirm` now auto-creates onboarding record when offer enters `CANDIDATE_ACCEPTED`.

## Verification

- compile:
  - `mvnw.cmd -q -DskipTests compile` (JDK17)
- onboarding smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/onboarding-smoke.ps1`
