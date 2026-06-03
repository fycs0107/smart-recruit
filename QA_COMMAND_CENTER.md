# QA Command Center

This page is the single entry point for local backend validation and first-round joint testing.

Fastest local path:

- `LOCAL_QA_QUICKSTART.md`

## 1) Environment

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-17'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
```

Required services:

- MySQL: `localhost:3306`, database `smart_recruit`
- Redis: `localhost:6379`
- Spring Boot: `http://localhost:8080`

## 2) Data Recovery

Full baseline seed:

```powershell
cmd /c "mysql -uroot -p0107 smart_recruit < sql\seed_full_test_data.sql"
```

Seed reset + verification:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/seed-reset-verify-smoke.ps1 -ApplySeed 1
```

Optional contract edge-case overlay:

```powershell
cmd /c "mysql -uroot -p0107 smart_recruit < sql\seed_contract_edge_cases.sql"
```

## 3) Compile Gate

```powershell
cmd /c mvnw.cmd -q -DskipTests compile
```

## 4) Backend Process Guard

Use this before contract or frontend smoke tests to avoid testing an old backend process on port `8080`.

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard.ps1
```

If the current workspace backend needs to be restarted:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard.ps1 -Restart 1
```

Guard smoke:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1
```

## 5) Fast 5-Minute Check

Use this when you only need to confirm that the app is alive and the core non-AI chain is usable.

```powershell
powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1
powershell -ExecutionPolicy Bypass -File scripts/dashboard-smoke.ps1
```

## 6) Standard 15-Minute Backend Check

Use this before frontend integration or after backend code changes.

```powershell
powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1
powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/api-contract-matrix-smoke.ps1
```

Expected snapshot:

- business modules: `7/7`
- contract endpoints: `93`
- duplicate endpoints: `0`

## 7) Contract Guard Check

Use this when route, role, DTO, or controller behavior may have changed.

```powershell
powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-matrix.ps1
powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-summary.ps1
powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review.ps1
powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1
```

Generated review artifacts:

- `API_CONTRACT_SNAPSHOT.json`
- `API_CONTRACT_SUMMARY.md`
- JSON review stdout from `scripts/contract-snapshot-review.ps1`

Fast JSON review smoke:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review-smoke.ps1
```

## 8) Error-Code Contract Check

Default mode allows DeepSeek to be available or unavailable:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1
```

