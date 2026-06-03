# API Progress (Current Iteration)

## 1) Resume OCR + Parse

- `POST /sys/resume/uploadAndParse`
  - form-data: `file`
  - auth: required
  - behavior:
    - image/PDF text extraction
    - OCR fallback for image-only PDF
    - save parsed JSON into `cv_resume`

## 2) Resume Match

- `POST /sys/resume/matchScore`
  - body JSON:
    - `resumeId` number
    - `jobPostId` number
  - auth: required
  - return:
    - `recordId`
    - `score` (0-100)
    - `evaluation` (<=100 chars)
  - side effect:
    - insert row into `job_match_record`

- `GET /sys/resume/matchHistory?resumeId={id}`
  - auth: required
  - return:
    - matched job title + score + evaluation + time

- `GET /sys/resume/myList`
  - auth: required
  - return:
    - current user's resume list

## 3) Job Post CRUD

- `POST /sys/job/create`
  - body JSON:
    - `title`
    - `description`
    - `requiredSkills`

- `POST /sys/job/update/{id}`
  - body JSON: same as create

- `POST /sys/job/delete/{id}`

- `GET /sys/job/detail/{id}`

- `GET /sys/job/list?pageNo=1&pageSize=10&keyword=java`

- `GET /sys/job/matchTop/{jobPostId}?limit=20`
  - return:
    - top matched resumes by score

## 4) Application Flow

See `API_STAGE3.md`.

- `POST /sys/application/apply`
- `GET /sys/application/myList`
- `GET /sys/application/kanban`
- `POST /sys/application/move`
- `GET /sys/application/timeline/{applicationId}`
- `POST /sys/application/generateCopilot`

## 5) Department

See `API_STAGE3.md`.

- `POST /sys/department/create`
- `POST /sys/department/update/{id}`
- `POST /sys/department/delete/{id}`
- `GET /sys/department/list`
- `GET /sys/department/tree`

## 6) Interview + Dashboard

See `API_STAGE4.md`.

- `POST /sys/interview/evaluate`
- `GET /sys/interview/detail/{applicationId}`
- `GET /sys/interview/list?applicationId={id}`
- `GET /sys/dashboard/summary`

## 7) Candidate Portal Convenience

See `API_STAGE5.md`.

- `GET /sys/candidate/jobs`
- `GET /sys/candidate/jobDetail/{jobPostId}`
- `POST /sys/candidate/quickApply`

## 8) Role-aware Permission Guard

See `API_STAGE7.md`.

- `sys_user.role_type=1`: Admin
- `sys_user.role_type=2`: HR
- `sys_user.role_type=3`: Candidate

## 9) Data Consistency

See `API_STAGE8.md`.

- one candidate can apply to one job only once
- enforced by API duplicate checks and database unique key

## 10) Lifecycle + Dictionary + Resume Pool + Recommendation

See `API_STAGE18.md` and `API_STAGE19.md`.

- `POST /sys/job/changeStatus/{id}?status=OPEN|PAUSED|OFFLINE`
- `POST /sys/job/markUrgent/{id}?urgent=0|1`
- `GET /sys/resume/poolSearch`
- `GET /sys/dict/items?dictType={type}`
- `POST /sys/dict/create`
- `POST /sys/dict/update/{id}`
- `POST /sys/dict/delete/{id}`
- `POST /sys/dict/refresh/{dictType}`
- `GET /sys/candidate/recommendJobs?limit=10`

## 11) Offer Approval Flow

See `API_STAGE20.md`.

- `POST /sys/offer/create`
- `POST /sys/offer/submit/{offerId}`
- `POST /sys/offer/approve/{offerId}`
- `POST /sys/offer/reject/{offerId}`
- `POST /sys/offer/issue/{offerId}`
- `POST /sys/offer/candidateConfirm/{offerId}`
- `GET /sys/offer/detail/{offerId}`
- `GET /sys/offer/myList`
- `GET /sys/offer/list`

## 12) Talent Pool + Blacklist

See `API_STAGE21.md`.

- `POST /sys/talent/upsert`
- `POST /sys/talent/moveStatus/{poolId}?status=...`
- `POST /sys/talent/blacklist/{poolId}`
- `POST /sys/talent/removeBlacklist/{poolId}`
- `GET /sys/talent/detail/{poolId}`
- `GET /sys/talent/list`

Full test data one-click recovery:

- `sql/seed_full_test_data.sql`

## 13) Interview Scheduling + Notification Status

See `API_STAGE22.md`.

- `POST /sys/interview/schedule/create`
- `POST /sys/interview/schedule/update/{scheduleId}`
- `POST /sys/interview/schedule/cancel/{scheduleId}`
- `POST /sys/interview/schedule/confirm/{scheduleId}`
- `POST /sys/interview/schedule/complete/{scheduleId}`
- `POST /sys/interview/schedule/notify/{scheduleId}`
- `GET /sys/interview/schedule/detail/{scheduleId}`
- `GET /sys/interview/schedule/myList`
- `GET /sys/interview/schedule/list`

## 14) HC Request + Multi-Level Approval

See `API_STAGE23.md`.

