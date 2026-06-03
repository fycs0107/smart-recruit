# Smoke Test Result

Environment:

- Java: `C:\Program Files\Java\jdk-17`
- MySQL: localhost:3306, database `smart_recruit`
- Redis: `D:\syy\redis\redis-server.exe`, localhost:6379
- Spring Boot: localhost:8080

## Passed

- `POST /sys/user/login`
  - result: 200

- `GET /sys/job/list`
  - result: 200
  - seeded jobs: 3

- `GET /sys/department/tree`
  - result: 200
  - root departments: 1

- `GET /sys/dashboard/summary`
  - result: 200

- `POST /sys/candidate/quickApply`
  - result: 200
  - generated application id: 3

- duplicate `POST /sys/candidate/quickApply`
  - result: 500
  - message: `Application already exists.`

- `GET /sys/application/myList`
  - result: 200

- `GET /sys/application/kanban`
  - result: 200

- `POST /sys/application/move`
  - result: 200
  - moved status: `INTERVIEW`

- `GET /sys/application/timeline/3`
  - result: 200
  - log count: 2

- `POST /sys/application/generateCopilot`
  - result: 200
  - radar: present
  - questions: 5

- `POST /sys/interview/evaluate`
  - result: 200
  - evaluation id: 1

- `GET /sys/interview/detail/3`
  - result: 200
  - latest evaluation: present

- `scripts/smoke-test.ps1`
  - result: passed
  - application id: 3
  - copilot questions: 5
  - latest generated evaluation id: 3

- after `ApplicationFlowService` refactor
  - result: passed
  - transaction-backed application flow smoke succeeded

## Notes

- The existing local schema had legacy tables. Compatibility migration was required and applied.
- `biz_application` now dual-writes legacy `job_id/current_stage` and new `job_post_id/status`.
- `hr_department` now dual-writes legacy `dept_name/leader_id` and new `name/manager_user_id`.

## CP-13 Verification (2026-06-01)

- compile command
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- smoke script
  - `powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1`
  - result: passed
  - response snapshot:
    - `loginCode=200`
    - `dashboardCode=200`
    - `moveCode=200`
    - `copilotCode=200`
    - `copilotQuestionCount=5`
    - `evaluationCode=200`
    - `evaluationId=4`

## CP-14 Verification (2026-06-01)

- compile command
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- smoke script
  - `powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1`
  - result: passed
  - response snapshot:
    - `loginCode=200`
    - `dashboardCode=200`
    - `moveCode=200`
    - `copilotCode=200`
    - `copilotQuestionCount=5`
    - `evaluationCode=200`
    - `evaluationId=5`

## CP-15 Verification (2026-06-01)

- compile command
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- smoke script
  - `powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1`
  - result: passed
  - response snapshot:
    - `loginCode=200`
    - `jobTotal=3`
    - `dashboardCode=200`
    - `moveCode=200`
    - `copilotCode=200`
    - `evaluationCode=200`
    - `evaluationId=6`

- focused query endpoint check
  - `GET /sys/candidate/jobs?pageNo=1&pageSize=2` -> `code=200`, `records=2`, `total=3`
  - `GET /sys/candidate/jobDetail/1` -> `code=200`
  - `GET /sys/application/myList?pageNo=1&pageSize=2` -> `code=200`, `records=1`, `total=1`
  - `GET /sys/application/kanban` -> `code=200`, `INTERVIEW=1`

## CP-16 Verification (2026-06-01)

- compile command
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- core smoke script (no DeepSeek dependency)
  - `powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1`
  - result: passed
  - snapshot:
    - `loginCode=200`
    - `candidateJobsCode=200`
    - `jobListCode=200`
    - `dashboardCode=200`
    - `moveCode=200`
    - `kanbanCode=200`

- full smoke script (with DeepSeek dependency)
  - `powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1`
  - result: partially blocked by external dependency
  - snapshot:
    - `copilotCode=500`
    - `evaluationCode=500`
    - message: `DeepSeek request failed after 3 attempts. Last error: ConnectException: Connection timed out: no further information`

- AI health check script (PowerShell direct call)
  - `powershell -ExecutionPolicy Bypass -File scripts/ai-health-check.ps1`
  - result: passed (`ok=true`, `hasChoices=true`)

## CP-17 Verification (2026-06-01)

- compile command
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- Java runtime connectivity check
  - `powershell -ExecutionPolicy Bypass -File scripts/java-deepseek-connectivity.ps1`
  - result: failed (`HttpConnectTimeoutException`)

- API behavior after business-code hardening
  - `POST /sys/application/generateCopilot` -> `code=503` when DeepSeek is unreachable
  - `POST /sys/interview/evaluate` -> `code=503` when DeepSeek is unreachable

- smoke scripts
  - `scripts/smoke-test-core.ps1` -> passed
  - `scripts/smoke-test.ps1` -> partial (AI endpoints return 503, core chain remains 200)

## CP-18 Verification (2026-06-01)

- compile command
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- dashboard analytics endpoint check
  - `GET /sys/dashboard/interviewStats` -> `code=200`, `evaluationCount=6`
  - `GET /sys/dashboard/jobFunnel?limit=5` -> `code=200`, `rows=3`

## CP-19 Verification (2026-06-01)

- compile command
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- dashboard conversion/leaderboard check
  - `GET /sys/dashboard/conversionMetrics` -> `code=200`, `totalApplications=1`
  - `GET /sys/dashboard/interviewerLeaderboard?limit=5` -> `code=200`, `rows=1`

## CP-20 Verification (2026-06-01)

- compile command
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- dashboard process-intelligence check
  - `GET /sys/dashboard/interviewerScoreDispersion?limit=5` -> `code=200`, `rows=1`
  - `GET /sys/dashboard/jobOfferConversionRanking?limit=5` -> `code=200`, `rows=1`

## CP-21 Verification (2026-06-01)

- compile command
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- dashboard health-monitoring check
  - `GET /sys/dashboard/offerQualitySummary` -> `code=200`, `offerRate=0.0`
  - `GET /sys/dashboard/applicationAgingBuckets` -> `code=200`, `rows=4`

## CP-23 Verification (2026-06-01)

- compile command
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- status-aggregation path checks
  - `GET /sys/dashboard/conversionMetrics` -> `code=200`, `totalApplications=1`
  - `GET /sys/dashboard/offerQualitySummary` -> `code=200`, `activePipelineCount=1`

## CP-26 Verification (2026-06-01)

- dashboard smoke script
  - `powershell -ExecutionPolicy Bypass -File scripts/dashboard-smoke.ps1`
  - result: passed
  - key snapshot:
    - `summaryCode=200`
    - `interviewStatsCode=200`
    - `jobFunnelCode=200`
    - `conversionCode=200`
    - `leaderboardCode=200`
    - `dispersionCode=200`
    - `offerRankingCode=200`
    - `offerSummaryCode=200`
    - `agingCode=200`

## CP-28 Verification (2026-06-01)

- compile command
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- batch move and transition-matrix check
  - `POST /sys/application/batchMove` to `REJECTED` -> `code=200`, `movedCount=1`
  - invalid backflow `REJECTED -> SCREENING` -> `code=500`, message:
    - `Invalid status transition: REJECTED -> SCREENING`

## CP-29 Verification (2026-06-01)

- smoke script transition adaptation check
  - `scripts/smoke-test-core.ps1` -> passed
    - `fromStatus=REJECTED`, `targetStatus=REJECTED`, `moveCode=200`
  - `scripts/smoke-test.ps1` -> passed
    - `moveCode=200`
    - `copilotCode=200`
    - `evaluationCode=200`
    - `evaluationId=7`

## CP-30 Verification (2026-06-01)

- migration + seed
  - `source sql/smart_recruit_v8_lifecycle_dict.sql`
  - `source sql/seed_sys_dict.sql`
  - result: passed on legacy `sys_dict` schema (auto-upgraded to `dict_code/dict_label/sort_no/enabled/...`)