Strict `503` mode for intentionally unavailable DeepSeek tests:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1 -ExpectDeepSeek503 1
```

## 9) AI Connectivity

```powershell
powershell -ExecutionPolicy Bypass -File scripts/ai-health-check.ps1
powershell -ExecutionPolicy Bypass -File scripts/java-deepseek-connectivity.ps1
```

Interpretation:

- shell pass + Java fail: Java runtime outbound connectivity issue
- both fail: upstream/network/key/url issue

## 10) First-Round Frontend Joint Test Order

Latest prep-pass evidence:

- `FRONTEND_BACKEND_PREP_PASS_2026-06-02.md`
- `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP61_2026-06-02.md`
- `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP62_2026-06-02.md`
- `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP63_2026-06-02.md`
- `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP64_2026-06-02.md`
- `FRONTEND_BROWSER_JOINT_TEST_CP65_2026-06-02.md`
- `FRONTEND_BROWSER_PREFLIGHT_CP66_2026-06-02.md`
- `FRONTEND_BROWSER_URL_RETRY_CP67_2026-06-02.md`
- `FRONTEND_BROWSER_HANDOFF_CP68_2026-06-02.md`
- `BACKEND_HEALTH_REFRESH_CP69_2026-06-02.md`
- `CONTRACT_REFRESH_CP70_2026-06-02.md`
- `DEDICATED_EVIDENCE_REFRESH_CP71_2026-06-02.md`
- `FULL_REGRESSION_REFRESH_CP72_2026-06-02.md`
- `BATCH_HANDOFF_CP73_2026-06-02.md`
- `NEGATIVE_CONTRACT_REFRESH_CP74_2026-06-02.md`
- `AI_CONNECTIVITY_REFRESH_CP75_2026-06-02.md`
- `DASHBOARD_REFRESH_CP76_2026-06-02.md`
- `OFFER_IDEMPOTENCY_REFRESH_CP77_2026-06-02.md`
- `BATCH_HANDOFF_CP78_2026-06-02.md`
- `COMPILE_GATE_CP79_2026-06-02.md`
- `CONTRACT_ARTIFACT_REFRESH_CP80_2026-06-02.md`
- `FULL_REGRESSION_WITH_NEGATIVE_CP81_2026-06-02.md`
- `BACKEND_HEALTH_BUNDLE_CP82_2026-06-02.md`
- `BATCH_HANDOFF_CP83_2026-06-02.md`
- `POST_SEED_READINESS_REFRESH_CP84_2026-06-02.md`
- `DEDICATED_EVIDENCE_REFRESH_CP85_2026-06-02.md`
- `AI_DASHBOARD_REFRESH_CP86_2026-06-02.md`
- `STATE_MACHINE_REFRESH_CP87_2026-06-02.md`
- `BATCH_HANDOFF_CP88_2026-06-02.md`
- `BACKEND_BROWSER_BLOCKER_REFRESH_CP89_2026-06-02.md`
- `SEED_READINESS_REFRESH_CP90_2026-06-02.md`
- `CONTRACT_ARTIFACT_REFRESH_CP91_2026-06-02.md`
- `CORE_NEGATIVE_REFRESH_CP92_2026-06-02.md`
- `INTERVIEW_HC_REFRESH_CP93_2026-06-02.md`
- `AI_DASHBOARD_REFRESH_CP94_2026-06-02.md`
- `STATE_MACHINE_REFRESH_CP95_2026-06-02.md`
- `FULL_REGRESSION_NEGATIVE_CP96_2026-06-02.md`
- `BACKEND_HEALTH_BUNDLE_CP97_2026-06-02.md`
- `BATCH_HANDOFF_CP98_2026-06-02.md`
- `FRONTEND_RUN_ORDER_BLOCKER_REFRESH_CP99_2026-06-02.md`
- `SEED_READINESS_REFRESH_CP100_2026-06-02.md`
- `LIFECYCLE_SUPPORT_REFRESH_CP101_2026-06-02.md`
- `DEDICATED_EVIDENCE_REFRESH_CP102_2026-06-02.md`
- `CONTRACT_ARTIFACT_REFRESH_CP103_2026-06-02.md`
- `CORE_NEGATIVE_REFRESH_CP104_2026-06-02.md`
- `INTERVIEW_HC_REFRESH_CP105_2026-06-02.md`
- `AI_DASHBOARD_REFRESH_CP106_2026-06-02.md`
- `FINAL_REGRESSION_HEALTH_CP107_2026-06-02.md`
- `BATCH_HANDOFF_CP108_2026-06-02.md`
- `FRONTEND_RUN_ORDER_BLOCKER_REFRESH_CP109_2026-06-02.md`
- `SEED_READINESS_REFRESH_CP110_2026-06-02.md`
- `LIFECYCLE_SUPPORT_REFRESH_CP111_2026-06-02.md`
- `DEDICATED_EVIDENCE_REFRESH_CP112_2026-06-02.md`
- `CONTRACT_ARTIFACT_REFRESH_CP113_2026-06-02.md`
- `CORE_NEGATIVE_REFRESH_CP114_2026-06-02.md`
- `INTERVIEW_HC_REFRESH_CP115_2026-06-02.md`
- `STATE_MACHINE_REFRESH_CP116_2026-06-02.md`
- `FINAL_REGRESSION_HEALTH_CP117_2026-06-02.md`
- `BATCH_HANDOFF_CP118_2026-06-02.md`
- `RESUME_GATE_REFRESH_CP119_2026-06-02.md`
- `FRONTEND_RUN_ORDER_BLOCKER_REFRESH_CP120_2026-06-03.md`
- `SEED_READINESS_REFRESH_CP121_2026-06-03.md`
- `LIFECYCLE_SUPPORT_REFRESH_CP122_2026-06-03.md`
- `DEDICATED_EVIDENCE_REFRESH_CP123_2026-06-03.md`
- `CONTRACT_ARTIFACT_REFRESH_CP124_2026-06-03.md`
- `CORE_NEGATIVE_REFRESH_CP125_2026-06-03.md`
- `INTERVIEW_HC_REFRESH_CP126_2026-06-03.md`
- `STATE_MACHINE_REFRESH_CP127_2026-06-03.md`
- `FINAL_REGRESSION_HEALTH_CP128_2026-06-03.md`
- `BATCH_HANDOFF_CP129_2026-06-03.md`

1. Login and dashboard summary
2. Resume upload and OCR parse
3. Candidate job list and quick apply
4. HR application kanban and status move
5. Interview schedule create/confirm/complete
6. Interview evaluation and AI suggestion
7. Offer create/approve/issue/candidate confirm
8. Onboarding submit/verify
9. Talent pool and blacklist flow
10. Contract negative cases for `400/403/404/409`

Browser target discovery:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-target-discovery-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight-smoke.ps1
```