- `POST /sys/hc/create`
- `POST /sys/hc/update/{requestId}`
- `POST /sys/hc/submit/{requestId}`
- `POST /sys/hc/approve/{requestId}`
- `POST /sys/hc/reject/{requestId}`
- `POST /sys/hc/cancel/{requestId}`
- `GET /sys/hc/detail/{requestId}`
- `GET /sys/hc/myList`
- `GET /sys/hc/list`

## 15) Onboarding Profile Closure

See `API_STAGE24.md`.

- `POST /sys/onboarding/submit/{offerId}`
- `POST /sys/onboarding/verify/{onboardingId}`
- `POST /sys/onboarding/reject/{onboardingId}`
- `GET /sys/onboarding/detail/{onboardingId}`
- `GET /sys/onboarding/detailByOffer/{offerId}`
- `GET /sys/onboarding/myList`
- `GET /sys/onboarding/list`

## 16) Interview Scheduling Advanced

See `API_STAGE25.md`.

- `POST /sys/interview/schedule/remindUpcoming`
- `POST /sys/interview/schedule/remindPendingConfirm`
- `GET /sys/interview/schedule/calendar/{scheduleId}`

## 17) API Contract & Role Matrix

See `API_STAGE26.md`.

- unified error code spec:
  - `API_ERROR_CODE_SPEC.md`
- role matrix:
  - `API_ROLE_MATRIX.md`

## 18) API Contract Hardening Phase-2

See `API_STAGE27.md`.

- service-layer business exceptions switched to typed `BizException(code, message)`:
  - HC / Offer / Onboarding / Interview Schedule / Application Flow / Talent Pool / Interview / Resume Match / Dict / Copilot
- effect:
  - explicit `400/403/404/409` semantics in business services
  - service package ad-hoc `RuntimeException` business throws cleared

## 19) API Contract Hardening Phase-3

See `API_STAGE28.md`.

- `AIResumeUtil` exception semantics normalized:
  - upload/content validation -> `400`
  - DeepSeek dependency/response anomalies -> `503`
  - OCR runtime environment failures -> `500`
- effect:
  - project source no longer relies on ad-hoc `throw new RuntimeException(...)` for business errors

## 20) Contract Negative Smoke Coverage

See `API_STAGE29.md`.

- added `scripts/contract-negative-smoke.ps1`
- validates explicit contract codes:
  - `400/403/404/409`
  - `503` via optional strict mode (`-ExpectDeepSeek503 1`) for upstream-unavailable runs

## 21) Contract Edge-Case Seed Overlay

See `API_STAGE30.md`.

- added `sql/seed_contract_edge_cases.sql`
- characteristics:
  - additive overlay after full seed
  - idempotent cleanup + reinsert
  - high-range IDs for isolated contract regression scenarios

## 22) API Contract Matrix Automation

See `API_STAGE31.md`.

- added `scripts/generate-api-contract-matrix.ps1`
- added `scripts/api-contract-matrix-smoke.ps1`
- generated `API_CONTRACT_SNAPSHOT.json`
- current snapshot:
  - `endpointCount=93`
  - role policies include `PUBLIC`, `AUTHENTICATED`, `HR_OR_ADMIN`, `ADMIN`, and ownership-check variants

## 23) Contract Drift Guard Integration

See `API_STAGE32.md`.

- added `scripts/full-regression-with-contract-smoke.ps1`
- keeps existing `scripts/full-regression-smoke.ps1` unchanged
- combined output includes:
  - business regression summary (`7/7`)
  - API contract endpoint summary (`93`)
  - optional negative contract checks via `-IncludeNegativeContract 1`

## 24) API Contract Markdown Summary

See `API_STAGE33.md`.

- added `scripts/generate-api-contract-summary.ps1`
- generated `API_CONTRACT_SUMMARY.md`
- summary includes:
  - overview metrics
  - role distribution
  - controller distribution
  - endpoint matrix grouped by controller

## 25) QA Command Center

See `API_STAGE34.md`.

- added `QA_COMMAND_CENTER.md`
- provides one-page command entry for:
  - environment setup
  - full seed recovery
  - fast and standard smoke levels
  - contract guard checks
  - negative error-code checks
  - first-round frontend joint test order

## 26) Frontend Joint-Test Checklist

See `API_STAGE35.md`.

- added `FRONTEND_JOINT_TEST_CHECKLIST.md`
- covers first-round scenario checks for:
  - login/session
  - OCR parse
  - candidate apply
  - HR flow
  - interview
  - offer
  - onboarding
  - talent pool
  - HC approval
  - support modules and error-code contracts

## 27) Frontend Integration Issue Templates

See `API_STAGE36.md`.

- added `FRONTEND_ISSUE_TEMPLATES.md`
- standardizes issue reports for:
  - API contract mismatch
  - auth/role permission
  - seed/state
  - OCR/AI
  - state machine
  - frontend display/interaction

## 28) Morning Handoff Index

See `API_STAGE37.md`.

- added `MORNING_HANDOFF_INDEX_2026-06-02.md`
- links:
  - QA command center
  - frontend joint-test checklist
  - issue templates
  - contract artifacts
  - smoke commands
  - latest checkpoint summaries