- compile command
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- lifecycle/dict/resume-pool smoke
  - `powershell -ExecutionPolicy Bypass -File scripts/lifecycle-dict-pool-smoke.ps1`
  - result: passed
  - key snapshot:
    - `changeStatusCode=200`
    - `markUrgentCode=200`
    - `pausedJobVisibleInJobList=true`
    - `candidateCanSeePausedJob=false`
    - `dictItemsCode=200`
    - `dictCreateCode=200`
    - `dictUpdateCode=200`
    - `dictRefreshCode=200`
    - `dictDeleteCode=200`
    - `poolSearchCode=200`

## CP-31 Verification (2026-06-01)

- compile command (JDK17)
  - `$env:JAVA_HOME='C:\Program Files\Java\jdk-17'`
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- candidate recommendation endpoint
  - `GET /sys/candidate/recommendJobs?limit=5`
  - result: `code=200`
  - snapshot:
    - `recommendCount=5`
    - `recommendTopScore=63`

- integrated smoke rerun
  - `powershell -ExecutionPolicy Bypass -File scripts/lifecycle-dict-pool-smoke.ps1`
  - result: passed
  - snapshot:
    - `recommendCode=200`
    - `recommendCount=5`
    - `recommendTopScore=63`

- full chain sanity check
  - `powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1`
  - result: passed
  - snapshot:
    - `copilotCode=200`
    - `evaluationCode=200`
    - `evaluationId=8`

## CP-32 Verification (2026-06-01)

- migration + seed
  - `source sql/smart_recruit_v9_offer_flow.sql`
  - `source sql/seed_sys_dict.sql`
  - result: passed

- compile command (JDK17)
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- offer flow smoke
  - `powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke.ps1`
  - result: passed
  - snapshot:
    - `applicationStatus=OFFERED`
    - `createOfferCode=200`
    - `submitStatus=PENDING_APPROVAL`
    - `approveStatus=APPROVED`
    - `issueStatus=CANDIDATE_PENDING`
    - `confirmStatus=CANDIDATE_ACCEPTED`
    - `detailCode=200`
    - `myListCode=200`
    - `listCode=200`

- regression sanity
  - `powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1`
  - result: passed
  - snapshot:
    - `loginCode=200`
    - `dashboardCode=200`
    - `kanbanCode=200`

## CP-33 Verification (2026-06-01)

- migration + full seed recovery
  - `source sql/smart_recruit_v10_talent_pool.sql`
  - `source sql/seed_full_test_data.sql`
  - result: passed

- compile command (JDK17)
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- talent pool smoke
  - `powershell -ExecutionPolicy Bypass -File scripts/talent-pool-smoke.ps1`
  - result: passed
  - snapshot:
    - `upsertCode=200`
    - `moveCode=200`
    - `blacklistCode=200`
    - `removeCode=200`
    - `detailCode=200`
    - `blacklistListCode=200`

- core regression smoke (serial run)
  - `powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1`
  - result: passed
  - snapshot:
    - `loginCode=200`
    - `dashboardCode=200`
    - `kanbanCode=200`

- offer regression smoke (serial run)
  - `powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke.ps1`
  - result: passed
  - snapshot:
    - `createOfferCode=200`
    - `submitStatus=PENDING_APPROVAL`
    - `approveStatus=APPROVED`
    - `issueStatus=CANDIDATE_PENDING`
    - `confirmStatus=CANDIDATE_ACCEPTED`

## CP-34 Verification (2026-06-01)

- migration + full seed recovery
  - `source sql/smart_recruit_v11_interview_schedule.sql`
  - `source sql/seed_full_test_data.sql`
  - result: passed

- compile command (JDK17)
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- interview schedule smoke
  - `powershell -ExecutionPolicy Bypass -File scripts/interview-schedule-smoke.ps1`
  - result: passed
  - snapshot:
    - `createCode=200`
    - `notifyCandidateCode=200`
    - `notifyInterviewerCode=200`
    - `candidateConfirmCode=200`
    - `interviewerConfirmCode=200`
    - `completeCode=200`
    - `detailStatus=COMPLETED`

- regression smoke (serial run)
  - `powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1` -> passed
  - `powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke.ps1` -> passed
  - `powershell -ExecutionPolicy Bypass -File scripts/talent-pool-smoke.ps1` -> passed

## CP-35 Verification (2026-06-01)

- migration + full seed recovery
  - `source sql/smart_recruit_v12_hc_request.sql`
  - `source sql/seed_full_test_data.sql`
  - result: passed

- compile command (JDK17)
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- hc flow smoke
  - `powershell -ExecutionPolicy Bypass -File scripts/hc-approval-smoke.ps1`
  - result: passed
  - snapshot:
    - `createCode=200`
    - `submitStatus=PENDING_MANAGER`
    - `approve1Status=PENDING_HRBP`
    - `approve2Status=APPROVED`
    - `detailStatus=APPROVED`

## CP-36 Verification (2026-06-01)

- migration + full seed recovery
  - `source sql/smart_recruit_v13_onboarding_profile.sql`
  - `source sql/seed_full_test_data.sql`
  - result: passed

- compile command (JDK17)
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- onboarding flow smoke
  - `powershell -ExecutionPolicy Bypass -File scripts/onboarding-smoke.ps1`
  - result: passed
  - snapshot:
    - `submitCode=200`
    - `submitStatus=SUBMITTED`
    - `verifyCode=200`
    - `verifyStatus=VERIFIED`
    - `detailStatus=VERIFIED`

## CP-37 Verification (2026-06-01)

- migration + full seed recovery
  - `source sql/smart_recruit_v14_interview_reminder.sql`
  - `source sql/seed_full_test_data.sql`
  - result: passed

- compile command (JDK17)
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- reminder/calendar smoke
  - `powershell -ExecutionPolicy Bypass -File scripts/interview-reminder-smoke.ps1`
  - result: passed
  - snapshot:
    - `upcomingCode=200`
    - `pendingCode=200`
    - `calendarCode=200`
    - `calendarHasIcs=true`

- regression smoke (serial run)
  - `powershell -ExecutionPolicy Bypass -File scripts/interview-schedule-smoke.ps1` -> passed
  - `powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1` -> passed
  - `powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke.ps1` -> passed
  - `powershell -ExecutionPolicy Bypass -File scripts/talent-pool-smoke.ps1` -> passed

## CP-38 Verification (2026-06-01)

- integrated full regression bundle
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1`
  - result: passed
- snapshot:
  - `total=7`
  - `passed=7`
  - module coverage:
    - HC approval
    - onboarding
    - interview reminder
    - interview schedule
    - core flow
    - offer flow
    - talent pool

## CP-39 Verification (2026-06-01)

- compile command (JDK17)
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- contract normalization regression check
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1`
  - result: passed
  - snapshot:
    - `total=7`
    - `passed=7`

## CP-40 Verification (2026-06-01)

- compile command (JDK17)
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- service exception hardening regression check
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1`
  - result: passed
  - snapshot:
    - `total=7`
    - `passed=7`
    - `serviceRuntimeExceptionCount=0` (service package business throws migrated to `BizException`)

## CP-41 Verification (2026-06-01)

- compile command (JDK17)
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- AI utility contract hardening regression check
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1`
  - result: passed
  - snapshot:
    - `total=7`
    - `passed=7`
    - `globalRuntimeExceptionThrowCount=0` (project source no ad-hoc `throw new RuntimeException(...)`)

## CP-42 Verification (2026-06-01)

- compile command (JDK17)
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- full regression check
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1`
  - result: passed
  - snapshot:
    - `total=7`
    - `passed=7`

- negative contract smoke on latest build
  - started temporary latest-code app on `http://localhost:18080`
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1 -BaseUrl http://localhost:18080 -ExpectDeepSeek503 0`
  - snapshot:
    - `badRequestCode=400`
    - `forbiddenCode=403`
    - `notFoundCode=404`
    - `conflictCode=409`
    - `copilotCode=200` (DeepSeek available in this run)

## CP-43 Verification (2026-06-01)

- seed execution
  - `cmd /c "mysql -uroot -p0107 smart_recruit < sql\\seed_full_test_data.sql"` -> passed
  - `cmd /c "mysql -uroot -p0107 smart_recruit < sql\\seed_contract_edge_cases.sql"` -> passed