With a frontend URL:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight.ps1 -FrontendUrl http://localhost:5173
```

Current CP-67 status:

- `http://localhost:5173` is not reachable.
- Keep `FE-013` open until the smart-recruit frontend URL is available.
- CP-68 pauses browser UI checkpoints until `FE-013` is closed.

Backend-side refresh after browser pause:

- CP-69 backend readiness `passed=4/4`
- CP-70 contract review `endpointCount=93`, `duplicateCount=0`
- CP-71 dedicated quick apply/evaluation evidence passed
- CP-72 full regression `passed=7/7`
- CP-73 batch handoff complete
- CP-74 negative contract refresh `400/403/404/409`
- CP-75 AI connectivity shell/Java `200`
- CP-76 dashboard analytics codes `200`
- CP-77 offer idempotency second run `409`
- CP-78 batch handoff complete
- CP-79 compile gate passed
- CP-80 contract artifacts refreshed with endpoint count `93`
- CP-81 full regression with negative guard passed (`3/3`)
- CP-82 backend health bundle passed (`3/3`)
- CP-83 batch handoff complete
- CP-84 post-seed readiness passed (`4/4`)
- CP-85 dedicated quick apply/evaluation evidence passed
- CP-86 AI connectivity and dashboard refresh passed
- CP-87 offer/onboarding/talent focused refresh passed
- CP-88 batch handoff complete; browser preflight still requires `FrontendUrl`
- CP-89 backend/browser blocker refresh confirmed backend ready and browser URL missing
- CP-90 seed/readiness passed (`4/4`)
- CP-91 contract artifact refresh stayed at endpoint count `93`
- CP-92 core flow and negative contracts passed
- CP-93 interview schedule/reminder and HC approval passed
- CP-94 AI connectivity and dashboard refresh passed
- CP-95 offer/onboarding/talent focused refresh passed
- CP-96 full regression with negative guard passed (`3/3`)
- CP-97 backend health bundle passed (`3/3`)
- CP-98 batch handoff complete
- CP-99 frontend run order passed (`12`) and browser preflight still requires `FrontendUrl`
- CP-100 seed/readiness passed (`4/4`)
- CP-101 lifecycle/dict/pool/recommend support modules passed
- CP-102 dedicated quick apply/evaluation evidence passed
- CP-103 contract artifact refresh stayed at endpoint count `93`
- CP-104 core flow and negative contracts passed
- CP-105 interview schedule/reminder and HC approval passed
- CP-106 AI connectivity and dashboard refresh passed
- CP-107 final regression and backend health bundle passed
- CP-108 batch handoff complete
- CP-109 frontend run order passed (`12`) and browser preflight still requires `FrontendUrl`
- CP-110 seed/readiness passed (`4/4`)
- CP-111 lifecycle/dict/pool/recommend support modules passed
- CP-112 dedicated quick apply/evaluation evidence passed
- CP-113 contract artifact refresh stayed at endpoint count `93`
- CP-114 core flow and negative contracts passed
- CP-115 interview schedule/reminder and HC approval passed
- CP-116 offer/onboarding/talent focused refresh passed
- CP-117 AI/dashboard, full regression, and backend health passed
- CP-118 batch handoff complete
- CP-119 resume gate refresh passed; backend and contract ready, browser preflight still requires `FrontendUrl`
- CP-120 frontend run order passed (`12`) and browser preflight still requires `FrontendUrl`
- CP-121 seed/readiness passed (`4/4`)
- CP-122 lifecycle/dict/pool/recommend support modules passed
- CP-123 dedicated quick apply/evaluation evidence passed
- CP-124 contract artifact refresh stayed at endpoint count `93`
- CP-125 core flow and negative contracts passed
- CP-126 interview schedule/reminder and HC approval passed
- CP-127 offer/onboarding/talent focused refresh passed
- CP-128 AI/dashboard, full regression, and backend health passed
- CP-129 batch handoff complete
- CP-130 through CP-139 maintenance cycle complete; browser preflight still requires `FrontendUrl`
- CP-140 through CP-149 maintenance cycle complete; browser preflight still requires `FrontendUrl`
- CP-150 through CP-159 maintenance cycle complete; browser preflight still requires `FrontendUrl`