## 29) Backend Health Bundle

See `API_STAGE38.md`.

- added `scripts/backend-health-bundle.ps1`
- combines:
  - compile
  - API contract matrix refresh
  - API contract Markdown summary refresh
  - API contract matrix smoke
  - full regression with contract guard
- intended use:
  - one-command morning backend readiness check before frontend joint testing
  - recovery check after seed reset or interrupted development sessions

## 30) QA Dry-Run Evidence Pack

See `API_STAGE39.md`.

- added `QA_DRY_RUN_EVIDENCE_2026-06-02.md`
- captures:
  - current backend process readiness
  - backend health bundle result
  - negative contract smoke result
  - seed recovery command
  - expected frontend-test invariants
- dry-run finding:
  - stale backend processes can make fixed source code appear to return old error codes
  - restart the project backend before relying on contract negative-case results

## 31) Stale Backend Process Guard

See `API_STAGE40.md`.

- added `scripts/backend-process-guard.ps1`
- added `scripts/backend-process-guard-smoke.ps1`
- checks:
  - port `8080` owner
  - current workspace ownership
  - login readiness probe
- supports explicit safe restart:
  - `-Restart 1`
  - refuses to stop processes outside the current workspace

## 32) Frontend Triage Board

See `API_STAGE41.md`.

- added `FRONTEND_TRIAGE_BOARD.md`
- provides:
  - quick evidence commands
  - first-round issue intake table
  - ownership/status columns
  - triage rules for stale backend, frontend-only, backend-smoke, AI-upstream, and seed-state cases

## 33) Frontend Joint-Test Executable Checklist

See `API_STAGE42.md`.

- added `scripts/frontend-joint-test-order.ps1`
- added `scripts/frontend-joint-test-order-smoke.ps1`
- added `FRONTEND_JOINT_TEST_RUN_ORDER.md`
- checklist includes 12 ordered steps from login/session through contract negative cases

## 34) Seed Reset Verification Helper

See `API_STAGE43.md`.

- added `scripts/seed-reset-verify.ps1`
- added `scripts/seed-reset-verify-smoke.ps1`
- verifies:
  - required test accounts
  - 15 core seed tables
  - full seed application via `-ApplySeed 1`

## 35) Post-Seed Backend Readiness Bundle

See `API_STAGE44.md`.

- added `scripts/post-seed-readiness-bundle.ps1`
- added `scripts/post-seed-readiness-bundle-smoke.ps1`
- combines:
  - seed reset verification
  - backend process guard
  - contract negative smoke
  - backend health bundle

## 36) Local QA Quickstart

See `API_STAGE45.md`.

- added `LOCAL_QA_QUICKSTART.md`
- provides the shortest command path:
  - backend process guard
  - post-seed readiness bundle
  - executable frontend joint-test order
  - triage and issue-template links

## 37) Contract Snapshot Delta Review Helper

See `API_STAGE46.md`.

- added `scripts/contract-snapshot-review.ps1`
- added `scripts/contract-snapshot-review-smoke.ps1`
- review JSON includes:
  - endpoint expected/actual/delta summary
  - duplicate route details
  - missing role-policy details
  - role distribution counts
- current review:
  - `endpointCount=93`
  - `endpointDelta=0`
  - `duplicateCount=0`
  - `missingRoleCount=0`
  - `rolePolicyCount=6`

## 38) First Frontend/Backend Joint-Test Prep Pass

See `API_STAGE47.md`.

- added `FRONTEND_BACKEND_PREP_PASS_2026-06-02.md`
- ran the local QA quickstart prep sequence:
  - backend process guard
  - post-seed readiness bundle with `-ApplySeed 1`
  - contract snapshot review smoke
  - frontend joint-test order
- confirmed full contract review output:
  - `endpointCount=93`
  - `endpointDelta=0`
  - `sourceMappingDelta=0`
  - `duplicateCount=0`
  - `missingRoleCount=0`
- frontend handoff:
  - start from `FRONTEND_JOINT_TEST_RUN_ORDER.md`
  - attach `FRONTEND_BACKEND_PREP_PASS_2026-06-02.md` for backend prep evidence

## 39) Frontend/Backend Joint-Test Execution Steps 1-4

See `API_STAGE48.md`.

- added `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP61_2026-06-02.md`
- executed:
  - backend process guard
  - dashboard smoke
  - AI health check
  - core flow smoke
- current evidence:
  - backend guard `ok=true`
  - dashboard smoke codes `200`
  - AI health `statusCode=200`
  - core flow `kanbanCode=200`
- note:
  - current core flow evidence reuses `applicationId=5` with `fromStatus=REJECTED`

## 40) Frontend/Backend Joint-Test Execution Steps 5-8

See `API_STAGE49.md`.

- added `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP62_2026-06-02.md`
- added `scripts/offer-flow-smoke-idempotency-smoke.ps1`
- hardened `scripts/offer-flow-smoke.ps1` for repeated execution after readiness/full-regression mutation
- executed:
  - application kanban evidence
  - interview schedule smoke
  - interview reminder smoke
  - current interview evaluation evidence command
  - offer flow smoke
