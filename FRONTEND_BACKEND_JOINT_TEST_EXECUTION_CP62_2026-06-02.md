# Frontend/Backend Joint-Test Execution CP-62 (2026-06-02)

## Scope

- Steps covered: 5-8 from `FRONTEND_JOINT_TEST_RUN_ORDER.md`
- Areas:
  5. HR Application Kanban
  6. Interview Schedule
  7. Interview Evaluation
  8. Offer Flow

## Baseline

```powershell
powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1
```

Result:

- `ok=true`
- `total=4`
- `passed=4`
- `seedReady=true`
- `backendReady=true`
- `contractReady=true`
- `healthReady=true`

## Evidence Results

| Step | Area | Command | Result | Key Signal |
| --- | --- | --- | --- | --- |
| 5 | HR Application Kanban | `scripts/smoke-test-core.ps1` | passed | `kanbanCode=200`, `moveCode=200` |
| 6 | Interview Schedule | `scripts/interview-schedule-smoke.ps1` | passed | `scheduleId=101`, `completedStatus=COMPLETED`, `detailStatus=COMPLETED` |
| 6 | Interview Reminder | `scripts/interview-reminder-smoke.ps1` | passed | `calendarCode=200`, `calendarHasIcs=true` |
| 7 | Interview Evaluation | `scripts/smoke-test-core.ps1` | passed | current evidence command returned `loginCode=200`, `kanbanCode=200` |
| 8 | Offer Flow | `scripts/offer-flow-smoke.ps1` | passed | `reusedExistingOffer=true`, `confirmStatus=CANDIDATE_ACCEPTED` |

## Offer Flow Repeatability

- RED command:
  - `powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke-idempotency-smoke.ps1`
- RED result:
  - second run failed with `Offer already exists for this application`
- GREEN command:
  - `powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke-idempotency-smoke.ps1`
- GREEN result:
  - `ok=true`
  - `firstOfferCode=200`
  - `firstOfferStatus=CANDIDATE_ACCEPTED`
  - `secondOfferCode=409`
  - `secondOfferStatus=CANDIDATE_ACCEPTED`

## Notes For Frontend

- No backend mismatch was found in steps 5-8 after the offer-flow smoke was hardened.
- Step 7 is still backed by the current run-order command, `scripts/smoke-test-core.ps1`; it should be tightened in CP-64 for direct evaluation-save proof.