## 11) Recovery Pointer

- latest checkpoint log: `CHECKPOINT_LOG.md`
- latest API contract summary: `API_CONTRACT_SUMMARY.md`
- latest QA dry-run evidence: `QA_DRY_RUN_EVIDENCE_2026-06-02.md`
- latest frontend/backend prep pass: `FRONTEND_BACKEND_PREP_PASS_2026-06-02.md`
- latest joint-test execution evidence: `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP61_2026-06-02.md`, `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP62_2026-06-02.md`, `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP63_2026-06-02.md`, `FRONTEND_BACKEND_JOINT_TEST_EXECUTION_CP64_2026-06-02.md`, `FRONTEND_BROWSER_JOINT_TEST_CP65_2026-06-02.md`, `FRONTEND_BROWSER_PREFLIGHT_CP66_2026-06-02.md`, `FRONTEND_BROWSER_URL_RETRY_CP67_2026-06-02.md`, `FRONTEND_BROWSER_HANDOFF_CP68_2026-06-02.md`, `BATCH_HANDOFF_CP73_2026-06-02.md`, `BATCH_HANDOFF_CP78_2026-06-02.md`, `BATCH_HANDOFF_CP83_2026-06-02.md`, `BATCH_HANDOFF_CP88_2026-06-02.md`, `BATCH_HANDOFF_CP98_2026-06-02.md`, `BATCH_HANDOFF_CP108_2026-06-02.md`, `BATCH_HANDOFF_CP118_2026-06-02.md`, `RESUME_GATE_REFRESH_CP119_2026-06-02.md`, `BATCH_HANDOFF_CP129_2026-06-03.md`, `BATCH_HANDOFF_CP139_2026-06-03.md`, `BATCH_HANDOFF_CP149_2026-06-03.md`, `BATCH_HANDOFF_CP159_2026-06-03.md`
- frontend issue intake board: `FRONTEND_TRIAGE_BOARD.md`
- local QA quickstart: `LOCAL_QA_QUICKSTART.md`
- resume command format: `继续上次检查点 CP-xx`