- regression guard after seed evolution
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1`
  - result: passed
  - snapshot:
    - `total=7`
    - `passed=7`

## CP-44 Verification (2026-06-02)

- API contract matrix smoke
  - `powershell -ExecutionPolicy Bypass -File scripts/api-contract-matrix-smoke.ps1`
  - result: passed
  - snapshot:
    - `endpointCount=93`
    - `sourceMappingCount=93`
    - `duplicateCount=0`
    - `unknownMethodCount=0`
    - `missingRoleCount=0`

- compile command (JDK17)
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

- full regression check
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1`
  - result: passed
  - snapshot:
    - `total=7`
    - `passed=7`

## CP-45 Verification (2026-06-02)

- combined regression with contract matrix guard
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1`
  - result: passed
  - snapshot:
    - `total=2`
    - `passed=2`
    - `businessModuleTotal=7`
    - `businessModulePassed=7`
    - `contractEndpointCount=93`
    - `includeNegativeContract=0`

- compile command (JDK17)
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

## CP-46 Verification (2026-06-02)

- API contract summary generation
  - `powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-summary.ps1`
  - result: passed
  - snapshot:
    - `endpointCount=93`
    - `controllerCount=13`
    - `rolePolicyCount=6`

- combined regression with contract matrix guard
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1`
  - result: passed
  - snapshot:
    - `total=2`
    - `passed=2`
    - `businessModuleTotal=7`
    - `businessModulePassed=7`
    - `contractEndpointCount=93`

- compile command (JDK17)
  - `mvnw.cmd -q -DskipTests compile`
  - result: passed

## CP-47 Verification (2026-06-02)

- QA command center review
  - `Get-Content QA_COMMAND_CENTER.md | Select-Object -First 80`
  - result: readable command-entry sections present

- combined regression with contract matrix guard
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1`
  - result: passed
  - snapshot:
    - `total=2`
    - `passed=2`
    - `businessModuleTotal=7`
    - `businessModulePassed=7`
    - `contractEndpointCount=93`

## CP-48 Verification (2026-06-02)

- frontend joint-test checklist review
  - `Get-Content FRONTEND_JOINT_TEST_CHECKLIST.md | Select-Object -First 80`
  - result: readable scenario checklist present

- combined regression with contract matrix guard
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1`
  - result: passed
  - snapshot:
    - `total=2`
    - `passed=2`
    - `businessModuleTotal=7`
    - `businessModulePassed=7`
    - `contractEndpointCount=93`

## CP-49 Verification (2026-06-02)

- frontend issue template review
  - `Get-Content FRONTEND_ISSUE_TEMPLATES.md | Select-Object -First 100`
  - result: readable template sections present

- combined regression with contract matrix guard
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1`
  - result: passed
  - snapshot:
    - `total=2`
    - `passed=2`
    - `businessModuleTotal=7`
    - `businessModulePassed=7`
    - `contractEndpointCount=93`

## CP-50 Verification (2026-06-02)

- morning handoff index review
  - `Get-Content MORNING_HANDOFF_INDEX_2026-06-02.md | Select-Object -First 120`
  - result: readable handoff index present

- combined regression with contract matrix guard
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1`
  - result: passed
  - snapshot:
    - `total=2`
    - `passed=2`
    - `businessModuleTotal=7`
    - `businessModulePassed=7`
    - `contractEndpointCount=93`

## CP-51 Verification (2026-06-02)

- backend health bundle
  - `powershell -ExecutionPolicy Bypass -File scripts/backend-health-bundle.ps1`
  - result: passed
  - snapshot:
    - `total=3`
    - `passed=3`
    - `durationSeconds=11`
    - `matrixEndpointCount=93`
    - `summaryEndpointCount=93`
    - `contractSmokeEndpointCount=93`
    - `duplicateCount=0`
    - `businessModulePassed=7`
    - `contractEndpointCount=93`

## CP-52 Verification (2026-06-02)

- contract negative smoke after backend restart
  - `powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1`
  - result: passed
  - snapshot:
    - `adminLoginCode=200`
    - `candidateLoginCode=200`
    - `badRequestCode=400`
    - `forbiddenCode=403`
    - `notFoundCode=404`
    - `conflictCode=409`
    - `copilotCode=200`
    - `copilotStrict503=0`

- backend health bundle after backend restart
  - `powershell -ExecutionPolicy Bypass -File scripts/backend-health-bundle.ps1`
  - result: passed
  - snapshot:
    - `total=3`
    - `passed=3`
    - `durationSeconds=13`
    - `matrixEndpointCount=93`
    - `summaryEndpointCount=93`
    - `contractSmokeEndpointCount=93`
    - `duplicateCount=0`
    - `businessModulePassed=7`
    - `contractEndpointCount=93`

- dry-run note
  - an older project backend process on port `8080` caused the first negative smoke attempt to return stale `500`
  - restarting the project backend aligned runtime behavior with current source and restored the expected `400`

## CP-53 Verification (2026-06-02)

- backend process guard smoke
  - RED command:
    - `powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1`
  - RED result:
    - failed while `scripts/backend-process-guard.ps1` was missing
  - GREEN command:
    - `powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1`
  - GREEN result: passed
  - snapshot:
    - `ok=true`
    - `port=8080`
    - `processId=37840`
    - `isCurrentWorkspace=true`
    - `ready=true`
    - `action=check`

## CP-54 Verification (2026-06-02)

- frontend triage board read check
  - `Select-String -Path FRONTEND_TRIAGE_BOARD.md -Pattern "Quick Evidence Commands|Intake Table|Triage Rules|Minimal Issue Record"`
  - result: passed
  - anchors:
    - `Quick Evidence Commands`
    - `Intake Table`
    - `Triage Rules`
    - `Minimal Issue Record`

## CP-55 Verification (2026-06-02)

- frontend joint-test executable checklist smoke
  - RED command:
    - `powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order-smoke.ps1`
  - RED result:
    - failed while `scripts/frontend-joint-test-order.ps1` was missing
  - GREEN command:
    - `powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order-smoke.ps1`
  - GREEN result: passed
  - snapshot:
    - `ok=true`
    - `total=12`
    - `firstArea=Login and Session`
    - `hasGuardCommand=true`
    - `hasContractNegativeCommand=true`

## CP-56 Verification (2026-06-02)

- seed reset verification smoke
  - RED command:
    - `powershell -ExecutionPolicy Bypass -File scripts/seed-reset-verify-smoke.ps1 -ApplySeed 0`
  - RED result:
    - failed while `scripts/seed-reset-verify.ps1` was missing
  - GREEN command:
    - `powershell -ExecutionPolicy Bypass -File scripts/seed-reset-verify-smoke.ps1 -ApplySeed 0`
  - GREEN result: passed
  - snapshot:
    - `ok=true`
    - `applySeed=0`
    - `requiredAccountsPresent=true`
    - `coreTablesReady=true`
    - `checkedTables=15`

- full seed reset + verification
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/seed-reset-verify-smoke.ps1 -ApplySeed 1`
  - result: passed
  - snapshot:
    - `ok=true`
    - `applySeed=1`
    - `requiredAccountsPresent=true`
    - `coreTablesReady=true`
    - `checkedTables=15`

## CP-57 Verification (2026-06-02)

- post-seed readiness bundle smoke
  - RED command:
    - `powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 0`
  - RED result:
    - failed while `scripts/post-seed-readiness-bundle.ps1` was missing
  - GREEN command:
    - `powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 0`
  - GREEN result: passed
  - snapshot:
    - `total=4`
    - `passed=4`
    - `seedReady=true`
    - `backendReady=true`
    - `contractReady=true`
    - `healthReady=true`

- post-seed readiness with full seed reset
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1`
  - result: passed
  - snapshot:
    - `total=4`
    - `passed=4`
    - `seedReady=true`
    - `backendReady=true`
    - `contractReady=true`
    - `healthReady=true`

- usage note
  - `-ApplySeed 1` is the standard pre-frontend command
  - `-ApplySeed 0` is only a current-state check and may fail after business-flow smoke tests mutate offer/application tables

## CP-58 Verification (2026-06-02)

- local QA quickstart read check
  - `Select-String -Path LOCAL_QA_QUICKSTART.md -Pattern "Shortest Path|If Something Fails|Frontend Joint-Test Files"`
  - result: passed
  - anchors:
    - `Shortest Path`
    - `If Something Fails`
    - `Frontend Joint-Test Files`