- current evidence:
  - interview schedule `completedStatus=COMPLETED`
  - reminder `calendarHasIcs=true`
  - offer flow `reusedExistingOffer=true`
  - offer flow `confirmStatus=CANDIDATE_ACCEPTED`

## 41) Frontend/Backend Joint-Test Execution Steps 9-12

See `API_STAGE50.md`.

- added `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP63_2026-06-02.md`
- executed:
  - onboarding smoke
  - talent pool smoke
  - HC approval smoke
  - contract negative smoke
- current evidence:
  - onboarding `detailStatus=VERIFIED`
  - talent pool `removeStatus=RESERVE`
  - HC approval `detailStatus=APPROVED`
  - negative contracts `400/403/404/409`
- next evidence gaps:
  - dedicated quick-apply duplicate smoke
  - dedicated interview evaluation persistence smoke

## 42) Frontend/Backend Joint-Test Evidence Gap Closure

See `API_STAGE51.md`.

- added `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP64_2026-06-02.md`
- added dedicated evidence smokes:
  - `scripts/quick-apply-duplicate-smoke.ps1`
  - `scripts/interview-evaluation-smoke.ps1`
- updated run-order and triage-board evidence commands:
  - Step 4 / `FE-004`: quick-apply duplicate smoke
  - Step 7 / `FE-007`: interview evaluation persistence smoke
- current evidence:
  - quick apply duplicate `duplicateApplyCode=409`
  - quick apply created record visible in `myList`
  - interview evaluation `evaluationId=100`
  - evaluation readable as `latestEvaluationId=100`
  - evaluation found in list
  - run-order smoke `ok=true`, `total=12`

## 43) Frontend Browser Target Discovery

See `API_STAGE52.md`.

- added browser-target discovery commands:
  - `scripts/frontend-browser-target-discovery.ps1`
  - `scripts/frontend-browser-target-discovery-smoke.ps1`
- added `FRONTEND_BROWSER_JOINT_TEST_CP65_2026-06-02.md`
- added triage row `FE-013`
- current evidence:
  - `frontendMarkerCount=0`
  - `hasBrowserTarget=false`
  - `backendJsonOnly=true`
  - `localhost:3000` unavailable
  - `localhost:5173` unavailable
  - `localhost:8080` backend JSON only

## 44) Frontend Browser Session Preflight

See `API_STAGE53.md`.

- added browser session/apply preflight commands:
  - `scripts/frontend-browser-session-preflight.ps1`
  - `scripts/frontend-browser-session-preflight-smoke.ps1`
- added `FRONTEND_BROWSER_PREFLIGHT_CP66_2026-06-02.md`
- current evidence:
  - `backendReady=true`
  - `candidateApplyEvidenceReady=true`
  - `duplicateApplyCode=409`
  - `browserTargetReady=false`
  - `canRunBrowserSteps=false`
  - blocker remains missing `FrontendUrl`

## 45) Frontend Browser URL Retry

See `API_STAGE54.md`.

- retried browser session/apply preflight with `FrontendUrl=http://localhost:5173`
- current evidence:
  - `backendReady=true`
  - `candidateApplyEvidenceReady=true`
  - `duplicateApplyCode=409`
  - `frontendUrl=http://localhost:5173`
  - `browserTargetReady=false`
  - `canRunBrowserSteps=false`
  - blocker: `FrontendUrl is not reachable.`
- `FE-013` remains open

## 46) Frontend Browser Track Handoff

See `API_STAGE55.md`.

- added `FRONTEND_BROWSER_HANDOFF_CP68_2026-06-02.md`
- browser UI checkpoints are paused while `FE-013` is open
- resume commands:
  - `scripts/frontend-browser-target-discovery-smoke.ps1`
  - `scripts/frontend-browser-session-preflight.ps1 -FrontendUrl <frontend-url>`
- resume condition:
  - `status=ready`
  - `browserTargetReady=true`
  - `canRunBrowserSteps=true`
- next path:
  - backend-side health refresh in CP-69

## 47) Backend Health Refresh

See `API_STAGE56.md`.

- backend guard passed:
  - `ok=true`
  - `isCurrentWorkspace=true`
  - `ready=true`
- post-seed readiness passed:
  - `total=4`
  - `passed=4`

## 48) Contract Review Refresh

See `API_STAGE57.md`.

- contract snapshot review passed:
  - `endpointCount=93`
  - `endpointDelta=0`
  - `duplicateCount=0`
- API contract matrix passed:
  - `sourceMappingCount=93`
  - `unknownMethodCount=0`
  - `missingRoleCount=0`

## 49) Dedicated Evidence Refresh

See `API_STAGE58.md`.

- quick apply duplicate passed:
  - `firstApplyCode=200`
  - `duplicateApplyCode=409`
- interview evaluation persistence passed:
  - `evaluationId=100`
  - `latestEvaluationId=100`
  - `listedEvaluationFound=true`

## 50) Full Regression Refresh

See `API_STAGE59.md`.

- full regression passed:
  - `total=7`
  - `passed=7`

