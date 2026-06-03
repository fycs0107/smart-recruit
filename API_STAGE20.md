# API Stage 20

## Scope

- Start Module-15 baseline:
  - Offer approval flow
  - Offer issuance to candidate
  - Candidate confirmation

## SQL

- `sql/smart_recruit_v9_offer_flow.sql`
  - new table: `biz_offer`
  - one-offer-per-application (`uk_offer_application`)
  - indexed for candidate/HR status queries.

## API Contract

Base path: `/sys/offer`

### HR/Admin

- `POST /sys/offer/create`
  - body:
    - `applicationId` (required)
    - `offerTitle` (required)
    - `offerContent` (optional)
    - `salaryMonthly` (optional)
    - `expectedOnboardDate` (optional, `yyyy-MM-dd`)
    - `remark` (optional)
  - rule:
    - source application must be `OFFERED`
    - one application can only have one active offer record

- `POST /sys/offer/submit/{offerId}`
  - `DRAFT -> PENDING_APPROVAL`

- `POST /sys/offer/issue/{offerId}`
  - `APPROVED -> CANDIDATE_PENDING`

### Admin

- `POST /sys/offer/approve/{offerId}`
  - `PENDING_APPROVAL -> APPROVED`

- `POST /sys/offer/reject/{offerId}`
  - body: `remark` (optional)
  - `PENDING_APPROVAL -> REJECTED`

### Candidate

- `POST /sys/offer/candidateConfirm/{offerId}`
  - body:
    - `accept` (`1` accept, `0` decline)
    - `remark` (optional)
  - `CANDIDATE_PENDING -> CANDIDATE_ACCEPTED | CANDIDATE_DECLINED`

### Query

- `GET /sys/offer/detail/{offerId}`
  - candidate can read own offer
  - HR/Admin can read all

- `GET /sys/offer/myList`
  - candidate-only list
  - params: `status`, `pageNo`, `pageSize`

- `GET /sys/offer/list`
  - HR/Admin list
  - params: `status`, `candidateUserId`, `jobPostId`, `pageNo`, `pageSize`