## CP-59 Verification (2026-06-02)

- contract snapshot review smoke
  - RED command:
    - `powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review-smoke.ps1`
  - RED result:
    - failed before the review helper returned scalar `rolePolicyCount` and nested drift summaries
  - GREEN command:
    - `powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review-smoke.ps1`
  - GREEN result: passed
  - snapshot:
    - `ok=true`
    - `endpointCount=93`
    - `endpointDelta=0`
    - `duplicateCount=0`
    - `rolePolicyCount=6`
    - `endpoint.actualCount=93`
    - `duplicate.count=0`
    - `missingRole.count=0`

- temporary drift fixture
  - mutation:
    - duplicated one endpoint in a temp snapshot
    - removed one `rolePolicy` in the same temp snapshot
  - result: passed
  - snapshot:
    - `ok=false`
    - `endpointCount=94`
    - `endpointDelta=1`
    - `sourceMappingDelta=-1`
    - `duplicateCount=1`
    - `duplicateKey=GET /sys/job/detail/{id}`
    - `missingRoleCount=1`
    - `missingRolePath=/sys/job/list`

## CP-60 Verification (2026-06-02)

- frontend/backend joint-test prep pass
  - backend guard command:
    - `powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1`
  - backend guard result:
    - `ok=true`
    - `isCurrentWorkspace=true`
    - `ready=true`
  - readiness command:
    - `powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1`
  - readiness result:
    - `ok=true`
    - `total=4`
    - `passed=4`
    - `seedReady=true`
    - `backendReady=true`
    - `contractReady=true`
    - `healthReady=true`
  - contract review smoke command:
    - `powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review-smoke.ps1`
  - contract review smoke result:
    - `ok=true`
    - `endpointCount=93`
    - `endpointDelta=0`
    - `duplicateCount=0`
    - `rolePolicyCount=6`
  - full contract review command:
    - `powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review.ps1`
  - full contract review result:
    - `ok=true`
    - `sourceMappingCount=93`
    - `sourceMappingDelta=0`
    - `missingRoleCount=0`
    - `duplicate.count=0`
    - `missingRole.count=0`
  - joint-test order command:
    - `powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order.ps1`
  - joint-test order result:
    - `total=12`
    - `firstArea=Login and Session`

## CP-61 Verification (2026-06-02)

- frontend/backend joint-test execution steps 1-4
  - readiness command:
    - `powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1`
  - readiness result:
    - `ok=true`
    - `total=4`
    - `passed=4`
  - backend guard:
    - `ok=true`
    - `isCurrentWorkspace=true`
    - `ready=true`
  - dashboard smoke:
    - all dashboard codes returned `200`
    - `jobFunnelRows=4`
    - `agingRows=4`
  - AI health:
    - `ok=true`
    - `statusCode=200`
    - `hasChoices=true`
  - core flow:
    - `loginCode=200`
    - `candidateJobsCode=200`
    - `jobListCode=200`
    - `moveCode=200`
    - `kanbanCode=200`

## CP-62 Verification (2026-06-02)

- offer flow idempotency regression
  - RED command:
    - `powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke-idempotency-smoke.ps1`
  - RED result:
    - second offer-flow run failed with `Offer already exists for this application`
  - GREEN command:
    - `powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke-idempotency-smoke.ps1`
  - GREEN result:
    - `ok=true`
    - `firstOfferCode=200`
    - `firstOfferStatus=CANDIDATE_ACCEPTED`
    - `secondOfferCode=409`
    - `secondOfferStatus=CANDIDATE_ACCEPTED`

- frontend/backend joint-test execution steps 5-8
  - readiness command:
    - `powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1`
  - readiness result:
    - `ok=true`
    - `total=4`
    - `passed=4`
  - application kanban evidence:
    - `kanbanCode=200`
    - `moveCode=200`
  - interview schedule:
    - `scheduleId=101`
    - `completedStatus=COMPLETED`
    - `detailStatus=COMPLETED`
  - interview reminder:
    - `calendarHasIcs=true`
  - offer flow:
    - `reusedExistingOffer=true`
    - `createOfferCode=409`
    - `confirmStatus=CANDIDATE_ACCEPTED`

## CP-63 Verification (2026-06-02)

- frontend/backend joint-test execution steps 9-12
  - readiness command:
    - `powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1`
  - readiness result:
    - `ok=true`
    - `total=4`
    - `passed=4`
  - onboarding:
    - `submitCode=200`
    - `verifyCode=200`
    - `detailStatus=VERIFIED`
  - talent pool:
    - `blacklistStatus=BLACKLISTED`
    - `removeStatus=RESERVE`
    - `detailBlacklistFlag=0`
  - HC approval:
    - `approve2Status=APPROVED`
    - `detailStatus=APPROVED`
  - contract negative:
    - `badRequestCode=400`
    - `forbiddenCode=403`
    - `notFoundCode=404`
    - `conflictCode=409`
    - `copilotCode=200`

## CP-64 Verification (2026-06-02)

- dedicated quick-apply duplicate smoke:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/quick-apply-duplicate-smoke.ps1`
  - result:
    - `ok=true`
    - `loginCode=200`
    - `jobsCode=200`
    - `recommendCode=200`
    - `firstApplyCode=200`
    - `applicationId=100`
    - `applicationStatus=APPLIED`
    - `duplicateApplyCode=409`
    - `createdInMyList=true`

- dedicated interview evaluation persistence smoke:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/interview-evaluation-smoke.ps1`
  - result:
    - `ok=true`
    - `loginCode=200`
    - `evaluateCode=200`
    - `applicationId=2`
    - `evaluationId=100`
    - `hasAiSuggestion=true`
    - `latestEvaluationId=100`
    - `listCode=200`
    - `listedEvaluationFound=true`

- frontend joint-test run order:
  - Step 4 evidence command:
    - `scripts/quick-apply-duplicate-smoke.ps1`
  - Step 5 evidence command:
    - `scripts/smoke-test-core.ps1`
  - Step 7 evidence command:
    - `scripts/interview-evaluation-smoke.ps1`
  - checklist smoke:
    - `ok=true`
    - `total=12`

## CP-65 Verification (2026-06-02)

- frontend browser target discovery smoke:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-target-discovery-smoke.ps1`
  - result:
    - `ok=true`
    - `frontendMarkerCount=0`
    - `candidateUrlCount=3`
    - `hasBrowserTarget=false`
    - `backendJsonOnly=true`
    - `nextAction=Provide or start the smart-recruit frontend URL before browser-side UI validation.`

- full browser target discovery:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-target-discovery.ps1`
  - result:
    - `http://localhost:3000` unreachable
    - `http://localhost:5173` unreachable
    - `http://localhost:8080` reachable as backend JSON

## CP-66 Verification (2026-06-02)

- frontend browser session/apply preflight:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight.ps1`
  - result:
    - `ok=true`
    - `status=blocked`
    - `backendReady=true`
    - `candidateApplyEvidenceReady=true`
    - `duplicateApplyCode=409`

## CP-67 Verification (2026-06-02)

- frontend browser session/apply preflight with concrete frontend URL:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight.ps1 -FrontendUrl http://localhost:5173`
  - result:
    - `ok=true`
    - `status=blocked`
    - `frontendUrl=http://localhost:5173`
    - `backendReady=true`
    - `candidateApplyEvidenceReady=true`
    - `duplicateApplyCode=409`
    - `browserTargetReady=false`
    - `canRunBrowserSteps=false`
    - blocker: `FrontendUrl is not reachable.`

## CP-68 Verification (2026-06-02)

- browser-track handoff:
  - artifact:
    - `FRONTEND_BROWSER_HANDOFF_CP68_2026-06-02.md`
  - resume commands:
    - `powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-target-discovery-smoke.ps1`
    - `powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight.ps1 -FrontendUrl <frontend-url>`
  - resume condition:
    - `status=ready`
    - `browserTargetReady=true`
    - `canRunBrowserSteps=true`
  - active blocker:
    - `FE-013`

## CP-69 Verification (2026-06-02)