## 51) Batch Handoff

See `API_STAGE60.md`.

- CP-69 through CP-72 are recorded.
- Browser UI remains paused while `FE-013` is open.
- Next checkpoint is `CP-74`.

## 52) Negative Contract Refresh

See `API_STAGE61.md`.

- negative contract smoke passed:
  - `badRequestCode=400`
  - `forbiddenCode=403`
  - `notFoundCode=404`
  - `conflictCode=409`
  - `copilotCode=200`

## 53) AI Connectivity Refresh

See `API_STAGE62.md`.

- shell AI health passed:
  - `ok=true`
  - `statusCode=200`
  - `hasChoices=true`
- Java DeepSeek connectivity passed:
  - `ok=true`
  - `statusCode=200`

## 54) Dashboard Analytics Refresh

See `API_STAGE63.md`.

- dashboard smoke passed:
  - all dashboard codes returned `200`
  - `jobFunnelRows=4`
  - `agingRows=4`

## 55) Offer Idempotency Refresh

See `API_STAGE64.md`.

- offer flow idempotency passed:
  - `firstOfferCode=200`
  - `firstOfferStatus=CANDIDATE_ACCEPTED`
  - `secondOfferCode=409`
  - `secondOfferStatus=CANDIDATE_ACCEPTED`

## 56) Batch Handoff

See `API_STAGE65.md`.

- CP-74 through CP-77 are recorded.
- Browser UI remains paused while `FE-013` is open.
- Next checkpoint is `CP-79`.

## 57) Compile Gate Refresh

See `API_STAGE66.md`.

- compile passed:
  - `cmd /c mvnw.cmd -q -DskipTests compile`
  - exit code `0`

## 58) Contract Artifact Refresh

See `API_STAGE67.md`.

- regenerated contract artifacts:
  - `API_CONTRACT_SNAPSHOT.json`
  - `API_CONTRACT_SUMMARY.md`
- current evidence:
  - `endpointCount=93`
  - `controllerCount=13`
  - `rolePolicyCount=6`
  - `sourceMappingCount=93`
  - `duplicateCount=0`
  - `missingRoleCount=0`

## 59) Full Regression With Negative Guard

See `API_STAGE68.md`.

- combined regression with negative contract guard passed:
  - `total=3`
  - `passed=3`
  - `businessModulePassed=7`
  - `contractEndpointCount=93`
  - negative contract codes `400/403/404/409`

## 60) Backend Health Bundle Refresh

See `API_STAGE69.md`.

- backend health bundle passed:
  - `total=3`
  - `passed=3`
  - `durationSeconds=10`
  - contract endpoint counts `93/93/93`
  - `businessModulePassed=7`

## 61) Batch Handoff

See `API_STAGE70.md`.

- CP-79 through CP-82 are recorded.
- Browser UI remains paused while `FE-013` is open.
- Next checkpoint is `CP-84`.

## 62) Post-Seed Readiness Refresh

See `API_STAGE71.md`.

- post-seed readiness passed:
  - `ok=true`
  - `total=4`
  - `passed=4`
  - `seedReady=true`
  - `backendReady=true`
  - `contractReady=true`
  - `healthReady=true`

## 63) Dedicated Evidence Refresh

See `API_STAGE72.md`.

- quick apply duplicate passed:
  - `firstApplyCode=200`
  - `duplicateApplyCode=409`
  - `createdInMyList=true`
- interview evaluation persistence passed:
  - `evaluationId=100`
  - `hasAiSuggestion=true`
  - `latestEvaluationId=100`
  - `listedEvaluationFound=true`

## 64) AI Connectivity and Dashboard Refresh

See `API_STAGE73.md`.

- shell AI health passed:
  - `ok=true`
  - `statusCode=200`
  - `hasChoices=true`
- Java DeepSeek connectivity passed:
  - `ok=true`
  - `statusCode=200`
- dashboard smoke passed:
  - all dashboard endpoint codes returned `200`
  - `jobFunnelRows=4`
  - `leaderboardRows=2`
  - `dispersionRows=2`
  - `offerRankingRows=4`
  - `agingRows=4`

## 65) Offer, Onboarding, and Talent-Pool Refresh

See `API_STAGE74.md`.

- offer idempotency passed:
  - `firstOfferStatus=CANDIDATE_ACCEPTED`
  - `secondOfferCode=409`
  - `secondOfferStatus=CANDIDATE_ACCEPTED`
- onboarding passed:
  - `detailStatus=VERIFIED`
- talent pool passed:
  - `blacklistStatus=BLACKLISTED`
  - `removeStatus=RESERVE`
  - `detailBlacklistFlag=0`

## 66) Batch Handoff

See `API_STAGE75.md`.

- CP-84 through CP-87 are recorded.
- Browser preflight remains blocked only by missing `FrontendUrl`.
- Next checkpoint is `CP-89`.

## 67) Backend Guard and Browser Blocker Refresh

See `API_STAGE76.md`.

- backend guard passed:
  - `ok=true`
  - `isCurrentWorkspace=true`
  - `ready=true`
