# Frontend Joint-Test Run Order

This file is the manual companion to the executable checklist script:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order.ps1
```

To inspect a single step:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order.ps1 -Step 8
```

Before browser-side UI validation, discover the local frontend target:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-target-discovery-smoke.ps1
```

## Step Order

| Step | Area | Main Evidence Command | Primary Pass Signal |
| --- | --- | --- | --- |
| 1 | Login and Session | `scripts/backend-process-guard-smoke.ps1` | token issued and Authorization header works |
| 2 | Dashboard Summary | `scripts/dashboard-smoke.ps1` | summary returns `code=200` |
| 3 | Resume OCR and AI Parse | `scripts/ai-health-check.ps1` | upload returns `200` or documented upstream `503` |
| 4 | Candidate Job and Apply | `scripts/quick-apply-duplicate-smoke.ps1` | quick apply creates application and duplicate returns `409` |
| 5 | HR Application Kanban | `scripts/smoke-test-core.ps1` | move updates kanban and timeline |
| 6 | Interview Schedule | `scripts/interview-schedule-smoke.ps1` | schedule reaches expected statuses |
| 7 | Interview Evaluation | `scripts/interview-evaluation-smoke.ps1` | evaluation persists and AI suggestion is readable |
| 8 | Offer Flow | `scripts/offer-flow-smoke.ps1` | offer state machine reaches candidate accepted |
| 9 | Onboarding | `scripts/onboarding-smoke.ps1` | accepted offer unlocks onboarding |
| 10 | Talent Pool | `scripts/talent-pool-smoke.ps1` | blacklist and reserve lists remain consistent |
| 11 | HC Approval | `scripts/hc-approval-smoke.ps1` | approval chain reaches `APPROVED` |
| 12 | Contract Negative Cases | `scripts/contract-negative-smoke.ps1` | `400/403/404/409` contracts hold |

## Before Filing A Backend Bug

Run:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-target-discovery-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1
```

Then attach:

- failing frontend request/response
- matching backend smoke result
- seed state
- screenshot or network log
- triage row from `FRONTEND_TRIAGE_BOARD.md`