- backend process guard:
  - `ok=true`
  - `port=8080`
  - `isCurrentWorkspace=true`
  - `ready=true`
- post-seed readiness:
  - `ok=true`
  - `total=4`
  - `passed=4`
  - `seedReady=true`
  - `backendReady=true`
  - `contractReady=true`
  - `healthReady=true`

## CP-70 Verification (2026-06-02)

- contract snapshot review:
  - `ok=true`
  - `endpointCount=93`
  - `endpointDelta=0`
  - `duplicateCount=0`
  - `rolePolicyCount=6`
- API contract matrix:
  - `endpointCount=93`
  - `sourceMappingCount=93`
  - `duplicateCount=0`
  - `unknownMethodCount=0`
  - `missingRoleCount=0`

## CP-71 Verification (2026-06-02)

- quick apply duplicate:
  - `firstApplyCode=200`
  - `applicationId=100`
  - `duplicateApplyCode=409`
  - `createdInMyList=true`
- interview evaluation persistence:
  - `evaluateCode=200`
  - `evaluationId=100`
  - `hasAiSuggestion=true`
  - `latestEvaluationId=100`
  - `listedEvaluationFound=true`

## CP-72 Verification (2026-06-02)

- full regression:
  - `total=7`
  - `passed=7`
  - modules passed: HC Approval, Onboarding, Interview Reminder, Interview Schedule, Core Flow, Offer Flow, Talent Pool

## CP-73 Verification (2026-06-02)

- batch handoff:
  - CP-69 backend health refresh recorded
  - CP-70 contract review refresh recorded
  - CP-71 dedicated evidence refresh recorded
  - CP-72 full regression refresh recorded
  - browser UI remains paused while `FE-013` is open

## CP-74 Verification (2026-06-02)

- negative contract smoke:
  - `badRequestCode=400`
  - `forbiddenCode=403`
  - `notFoundCode=404`
  - `conflictCode=409`
  - `copilotCode=200`

## CP-75 Verification (2026-06-02)

- shell AI health:
  - `ok=true`
  - `statusCode=200`
  - `hasChoices=true`
- Java DeepSeek connectivity:
  - `ok=true`
  - `statusCode=200`

## CP-76 Verification (2026-06-02)

- dashboard smoke:
  - all dashboard endpoint codes returned `200`
  - `jobFunnelRows=4`
  - `leaderboardRows=1`
  - `dispersionRows=1`
  - `offerRankingRows=4`
  - `agingRows=4`

## CP-77 Verification (2026-06-02)

- offer flow idempotency:
  - `ok=true`
  - `firstOfferCode=200`
  - `firstOfferStatus=CANDIDATE_ACCEPTED`
  - `secondOfferCode=409`
  - `secondOfferStatus=CANDIDATE_ACCEPTED`

## CP-78 Verification (2026-06-02)

- batch handoff:
  - CP-74 negative contract refresh recorded
  - CP-75 AI connectivity refresh recorded
  - CP-76 dashboard analytics refresh recorded
  - CP-77 offer idempotency refresh recorded
  - browser UI remains paused while `FE-013` is open
    - `browserTargetReady=false`
    - `canRunBrowserSteps=false`
    - blocker: `FrontendUrl is required before browser-side login/apply validation.`

- frontend browser session/apply preflight smoke:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight-smoke.ps1`
  - result:
    - `ok=true`
    - `status=blocked`
    - `backendReady=true`
    - `candidateApplyEvidenceReady=true`
    - `duplicateApplyCode=409`

## CP-79 Verification (2026-06-02)

- compile gate:
  - command:
    - `cmd /c mvnw.cmd -q -DskipTests compile`
  - result:
    - exit code `0`

## CP-80 Verification (2026-06-02)

- API contract artifact refresh:
  - matrix generation:
    - `endpointCount=93`
  - summary generation:
    - `endpointCount=93`
    - `controllerCount=13`
    - `rolePolicyCount=6`

- API contract matrix smoke:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/api-contract-matrix-smoke.ps1`
  - result:
    - `endpointCount=93`
    - `sourceMappingCount=93`
    - `duplicateCount=0`
    - `unknownMethodCount=0`
    - `missingRoleCount=0`

- contract snapshot review smoke:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review-smoke.ps1`
  - result:
    - `ok=true`
    - `endpointCount=93`
    - `endpointDelta=0`
    - `duplicateCount=0`
    - `rolePolicyCount=6`

## CP-81 Verification (2026-06-02)

- full regression with contract and negative guard:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1 -IncludeNegativeContract 1`
  - result:
    - `total=3`
    - `passed=3`
    - `businessModuleTotal=7`
    - `businessModulePassed=7`
    - `contractEndpointCount=93`
    - `includeNegativeContract=1`
    - negative contract codes `400/403/404/409`
    - `copilotCode=200`

## CP-82 Verification (2026-06-02)

- backend health bundle:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/backend-health-bundle.ps1`
  - result:
    - `total=3`
    - `passed=3`
    - `durationSeconds=10`
    - compile `ok=true`
    - `matrixEndpointCount=93`
    - `summaryEndpointCount=93`
    - `contractSmokeEndpointCount=93`
    - `duplicateCount=0`
    - `businessModulePassed=7`
    - `contractEndpointCount=93`

## CP-83 Verification (2026-06-02)

- batch handoff:
  - CP-79 compile gate recorded
  - CP-80 contract artifact refresh recorded
  - CP-81 full regression with negative guard recorded
  - CP-82 backend health bundle recorded
  - browser UI remains paused while `FE-013` is open

## CP-84 Verification (2026-06-02)

- post-seed readiness bundle:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1`
  - result:
    - `ok=true`
    - `total=4`
    - `passed=4`
    - `seedReady=true`
    - `backendReady=true`
    - `contractReady=true`
    - `healthReady=true`

## CP-85 Verification (2026-06-02)

- quick apply duplicate:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/quick-apply-duplicate-smoke.ps1`
  - result:
    - `ok=true`
    - `firstApplyCode=200`
    - `applicationId=100`
    - `applicationStatus=APPLIED`
    - `duplicateApplyCode=409`
    - `createdInMyList=true`

- interview evaluation persistence:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/interview-evaluation-smoke.ps1`
  - result:
    - `ok=true`
    - `evaluateCode=200`
    - `evaluationId=100`
    - `technicalScore=88`
    - `communicationScore=82`
    - `potentialScore=90`
    - `hasAiSuggestion=true`
    - `latestEvaluationId=100`
    - `listedEvaluationFound=true`

## CP-86 Verification (2026-06-02)

- shell AI health:
  - `ok=true`
  - `statusCode=200`
  - `durationMs=2005`
  - `hasChoices=true`
- Java DeepSeek connectivity:
  - `ok=true`
  - `statusCode=200`
- dashboard smoke:
  - all dashboard endpoint codes returned `200`
  - `jobFunnelRows=4`
  - `leaderboardRows=2`
  - `dispersionRows=2`
  - `offerRankingRows=4`
  - `agingRows=4`

## CP-87 Verification (2026-06-02)

- offer flow idempotency:
  - `ok=true`
  - `firstOfferCode=200`
  - `firstOfferStatus=CANDIDATE_ACCEPTED`
  - `secondOfferCode=409`
  - `secondOfferStatus=CANDIDATE_ACCEPTED`
- onboarding:
  - `submitCode=200`
  - `submitStatus=SUBMITTED`
  - `verifyCode=200`
  - `verifyStatus=VERIFIED`
  - `detailStatus=VERIFIED`
- talent pool:
  - `upsertCode=200`
  - `moveStatus=COMMUNICATING`
  - `blacklistStatus=BLACKLISTED`
  - `removeStatus=RESERVE`
  - `detailBlacklistFlag=0`

## CP-88 Verification (2026-06-02)

- batch handoff:
  - CP-84 post-seed readiness refresh recorded
  - CP-85 dedicated evidence refresh recorded
  - CP-86 AI/dashboard refresh recorded
  - CP-87 offer/onboarding/talent refresh recorded