- browser target discovery:
  - `hasBrowserTarget=false`
  - `backendJsonOnly=true`
- browser preflight:
  - `status=blocked`
  - `backendReady=true`
  - `candidateApplyEvidenceReady=true`
  - `duplicateApplyCode=409`
  - `canRunBrowserSteps=false`

## 68) Seed Reset and Post-Seed Readiness Refresh

See `API_STAGE77.md`.

- seed reset verification passed:
  - `requiredAccountsPresent=true`
  - `coreTablesReady=true`
  - `checkedTables=15`
- post-seed readiness passed:
  - `total=4`
  - `passed=4`
  - `seedReady=true`
  - `backendReady=true`
  - `contractReady=true`
  - `healthReady=true`

## 69) Contract Artifact and Snapshot Refresh

See `API_STAGE78.md`.

- contract artifacts refreshed:
  - `endpointCount=93`
  - `controllerCount=13`
  - `rolePolicyCount=6`
  - `sourceMappingCount=93`
  - `duplicateCount=0`
  - `missingRoleCount=0`

## 70) Core Flow and Negative Contract Refresh

See `API_STAGE79.md`.

- negative contract smoke passed:
  - `badRequestCode=400`
  - `forbiddenCode=403`
  - `notFoundCode=404`
  - `conflictCode=409`
  - `copilotCode=200`
- core flow passed:
  - `loginCode=200`
  - `candidateJobsCode=200`
  - `jobListCode=200`
  - `dashboardCode=200`
  - `moveCode=200`
  - `kanbanCode=200`

## 71) Interview and HC Refresh

See `API_STAGE80.md`.

- interview schedule passed:
  - `completedStatus=COMPLETED`
  - `detailStatus=COMPLETED`
- interview reminder passed:
  - `calendarHasIcs=true`
- HC approval passed:
  - `approve2Status=APPROVED`
  - `detailStatus=APPROVED`

## 72) AI Connectivity and Dashboard Refresh

See `API_STAGE81.md`.

- shell AI health passed:
  - `ok=true`
  - `statusCode=200`
  - `hasChoices=true`
- Java DeepSeek connectivity passed:
  - `ok=true`
  - `statusCode=200`
- dashboard smoke passed:
  - all dashboard endpoint codes returned `200`
  - `jobFunnelRows=4`
  - `agingRows=4`

## 73) Offer, Onboarding, and Talent-Pool Refresh

See `API_STAGE82.md`.

- offer idempotency passed:
  - `secondOfferCode=409`
  - `secondOfferStatus=CANDIDATE_ACCEPTED`
- onboarding passed:
  - `detailStatus=VERIFIED`
- talent pool passed:
  - `blacklistStatus=BLACKLISTED`
  - `removeStatus=RESERVE`

## 74) Full Regression With Negative Guard

See `API_STAGE83.md`.

- combined regression passed:
  - `total=3`
  - `passed=3`
  - `businessModulePassed=7`
  - `contractEndpointCount=93`
  - negative contract codes `400/403/404/409`

## 75) Backend Health Bundle Refresh

See `API_STAGE84.md`.

- backend health bundle passed:
  - `total=3`
  - `passed=3`
  - `durationSeconds=10`
  - contract endpoint counts `93/93/93`
  - `businessModulePassed=7`

## 76) Batch Handoff

See `API_STAGE85.md`.

- CP-89 through CP-97 are recorded.
- Browser UI remains paused while `FE-013` is open.
- Next checkpoint is `CP-99`.

## 77) Frontend Run-Order and Browser Blocker Refresh

See `API_STAGE86.md`.

- frontend joint-test order smoke passed:
  - `total=12`
  - `firstArea=Login and Session`
- browser discovery/preflight:
  - `hasBrowserTarget=false`
  - `status=blocked`
  - `backendReady=true`
  - `candidateApplyEvidenceReady=true`
  - `duplicateApplyCode=409`

## 78) Seed Reset and Post-Seed Readiness Refresh

See `API_STAGE87.md`.

- seed reset verification passed:
  - `checkedTables=15`
  - `requiredAccountsPresent=true`
  - `coreTablesReady=true`
- post-seed readiness passed:
  - `total=4`
  - `passed=4`
  - all readiness flags true

## 79) Lifecycle Support Refresh

See `API_STAGE88.md`.

- lifecycle/dict/pool/recommendation smoke passed:
  - `changedStatus=PAUSED`
  - `candidateCanSeePausedJob=false`
  - dict CRUD and refresh codes `200`
  - `poolSearchCode=200`
  - `recommendCode=200`

## 80) Dedicated Evidence Refresh

See `API_STAGE89.md`.

- quick apply duplicate passed:
  - `duplicateApplyCode=409`
  - `createdInMyList=true`
- interview evaluation persistence passed:
  - `evaluationId=100`
  - `listedEvaluationFound=true`

## 81) Contract Artifact and Snapshot Refresh

See `API_STAGE90.md`.

- contract artifacts refreshed:
  - `endpointCount=93`
  - `controllerCount=13`
  - `rolePolicyCount=6`
  - `sourceMappingCount=93`
  - `duplicateCount=0`
  - `missingRoleCount=0`

