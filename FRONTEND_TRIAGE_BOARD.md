# Frontend Triage Board

Use this board during the first frontend/backend joint test. Keep each issue small: one symptom, one endpoint, one expected result.

## Quick Evidence Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/backend-health-bundle.ps1
powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1
```

Seed reset:

```powershell
cmd /c "mysql -uroot -p0107 smart_recruit < sql\seed_full_test_data.sql"
```

## Intake Table

| ID | Area | Symptom | Endpoint / Page | Expected | Evidence Command | Status | Owner |
| --- | --- | --- | --- | --- | --- | --- | --- |
| FE-001 | Login | token missing or rejected | `POST /sys/user/login` | `code=200`, token in `data` | `scripts/backend-process-guard-smoke.ps1` | Open | Frontend |
| FE-002 | Dashboard | summary count mismatch | `GET /sys/dashboard/summary` | `code=200`, numeric summary fields | `scripts/dashboard-smoke.ps1` | Open | Backend |
| FE-003 | OCR/AI | upload parse timeout or empty result | `POST /sys/resume/uploadAndParse` | `code=200` or documented upstream `503` | `scripts/ai-health-check.ps1` | Open | Backend |
| FE-004 | Candidate Apply | duplicate apply not blocked | `POST /sys/candidate/quickApply` | duplicate should return `409` | `scripts/quick-apply-duplicate-smoke.ps1` | Open | Backend |
| FE-005 | Application Kanban | card missing after move | `POST /sys/application/move` | target status reflected in kanban | `scripts/smoke-test-core.ps1` | Open | Backend |
| FE-006 | Interview Schedule | confirm/complete status mismatch | `/sys/interview/schedule/*` | status follows schedule state machine | `scripts/interview-schedule-smoke.ps1` | Open | Backend |
| FE-007 | Interview Evaluation | scoring save or AI suggestion issue | `POST /sys/interview/evaluate` | evaluation row saved, JSON suggestion returned when available | `scripts/interview-evaluation-smoke.ps1` | Open | Backend |
| FE-008 | Offer Flow | button enabled in wrong status | `/sys/offer/*` | status transition returns `409` when invalid | `scripts/offer-flow-smoke.ps1` | Open | Frontend |
| FE-009 | Onboarding | candidate cannot submit after accept | `/sys/onboarding/*` | accepted offer unlocks onboarding | `scripts/onboarding-smoke.ps1` | Open | Backend |
| FE-010 | Talent Pool | blacklist state not reflected | `/sys/talentPool/*` | blacklist flag/list consistent | `scripts/talent-pool-smoke.ps1` | Open | Backend |
| FE-011 | HC Approval | approval chain role mismatch | `/sys/hc/*` | manager -> HRBP approvals enforced | `scripts/hc-approval-smoke.ps1` | Open | Backend |
| FE-012 | Contract | frontend receives wrong code/message | any API | `ResultDTO.code` follows contract | `scripts/contract-negative-smoke.ps1` | Open | Backend |
| FE-013 | Browser Target | smart-recruit frontend URL not available | local browser target | frontend app should be reachable before UI validation | `scripts/frontend-browser-target-discovery-smoke.ps1` | Open | Frontend |

## Triage Rules

- If `backend-process-guard-smoke.ps1` fails, fix/restart backend before filing API behavior bugs.
- If a backend smoke passes but UI fails, attach browser request/response and keep owner as `Frontend`.
- If a backend smoke fails, attach command output and keep owner as `Backend`.
- If DeepSeek-dependent behavior fails, run `scripts/ai-health-check.ps1` before classifying it as an application bug.
- If data looks wrong after manual testing, run the full seed reset before retesting.

## Execution Notes

- CP-61 through CP-63 backend evidence commands did not produce a frontend/backend mismatch requiring a new issue row.
- CP-62 fixed repeat execution of `scripts/offer-flow-smoke.ps1`; use `scripts/offer-flow-smoke-idempotency-smoke.ps1` if offer flow appears blocked after readiness/full regression.
- CP-64 closed the dedicated evidence gaps:
  - `FE-004` uses `scripts/quick-apply-duplicate-smoke.ps1` for quick-apply duplicate `409` proof.
  - `FE-007` uses `scripts/interview-evaluation-smoke.ps1` for evaluation persistence proof.
- CP-65 browser target discovery:
  - current workspace has no frontend markers
  - common local frontend ports `3000` and `5173` are not reachable
  - `8080` is backend JSON only, not a browser UI
- CP-66 browser session/apply preflight:
  - backend guard and quick-apply duplicate evidence are ready
  - actual browser UI execution still needs `-FrontendUrl`
- CP-67 frontend URL retry:
  - `scripts/frontend-browser-session-preflight.ps1 -FrontendUrl http://localhost:5173` returns `status=blocked`
  - blocker is `FrontendUrl is not reachable.`
- CP-68 browser-track handoff:
  - browser UI checkpoints are paused while `FE-013` is open
  - resume browser checks only after session preflight returns `canRunBrowserSteps=true`
- CP-69 through CP-73 backend-side refresh:
  - backend readiness, contract review, dedicated evidence, and full regression all passed
  - no new frontend/backend mismatch was added
- CP-74 through CP-78 backend-side refresh:
  - negative contracts, AI connectivity, dashboard analytics, and offer idempotency all passed
  - no new frontend/backend mismatch was added
- CP-79 through CP-83 backend-side refresh:
  - compile, contract artifact refresh, full regression with negative guard, and backend health bundle all passed
  - browser UI remains paused while `FE-013` is open
  - no new frontend/backend mismatch was added
- CP-84 through CP-88 backend-side refresh:
  - post-seed readiness, dedicated quick-apply/evaluation evidence, AI/dashboard, and offer/onboarding/talent smokes all passed
  - browser preflight remains blocked only by missing `FrontendUrl`
  - no new frontend/backend mismatch was added
- CP-89 through CP-98 backend-side refresh:
  - backend guard, seed/readiness, contract artifacts, core/negative, interview/HC, AI/dashboard, offer/onboarding/talent, full regression, and backend health all passed
  - browser target discovery still reports no smart-recruit frontend target
  - no new frontend/backend mismatch was added
- CP-99 through CP-108 backend-side refresh:
  - frontend run order, seed/readiness, lifecycle support modules, dedicated quick-apply/evaluation evidence, contract artifacts, core/negative, interview/HC, AI/dashboard, full regression, and backend health all passed
  - browser preflight remains blocked only by missing `FrontendUrl`
  - no new frontend/backend mismatch was added
- CP-109 through CP-118 backend-side refresh:
  - frontend run order, seed/readiness, lifecycle support modules, dedicated quick-apply/evaluation evidence, contract artifacts, core/negative, interview/HC, offer/onboarding/talent, AI/dashboard, full regression, and backend health all passed
  - browser preflight remains blocked only by missing `FrontendUrl`
  - no new frontend/backend mismatch was added
- CP-119 resume gate refresh:
  - backend guard and contract snapshot review passed
  - browser preflight remains blocked only by missing `FrontendUrl`
  - no new frontend/backend mismatch was added
- CP-120 through CP-129 backend-side refresh:
  - frontend run order, seed/readiness, lifecycle support modules, dedicated quick-apply/evaluation evidence, contract artifacts, core/negative, interview/HC, offer/onboarding/talent, AI/dashboard, full regression, and backend health all passed
  - browser preflight remains blocked only by missing `FrontendUrl`
  - no new frontend/backend mismatch was added
- CP-130 through CP-159 backend-side refresh:
  - three full backend-side maintenance cycles passed with frontend run order, seed/readiness, lifecycle support, dedicated evidence, contract artifacts, core/negative, interview/HC, offer/onboarding/talent, AI/dashboard, full regression, and backend health
  - browser preflight remains blocked only by missing `FrontendUrl`
  - no new frontend/backend mismatch was added

## Minimal Issue Record

```text
ID:
Area:
Endpoint/Page:
Request:
Actual Result:
Expected Result:
Evidence Command:
Screenshot/Network Log:
Seed State:
Owner:
Status:
```