- frontend browser session/apply preflight smoke:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight-smoke.ps1`
  - result:
    - `ok=true`
    - `status=blocked`
    - `backendReady=true`
    - `candidateApplyEvidenceReady=true`
    - `duplicateApplyCode=409`
    - `browserTargetReady=false`
    - `canRunBrowserSteps=false`
    - blocker: `FrontendUrl is required before browser-side login/apply validation.`

## CP-89 Verification (2026-06-02)

- backend process guard:
  - `ok=true`
  - `port=8080`
  - `isCurrentWorkspace=true`
  - `ready=true`
- frontend browser target discovery:
  - `ok=true`
  - `frontendMarkerCount=0`
  - `hasBrowserTarget=false`
  - `backendJsonOnly=true`
- frontend browser session preflight:
  - `ok=true`
  - `status=blocked`
  - `backendReady=true`
  - `candidateApplyEvidenceReady=true`
  - `duplicateApplyCode=409`
  - `canRunBrowserSteps=false`

## CP-90 Verification (2026-06-02)

- seed reset verification:
  - `ok=true`
  - `applySeed=1`
  - `requiredAccountsPresent=true`
  - `coreTablesReady=true`
  - `checkedTables=15`
- post-seed readiness bundle:
  - `ok=true`
  - `total=4`
  - `passed=4`
  - `seedReady=true`
  - `backendReady=true`
  - `contractReady=true`
  - `healthReady=true`

## CP-91 Verification (2026-06-02)

- contract artifact refresh:
  - matrix generation `endpointCount=93`
  - summary generation `endpointCount=93`, `controllerCount=13`, `rolePolicyCount=6`
- API contract matrix smoke:
  - `endpointCount=93`
  - `sourceMappingCount=93`
  - `duplicateCount=0`
  - `unknownMethodCount=0`
  - `missingRoleCount=0`
- contract snapshot review smoke:
  - `ok=true`
  - `endpointCount=93`
  - `endpointDelta=0`
  - `duplicateCount=0`
  - `rolePolicyCount=6`

## CP-92 Verification (2026-06-02)

- contract negative smoke:
  - `adminLoginCode=200`
  - `candidateLoginCode=200`
  - `badRequestCode=400`
  - `forbiddenCode=403`
  - `notFoundCode=404`
  - `conflictCode=409`
  - `copilotCode=200`
- core flow:
  - `loginCode=200`
  - `candidateJobsCode=200`
  - `jobListCode=200`
  - `dashboardCode=200`
  - `moveCode=200`
  - `timelineCount=4`
  - `myListCode=200`
  - `kanbanCode=200`

## CP-93 Verification (2026-06-02)

- interview schedule:
  - `scheduleId=101`
  - `completedStatus=COMPLETED`
  - `detailStatus=COMPLETED`
- interview reminder:
  - `calendarHasIcs=true`
  - `candidateNotifyStatus=SENT`
  - `interviewerNotifyStatus=SENT`
- HC approval:
  - `requestId=101`
  - `approve2Status=APPROVED`
  - `detailStatus=APPROVED`

## CP-94 Verification (2026-06-02)

- shell AI health:
  - `ok=true`
  - `statusCode=200`
  - `durationMs=1681`
  - `hasChoices=true`
- Java DeepSeek connectivity:
  - `ok=true`
  - `statusCode=200`
- dashboard smoke:
  - all dashboard endpoint codes returned `200`
  - `jobFunnelRows=4`
  - `leaderboardRows=1`
  - `dispersionRows=1`
  - `offerRankingRows=4`
  - `agingRows=4`

## CP-95 Verification (2026-06-02)

- offer flow idempotency:
  - `ok=true`
  - `firstOfferCode=200`
  - `firstOfferStatus=CANDIDATE_ACCEPTED`
  - `secondOfferCode=409`
  - `secondOfferStatus=CANDIDATE_ACCEPTED`
- onboarding:
  - `submitCode=200`
  - `verifyCode=200`
  - `detailStatus=VERIFIED`
- talent pool:
  - `moveStatus=COMMUNICATING`
  - `blacklistStatus=BLACKLISTED`
  - `removeStatus=RESERVE`
  - `detailBlacklistFlag=0`

## CP-96 Verification (2026-06-02)

- full regression with contract and negative guard:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1 -IncludeNegativeContract 1`
  - result:
    - `total=3`
    - `passed=3`
    - `businessModuleTotal=7`
    - `businessModulePassed=7`
    - `contractEndpointCount=93`
    - `includeNegativeContract=1`
    - negative contract codes `400/403/404/409`

## CP-97 Verification (2026-06-02)

- backend health bundle:
  - command:
    - `powershell -ExecutionPolicy Bypass -File scripts/backend-health-bundle.ps1`
  - result:
    - `total=3`
    - `passed=3`
    - `durationSeconds=10`
    - compile `ok=true`
    - `matrixEndpointCount=93`
    - `summaryEndpointCount=93`
    - `contractSmokeEndpointCount=93`
    - `duplicateCount=0`
    - `businessModulePassed=7`
    - `contractEndpointCount=93`

## CP-98 Verification (2026-06-02)

- batch handoff:
  - CP-89 backend/browser blocker refresh recorded
  - CP-90 seed/readiness refresh recorded
  - CP-91 contract artifact refresh recorded
  - CP-92 core/negative refresh recorded
  - CP-93 interview/HC refresh recorded
  - CP-94 AI/dashboard refresh recorded
  - CP-95 offer/onboarding/talent refresh recorded
  - CP-96 full regression with negative guard recorded
  - CP-97 backend health bundle recorded
  - browser UI remains paused while `FE-013` is open

## CP-99 Verification (2026-06-02)

- frontend joint-test order smoke:
  - `ok=true`
  - `total=12`
  - `firstArea=Login and Session`
  - `hasGuardCommand=true`
  - `hasContractNegativeCommand=true`
- browser target discovery:
  - `ok=true`
  - `frontendMarkerCount=0`
  - `hasBrowserTarget=false`
  - `backendJsonOnly=true`
- browser session preflight:
  - `ok=true`
  - `status=blocked`
  - `backendReady=true`
  - `candidateApplyEvidenceReady=true`
  - `duplicateApplyCode=409`
  - `canRunBrowserSteps=false`

## CP-100 Verification (2026-06-02)

- seed reset verification:
  - `ok=true`
  - `applySeed=1`
  - `requiredAccountsPresent=true`
  - `coreTablesReady=true`
  - `checkedTables=15`
- post-seed readiness bundle:
  - `ok=true`
  - `total=4`
  - `passed=4`
  - `seedReady=true`
  - `backendReady=true`
  - `contractReady=true`
  - `healthReady=true`

## CP-101 Verification (2026-06-02)

- lifecycle/dict/pool/recommendation smoke:
  - `createJobCode=200`
  - `changeStatusCode=200`
  - `changedStatus=PAUSED`
  - `urgentFlag=1`
  - `candidateCanSeePausedJob=false`
  - `dictCreateCode=200`
  - `dictUpdateCode=200`
  - `dictRefreshCode=200`
  - `dictDeleteCode=200`
  - `poolSearchCode=200`
  - `recommendCode=200`
  - `recommendCount=3`

## CP-102 Verification (2026-06-02)

- quick apply duplicate:
  - `ok=true`
  - `firstApplyCode=200`
  - `applicationId=100`
  - `duplicateApplyCode=409`
  - `createdInMyList=true`
- interview evaluation persistence:
  - `ok=true`
  - `evaluationId=100`
  - `hasAiSuggestion=true`
  - `latestEvaluationId=100`
  - `listedEvaluationFound=true`

## CP-103 Verification (2026-06-02)

- contract artifact refresh:
  - matrix generation `endpointCount=93`
  - summary generation `endpointCount=93`, `controllerCount=13`, `rolePolicyCount=6`
- API contract matrix smoke:
  - `sourceMappingCount=93`
  - `duplicateCount=0`
  - `unknownMethodCount=0`
  - `missingRoleCount=0`
- contract snapshot review smoke:
  - `ok=true`
  - `endpointDelta=0`
  - `rolePolicyCount=6`

## CP-104 Verification (2026-06-02)

- contract negative smoke:
  - `badRequestCode=400`
  - `forbiddenCode=403`
  - `notFoundCode=404`
  - `conflictCode=409`
  - `copilotCode=200`