## 82) Core Flow and Negative Contract Refresh

See `API_STAGE91.md`.

- negative contract smoke passed:
  - `400/403/404/409`
  - `copilotCode=200`
- core flow passed:
  - `dashboardCode=200`
  - `moveCode=200`
  - `kanbanCode=200`

## 83) Interview and HC Refresh

See `API_STAGE92.md`.

- interview schedule passed:
  - `completedStatus=COMPLETED`
- interview reminder passed:
  - `calendarHasIcs=true`
- HC approval passed:
  - `approve2Status=APPROVED`

## 84) AI Connectivity and Dashboard Refresh

See `API_STAGE93.md`.

- shell AI and Java DeepSeek connectivity returned `200`.
- dashboard smoke returned `200` for all endpoint codes.

## 85) Final Regression and Backend Health

See `API_STAGE94.md`.

- full regression with negative guard passed:
  - `total=3`
  - `passed=3`
  - `businessModulePassed=7`
  - `contractEndpointCount=93`
- backend health bundle passed:
  - `total=3`
  - `passed=3`
  - `durationSeconds=10`

## 86) Batch Handoff

See `API_STAGE95.md`.

- CP-99 through CP-107 are recorded.
- Browser UI remains paused while `FE-013` is open.
- Next checkpoint is `CP-109`.

## 87) Frontend Run-Order and Browser Blocker Refresh

See `API_STAGE96.md`.

- frontend run-order smoke passed:
  - `total=12`
  - `firstArea=Login and Session`
- browser preflight remains blocked by missing `FrontendUrl`, with backend evidence ready.

## 88) Seed Reset and Post-Seed Readiness Refresh

See `API_STAGE97.md`.

- seed reset verification passed:
  - `checkedTables=15`
  - `requiredAccountsPresent=true`
- post-seed readiness passed:
  - `total=4`
  - `passed=4`
  - all readiness flags true

## 89) Lifecycle Support Refresh

See `API_STAGE98.md`.

- lifecycle/dict/pool/recommendation smoke passed:
  - `changedStatus=PAUSED`
  - `candidateCanSeePausedJob=false`
  - dict CRUD and refresh codes `200`
  - `poolSearchCode=200`
  - `recommendCode=200`

## 90) Dedicated Evidence Refresh

See `API_STAGE99.md`.

- quick apply duplicate passed:
  - `duplicateApplyCode=409`
  - `createdInMyList=true`
- interview evaluation persistence passed:
  - `evaluationId=100`
  - `listedEvaluationFound=true`

## 91) Contract Artifact and Snapshot Refresh

See `API_STAGE100.md`.

- contract artifacts refreshed:
  - `endpointCount=93`
  - `controllerCount=13`
  - `rolePolicyCount=6`
  - `sourceMappingCount=93`
  - `duplicateCount=0`

## 92) Core Flow and Negative Contract Refresh

See `API_STAGE101.md`.

- negative contract smoke passed:
  - `400/403/404/409`
  - `copilotCode=200`
- core flow passed:
  - `dashboardCode=200`
  - `moveCode=200`
  - `kanbanCode=200`

## 93) Interview and HC Refresh

See `API_STAGE102.md`.

- interview schedule passed with `completedStatus=COMPLETED`.
- interview reminder passed with `calendarHasIcs=true`.
- HC approval passed with `approve2Status=APPROVED`.

## 94) Offer, Onboarding, and Talent-Pool Refresh

See `API_STAGE103.md`.

- offer idempotency passed with `secondOfferCode=409`.
- onboarding passed with `detailStatus=VERIFIED`.
- talent pool passed with `removeStatus=RESERVE`.

## 95) AI, Regression, and Backend Health

See `API_STAGE104.md`.

- shell AI and Java DeepSeek connectivity returned `200`.
- dashboard smoke returned `200` for all endpoint codes.
- full regression with negative guard passed:
  - `total=3`
  - `passed=3`
  - `businessModulePassed=7`
- backend health bundle passed:
  - `total=3`
  - `passed=3`
  - `durationSeconds=10`

## 96) Batch Handoff

See `API_STAGE105.md`.

- CP-109 through CP-117 are recorded.
- Browser UI remains paused while `FE-013` is open.
- Next checkpoint is `CP-119`.

## 97) Resume Gate Refresh

See `API_STAGE106.md`.

- backend guard passed:
  - `ok=true`
  - `isCurrentWorkspace=true`
  - `ready=true`
- contract snapshot review passed:
  - `endpointCount=93`
  - `endpointDelta=0`
  - `duplicateCount=0`
  - `rolePolicyCount=6`
- browser gate remains blocked:
  - `hasBrowserTarget=false`
  - `status=blocked`
  - `backendReady=true`
  - `candidateApplyEvidenceReady=true`
  - `duplicateApplyCode=409`
  - `canRunBrowserSteps=false`
- CP-120 was completed in section 98; current next checkpoint is `CP-130`.

## 98) Frontend Run-Order and Browser Blocker Refresh

See `API_STAGE107.md`.

- frontend run-order smoke passed:
  - `total=12`
  - `firstArea=Login and Session`