- core flow:
  - `loginCode=200`
  - `dashboardCode=200`
  - `moveCode=200`
  - `timelineCount=3`
  - `myListCode=200`
  - `kanbanCode=200`

## CP-105 Verification (2026-06-02)

- interview schedule:
  - `scheduleId=100`
  - `completedStatus=COMPLETED`
  - `detailStatus=COMPLETED`
- interview reminder:
  - `calendarHasIcs=true`
  - `candidateNotifyStatus=SENT`
  - `interviewerNotifyStatus=SENT`
- HC approval:
  - `requestId=100`
  - `approve2Status=APPROVED`
  - `detailStatus=APPROVED`

## CP-106 Verification (2026-06-02)

- shell AI health:
  - `ok=true`
  - `statusCode=200`
  - `durationMs=4098`
  - `hasChoices=true`
- Java DeepSeek connectivity:
  - `ok=true`
  - `statusCode=200`
- dashboard smoke:
  - all dashboard endpoint codes returned `200`
  - `jobFunnelRows=4`
  - `leaderboardRows=2`
  - `dispersionRows=2`
  - `offerRankingRows=4`
  - `agingRows=4`

## CP-107 Verification (2026-06-02)

- full regression with contract and negative guard:
  - `total=3`
  - `passed=3`
  - `businessModuleTotal=7`
  - `businessModulePassed=7`
  - `contractEndpointCount=93`
  - negative contract codes `400/403/404/409`
- backend health bundle:
  - `total=3`
  - `passed=3`
  - `durationSeconds=10`
  - `matrixEndpointCount=93`
  - `summaryEndpointCount=93`
  - `contractSmokeEndpointCount=93`
  - `duplicateCount=0`

## CP-108 Verification (2026-06-02)

- batch handoff:
  - CP-99 frontend run-order/browser blocker refresh recorded
  - CP-100 seed/readiness refresh recorded
  - CP-101 lifecycle support refresh recorded
  - CP-102 dedicated evidence refresh recorded
  - CP-103 contract artifact refresh recorded
  - CP-104 core/negative refresh recorded
  - CP-105 interview/HC refresh recorded
  - CP-106 AI/dashboard refresh recorded
  - CP-107 final regression and health refresh recorded
  - browser UI remains paused while `FE-013` is open

## CP-109 Verification (2026-06-02)

- frontend joint-test order smoke:
  - `ok=true`
  - `total=12`
  - `firstArea=Login and Session`
- browser target discovery:
  - `ok=true`
  - `hasBrowserTarget=false`
  - `backendJsonOnly=true`
- browser session preflight:
  - `ok=true`
  - `status=blocked`
  - `backendReady=true`
  - `candidateApplyEvidenceReady=true`
  - `duplicateApplyCode=409`
  - `canRunBrowserSteps=false`

## CP-110 Verification (2026-06-02)

- seed reset verification:
  - `ok=true`
  - `applySeed=1`
  - `requiredAccountsPresent=true`
  - `coreTablesReady=true`
  - `checkedTables=15`
- post-seed readiness:
  - `ok=true`
  - `total=4`
  - `passed=4`
  - `seedReady=true`
  - `backendReady=true`
  - `contractReady=true`
  - `healthReady=true`

## CP-111 Verification (2026-06-02)

- lifecycle/dict/pool/recommendation smoke:
  - `changeStatusCode=200`
  - `changedStatus=PAUSED`
  - `urgentFlag=1`
  - `candidateCanSeePausedJob=false`
  - `dictCreateCode=200`
  - `dictUpdateCode=200`
  - `dictRefreshCode=200`
  - `dictDeleteCode=200`
  - `poolSearchCode=200`
  - `recommendCode=200`
  - `recommendCount=3`

## CP-112 Verification (2026-06-02)

- quick apply duplicate:
  - `ok=true`
  - `firstApplyCode=200`
  - `duplicateApplyCode=409`
  - `createdInMyList=true`
- interview evaluation persistence:
  - `ok=true`
  - `evaluationId=100`
  - `hasAiSuggestion=true`
  - `latestEvaluationId=100`
  - `listedEvaluationFound=true`

## CP-113 Verification (2026-06-02)

- contract artifact refresh:
  - matrix generation `endpointCount=93`
  - summary generation `endpointCount=93`, `controllerCount=13`, `rolePolicyCount=6`
- contract smokes:
  - `sourceMappingCount=93`
  - `duplicateCount=0`
  - `unknownMethodCount=0`
  - `missingRoleCount=0`
  - `endpointDelta=0`

## CP-114 Verification (2026-06-02)

- contract negative smoke:
  - `badRequestCode=400`
  - `forbiddenCode=403`
  - `notFoundCode=404`
  - `conflictCode=409`
  - `copilotCode=200`
- core flow:
  - `loginCode=200`
  - `dashboardCode=200`
  - `moveCode=200`
  - `timelineCount=3`
  - `myListCode=200`
  - `kanbanCode=200`

## CP-115 Verification (2026-06-02)

- interview schedule:
  - `scheduleId=100`
  - `completedStatus=COMPLETED`
  - `detailStatus=COMPLETED`
- interview reminder:
  - `calendarHasIcs=true`
  - `candidateNotifyStatus=SENT`
  - `interviewerNotifyStatus=SENT`
- HC approval:
  - `requestId=100`
  - `approve2Status=APPROVED`
  - `detailStatus=APPROVED`

## CP-116 Verification (2026-06-02)

- offer flow idempotency:
  - `ok=true`
  - `firstOfferCode=200`
  - `firstOfferStatus=CANDIDATE_ACCEPTED`
  - `secondOfferCode=409`
  - `secondOfferStatus=CANDIDATE_ACCEPTED`
- onboarding:
  - `submitStatus=SUBMITTED`
  - `verifyStatus=VERIFIED`
  - `detailStatus=VERIFIED`
- talent pool:
  - `moveStatus=COMMUNICATING`
  - `blacklistStatus=BLACKLISTED`
  - `removeStatus=RESERVE`
  - `detailBlacklistFlag=0`

## CP-117 Verification (2026-06-02)

- shell AI health:
  - `ok=true`
  - `statusCode=200`
  - `durationMs=1576`
  - `hasChoices=true`
- Java DeepSeek connectivity:
  - `ok=true`
  - `statusCode=200`
- dashboard smoke:
  - all dashboard endpoint codes returned `200`
  - `jobFunnelRows=4`
  - `leaderboardRows=1`
  - `dispersionRows=1`
  - `offerRankingRows=4`
  - `agingRows=4`
- full regression with contract and negative guard:
  - `total=3`
  - `passed=3`
  - `businessModulePassed=7`
  - `contractEndpointCount=93`
- backend health bundle:
  - `total=3`
  - `passed=3`
  - `durationSeconds=10`
  - `matrixEndpointCount=93`
  - `summaryEndpointCount=93`
  - `contractSmokeEndpointCount=93`

## CP-118 Verification (2026-06-02)

- batch handoff:
  - CP-109 frontend run-order/browser blocker refresh recorded
  - CP-110 seed/readiness refresh recorded
  - CP-111 lifecycle support refresh recorded
  - CP-112 dedicated evidence refresh recorded
  - CP-113 contract artifact refresh recorded
  - CP-114 core/negative refresh recorded
  - CP-115 interview/HC refresh recorded
  - CP-116 offer/onboarding/talent refresh recorded
  - CP-117 AI/dashboard/regression/health refresh recorded
  - browser UI remains paused while `FE-013` is open

## CP-119 Verification (2026-06-02)

- backend process guard:
  - `ok=true`
  - `port=8080`
  - `isCurrentWorkspace=true`
  - `ready=true`
- contract snapshot review:
  - `ok=true`
  - `endpointCount=93`
  - `endpointDelta=0`
  - `duplicateCount=0`
  - `rolePolicyCount=6`
- frontend browser target discovery:
  - `ok=true`
  - `frontendMarkerCount=0`
  - `hasBrowserTarget=false`
  - `backendJsonOnly=true`
- frontend browser session preflight:
  - `ok=true`
  - `status=blocked`
  - `backendReady=true`
  - `candidateApplyEvidenceReady=true`
  - `duplicateApplyCode=409`
  - `canRunBrowserSteps=false`
  - blocker: `FrontendUrl is required before browser-side login/apply validation.`