- browser preflight remains blocked by missing `FrontendUrl`, with backend evidence ready.

## 99) Seed Reset and Post-Seed Readiness Refresh

See `API_STAGE108.md`.

- seed reset verification passed:
  - `checkedTables=15`
  - `requiredAccountsPresent=true`
- post-seed readiness passed:
  - `total=4`
  - `passed=4`
  - all readiness flags true

## 100) Lifecycle Support Refresh

See `API_STAGE109.md`.

- lifecycle/dict/pool/recommendation smoke passed:
  - `changedStatus=PAUSED`
  - `candidateCanSeePausedJob=false`
  - dict CRUD and refresh codes `200`
  - `poolSearchCode=200`
  - `recommendCode=200`
  - `recommendCount=3`

## 101) Dedicated Evidence Refresh

See `API_STAGE110.md`.

- quick apply duplicate passed:
  - `duplicateApplyCode=409`
  - `createdInMyList=true`
- interview evaluation persistence passed:
  - `evaluationId=100`
  - `listedEvaluationFound=true`

## 102) Contract Artifact and Snapshot Refresh

See `API_STAGE111.md`.

- contract artifacts refreshed:
  - `endpointCount=93`
  - `controllerCount=13`
  - `rolePolicyCount=6`
  - `sourceMappingCount=93`
  - `duplicateCount=0`

## 103) Core Flow and Negative Contract Refresh

See `API_STAGE112.md`.

- negative contract smoke passed:
  - `400/403/404/409`
  - `copilotCode=200`
- core flow passed:
  - `dashboardCode=200`
  - `moveCode=200`
  - `kanbanCode=200`

## 104) Interview and HC Refresh

See `API_STAGE113.md`.

- interview schedule passed with `completedStatus=COMPLETED`.
- interview reminder passed with `calendarHasIcs=true`.
- HC approval passed with `approve2Status=APPROVED`.

## 105) Offer, Onboarding, and Talent-Pool Refresh

See `API_STAGE114.md`.

- offer idempotency passed with `secondOfferCode=409`.
- onboarding passed with `detailStatus=VERIFIED`.
- talent pool passed with `removeStatus=RESERVE`.

## 106) AI, Regression, and Backend Health

See `API_STAGE115.md`.

- shell AI and Java DeepSeek connectivity returned `200`.
- dashboard smoke returned `200` for all endpoint codes.
- full regression with negative guard passed:
  - `total=3`
  - `passed=3`
  - `businessModulePassed=7`
- backend health bundle passed:
  - `total=3`
  - `passed=3`
  - `durationSeconds=12`

## 107) Batch Handoff

See `API_STAGE116.md`.

- CP-120 through CP-128 are recorded.
- Browser UI remains paused while `FE-013` is open.
- CP-130 was completed in section 108; current next checkpoint is `CP-160`.

## 108) Maintenance Cycle CP-130 Through CP-139

See `API_STAGE117.md` through `API_STAGE126.md`.

- CP-130 through CP-138 evidence is recorded in `MAINTENANCE_CYCLE_REFRESH_CP130_CP139_2026-06-03.md`.
- Batch handoff is recorded in `BATCH_HANDOFF_CP139_2026-06-03.md`.
- Key signals:
  - frontend run order `total=12`
  - browser preflight remains blocked by missing `FrontendUrl`
  - seed/readiness `passed=4/4`
  - quick apply duplicate `409`
  - contract `endpointCount=93`, `duplicateCount=0`
  - negative contracts `400/403/404/409`
  - full regression `passed=3/3`
  - backend health `passed=3/3`

## 109) Maintenance Cycle CP-140 Through CP-149

See `API_STAGE127.md` through `API_STAGE136.md`.

- CP-140 through CP-148 evidence is recorded in `MAINTENANCE_CYCLE_REFRESH_CP140_CP149_2026-06-03.md`.
- Batch handoff is recorded in `BATCH_HANDOFF_CP149_2026-06-03.md`.
- Key signals:
  - frontend run order `total=12`
  - browser preflight remains blocked by missing `FrontendUrl`
  - seed/readiness `passed=4/4`
  - quick apply duplicate `409`
  - contract `endpointCount=93`, `duplicateCount=0`
  - negative contracts `400/403/404/409`
  - full regression `passed=3/3`
  - backend health `passed=3/3`

## 110) Maintenance Cycle CP-150 Through CP-159

See `API_STAGE137.md` through `API_STAGE146.md`.

- CP-150 through CP-158 evidence is recorded in `MAINTENANCE_CYCLE_REFRESH_CP150_CP159_2026-06-03.md`.
- Batch handoff is recorded in `BATCH_HANDOFF_CP159_2026-06-03.md`.
- Key signals:
  - frontend run order `total=12`
  - browser preflight remains blocked by missing `FrontendUrl`
  - seed/readiness `passed=4/4`
  - quick apply duplicate `409`
  - contract `endpointCount=93`, `duplicateCount=0`
  - negative contracts `400/403/404/409`
  - full regression `passed=3/3`
  - backend health `passed=3/3`
- Next checkpoint is `CP-160`.