## CP-120 Verification (2026-06-03)

- frontend joint-test order smoke:
  - `ok=true`
  - `total=12`
  - `firstArea=Login and Session`
- browser target discovery:
  - `ok=true`
  - `frontendMarkerCount=0`
  - `hasBrowserTarget=false`
  - `backendJsonOnly=true`
- browser session preflight:
  - `ok=true`
  - `status=blocked`
  - `backendReady=true`
  - `candidateApplyEvidenceReady=true`
  - `duplicateApplyCode=409`
  - `canRunBrowserSteps=false`
  - blocker: `FrontendUrl is required before browser-side login/apply validation.`

## CP-121 Verification (2026-06-03)

- seed reset verification:
  - `ok=true`
  - `applySeed=1`
  - `requiredAccountsPresent=true`
  - `coreTablesReady=true`
  - `checkedTables=15`
- post-seed readiness:
  - `ok=true`
  - `total=4`
  - `passed=4`
  - `seedReady=true`
  - `backendReady=true`
  - `contractReady=true`
  - `healthReady=true`

## CP-122 Verification (2026-06-03)

- lifecycle/dict/pool/recommendation smoke:
  - `changeStatusCode=200`
  - `changedStatus=PAUSED`
  - `urgentFlag=1`
  - `candidateCanSeePausedJob=false`
  - `dictCreateCode=200`
  - `dictUpdateCode=200`
  - `dictRefreshCode=200`
  - `dictDeleteCode=200`
  - `poolSearchCode=200`
  - `recommendCode=200`
  - `recommendCount=3`

## CP-123 Verification (2026-06-03)

- quick apply duplicate:
  - `ok=true`
  - `firstApplyCode=200`
  - `duplicateApplyCode=409`
  - `createdInMyList=true`
- interview evaluation persistence:
  - `ok=true`
  - `evaluationId=100`
  - `hasAiSuggestion=true`
  - `latestEvaluationId=100`
  - `listedEvaluationFound=true`

## CP-124 Verification (2026-06-03)

- contract artifact refresh:
  - matrix generation `endpointCount=93`
  - summary generation `endpointCount=93`, `controllerCount=13`, `rolePolicyCount=6`
- contract smokes:
  - `sourceMappingCount=93`
  - `duplicateCount=0`
  - `unknownMethodCount=0`
  - `missingRoleCount=0`
  - `endpointDelta=0`

## CP-125 Verification (2026-06-03)

- contract negative smoke:
  - `badRequestCode=400`
  - `forbiddenCode=403`
  - `notFoundCode=404`
  - `conflictCode=409`
  - `copilotCode=200`
- core flow:
  - `loginCode=200`
  - `dashboardCode=200`
  - `moveCode=200`
  - `timelineCount=3`
  - `myListCode=200`
  - `kanbanCode=200`

## CP-126 Verification (2026-06-03)

- interview schedule:
  - `scheduleId=100`
  - `completedStatus=COMPLETED`
  - `detailStatus=COMPLETED`
- interview reminder:
  - `calendarHasIcs=true`
  - `candidateNotifyStatus=SENT`
  - `interviewerNotifyStatus=SENT`
- HC approval:
  - `requestId=100`
  - `approve2Status=APPROVED`
  - `detailStatus=APPROVED`

## CP-127 Verification (2026-06-03)

- offer flow idempotency:
  - `ok=true`
  - `firstOfferCode=200`
  - `firstOfferStatus=CANDIDATE_ACCEPTED`
  - `secondOfferCode=409`
  - `secondOfferStatus=CANDIDATE_ACCEPTED`
- onboarding:
  - `submitStatus=SUBMITTED`
  - `verifyStatus=VERIFIED`
  - `detailStatus=VERIFIED`
- talent pool:
  - `moveStatus=COMMUNICATING`
  - `blacklistStatus=BLACKLISTED`
  - `removeStatus=RESERVE`
  - `detailBlacklistFlag=0`

## CP-128 Verification (2026-06-03)

- shell AI health:
  - `ok=true`
  - `statusCode=200`
  - `durationMs=1547`
  - `hasChoices=true`
- Java DeepSeek connectivity:
  - `ok=true`
  - `statusCode=200`
- dashboard smoke:
  - all dashboard endpoint codes returned `200`
  - `jobFunnelRows=4`
  - `leaderboardRows=1`
  - `dispersionRows=1`
  - `offerRankingRows=4`
  - `agingRows=4`
- full regression with contract and negative guard:
  - `total=3`
  - `passed=3`
  - `businessModulePassed=7`
  - `contractEndpointCount=93`
- backend health bundle:
  - `total=3`
  - `passed=3`
  - `durationSeconds=12`
  - `matrixEndpointCount=93`
  - `summaryEndpointCount=93`
  - `contractSmokeEndpointCount=93`

## CP-129 Verification (2026-06-03)

- batch handoff:
  - CP-120 frontend run-order/browser blocker refresh recorded
  - CP-121 seed/readiness refresh recorded
  - CP-122 lifecycle support refresh recorded
  - CP-123 dedicated evidence refresh recorded
  - CP-124 contract artifact refresh recorded
  - CP-125 core/negative refresh recorded
  - CP-126 interview/HC refresh recorded
  - CP-127 offer/onboarding/talent refresh recorded
  - CP-128 AI/dashboard/regression/health refresh recorded
  - browser UI remains paused while `FE-013` is open

## CP-130 Through CP-139 Verification (2026-06-03)

- maintenance cycle:
  - evidence file: `MAINTENANCE_CYCLE_REFRESH_CP130_CP139_2026-06-03.md`
  - CP-130 frontend run order `total=12`; browser preflight `blocked`
  - CP-131 seed/readiness `4/4`
  - CP-132 lifecycle support passed
  - CP-133 quick apply duplicate `409`; evaluation readback found
  - CP-134 contract `endpointCount=93`, `duplicateCount=0`, `endpointDelta=0`
  - CP-135 negative contracts `400/403/404/409`; core flow `kanbanCode=200`
  - CP-136 interview schedule/reminder/HC passed
  - CP-137 offer/onboarding/talent passed
  - CP-138 AI/Java connectivity `200`; full regression `3/3`; backend health `3/3`
- batch handoff: `BATCH_HANDOFF_CP139_2026-06-03.md`

## CP-140 Through CP-149 Verification (2026-06-03)

- maintenance cycle:
  - evidence file: `MAINTENANCE_CYCLE_REFRESH_CP140_CP149_2026-06-03.md`
  - CP-140 frontend run order `total=12`; browser preflight `blocked`
  - CP-141 seed/readiness `4/4`
  - CP-142 lifecycle support passed
  - CP-143 quick apply duplicate `409`; evaluation readback found
  - CP-144 contract `endpointCount=93`, `duplicateCount=0`, `endpointDelta=0`
  - CP-145 negative contracts `400/403/404/409`; core flow `kanbanCode=200`
  - CP-146 interview schedule/reminder/HC passed
  - CP-147 offer/onboarding/talent passed
  - CP-148 AI/Java connectivity `200`; full regression `3/3`; backend health `3/3`
- batch handoff: `BATCH_HANDOFF_CP149_2026-06-03.md`

## CP-150 Through CP-159 Verification (2026-06-03)

- maintenance cycle:
  - evidence file: `MAINTENANCE_CYCLE_REFRESH_CP150_CP159_2026-06-03.md`
  - CP-150 frontend run order `total=12`; browser preflight `blocked`
  - CP-151 seed/readiness `4/4`
  - CP-152 lifecycle support passed
  - CP-153 quick apply duplicate `409`; evaluation readback found
  - CP-154 contract `endpointCount=93`, `duplicateCount=0`, `endpointDelta=0`
  - CP-155 negative contracts `400/403/404/409`; core flow `kanbanCode=200`
  - CP-156 interview schedule/reminder/HC passed
  - CP-157 offer/onboarding/talent passed
  - CP-158 AI/Java connectivity `200`; full regression `3/3`; backend health `3/3`
- batch handoff: `BATCH_HANDOFF_CP159_2026-06-03.md`
- browser UI remains paused while `FE-013` is open
