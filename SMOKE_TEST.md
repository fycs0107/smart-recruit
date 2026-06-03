# Smoke Test Checklist

## 0) SQL

For the current local database that already contains legacy tables (`hr_job_post`, `biz_interview_record`), run:

```sql
source sql/smart_recruit_v2.sql;
source sql/smart_recruit_v3.sql;
source sql/smart_recruit_v4.sql;
source sql/smart_recruit_v6_compat_existing_schema.sql;
source sql/smart_recruit_v5_consistency.sql;
source sql/smart_recruit_v7_query_index.sql;
source sql/smart_recruit_v8_lifecycle_dict.sql;
source sql/smart_recruit_v9_offer_flow.sql;
source sql/smart_recruit_v10_talent_pool.sql;
source sql/smart_recruit_v11_interview_schedule.sql;
source sql/smart_recruit_v12_hc_request.sql;
source sql/smart_recruit_v13_onboarding_profile.sql;
source sql/smart_recruit_v14_interview_reminder.sql;
source sql/seed_hr_department.sql;
source sql/seed_job_post.sql;
source sql/seed_legacy_hr_job_post.sql;
source sql/seed_sys_dict.sql;
```

One-click full business recovery (recommended after clearing business tables):

```sql
source sql/seed_full_test_data.sql;
```

For a fresh database without legacy tables, skip `smart_recruit_v6_compat_existing_schema.sql` and `seed_legacy_hr_job_post.sql`.

## 1) Auth

- `POST /sys/user/login`
- Copy returned token to request header:
  - `Authorization: {token}`
- HR/Admin-only APIs require `sys_user.role_type` to be `1` or `2`.

## 2) Resume

- `POST /sys/resume/uploadAndParse`
- `GET /sys/resume/myList`
- `GET /sys/resume/poolSearch` (HR/Admin)

## 2.1) Dictionary

- `GET /sys/dict/items?dictType={type}`
- `POST /sys/dict/create` (HR/Admin)
- `POST /sys/dict/update/{id}` (HR/Admin)
- `POST /sys/dict/delete/{id}` (HR/Admin)
- `POST /sys/dict/refresh/{dictType}` (HR/Admin)

## 3) Job + Match

- `GET /sys/job/list`
- `POST /sys/job/changeStatus/{id}?status=OPEN|PAUSED|OFFLINE` (HR/Admin)
- `POST /sys/job/markUrgent/{id}?urgent=0|1` (HR/Admin)
- `GET /sys/candidate/recommendJobs?limit=10`
- `POST /sys/resume/matchScore`
- `GET /sys/resume/matchHistory?resumeId={id}`
- `GET /sys/job/matchTop/{jobPostId}` (HR/Admin)

## 4) Application Flow

- `POST /sys/candidate/quickApply`
- `GET /sys/application/myList`
- `GET /sys/application/kanban` (HR/Admin)
- `POST /sys/application/move` (HR/Admin)
- `POST /sys/application/batchMove` (HR/Admin)
- `GET /sys/application/timeline/{applicationId}`
- `POST /sys/application/generateCopilot` (HR/Admin)

## 5) Offer Flow

- `POST /sys/offer/create` (HR/Admin)
- `POST /sys/offer/submit/{offerId}` (HR/Admin)
- `POST /sys/offer/approve/{offerId}` (Admin)
- `POST /sys/offer/reject/{offerId}` (Admin)
- `POST /sys/offer/issue/{offerId}` (HR/Admin)
- `POST /sys/offer/candidateConfirm/{offerId}`
- `GET /sys/offer/detail/{offerId}`
- `GET /sys/offer/myList`
- `GET /sys/offer/list` (HR/Admin)

## 5.1) HC Approval Flow

- `POST /sys/hc/create` (HR/Admin)
- `POST /sys/hc/update/{requestId}` (HR/Admin)
- `POST /sys/hc/submit/{requestId}` (HR/Admin)
- `POST /sys/hc/approve/{requestId}` (HR/Admin)
- `POST /sys/hc/reject/{requestId}` (HR/Admin)
- `POST /sys/hc/cancel/{requestId}` (HR/Admin)
- `GET /sys/hc/detail/{requestId}` (HR/Admin)
- `GET /sys/hc/myList` (HR/Admin)
- `GET /sys/hc/list` (HR/Admin)

## 5.2) Onboarding Flow

- `POST /sys/onboarding/submit/{offerId}`
- `POST /sys/onboarding/verify/{onboardingId}` (HR/Admin)
- `POST /sys/onboarding/reject/{onboardingId}` (HR/Admin)
- `GET /sys/onboarding/detail/{onboardingId}`
- `GET /sys/onboarding/detailByOffer/{offerId}`
- `GET /sys/onboarding/myList`
- `GET /sys/onboarding/list` (HR/Admin)

## 6) Interview

- `POST /sys/interview/evaluate` (HR/Admin)
- `GET /sys/interview/detail/{applicationId}` (HR/Admin)
- `GET /sys/interview/list?applicationId={applicationId}` (HR/Admin)
- `POST /sys/interview/schedule/create` (HR/Admin)
- `POST /sys/interview/schedule/update/{scheduleId}` (HR/Admin)
- `POST /sys/interview/schedule/cancel/{scheduleId}` (HR/Admin)
- `POST /sys/interview/schedule/confirm/{scheduleId}` (candidate/interviewer)
- `POST /sys/interview/schedule/complete/{scheduleId}` (HR/Admin)
- `POST /sys/interview/schedule/notify/{scheduleId}` (HR/Admin)
- `GET /sys/interview/schedule/detail/{scheduleId}`
- `GET /sys/interview/schedule/myList`
- `GET /sys/interview/schedule/list` (HR/Admin)
- `POST /sys/interview/schedule/remindUpcoming` (HR/Admin)
- `POST /sys/interview/schedule/remindPendingConfirm` (HR/Admin)
- `GET /sys/interview/schedule/calendar/{scheduleId}`

## 7) Dashboard

- `GET /sys/dashboard/summary` (HR/Admin)

## 8) Smoke Scripts

- Core chain (without DeepSeek dependency):
  - `powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1`
- Quick-apply duplicate evidence:
  - `powershell -ExecutionPolicy Bypass -File scripts/quick-apply-duplicate-smoke.ps1`
- Interview evaluation persistence evidence:
  - `powershell -ExecutionPolicy Bypass -File scripts/interview-evaluation-smoke.ps1`
- Full chain (includes DeepSeek endpoints):
  - `powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1`
- AI connectivity pre-check:
  - `powershell -ExecutionPolicy Bypass -File scripts/ai-health-check.ps1`
- Backend process guard:
  - `powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard.ps1`
  - restart current workspace backend:
    - `powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard.ps1 -Restart 1`
  - guard smoke:
    - `powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1`
- Frontend joint-test executable checklist:
  - `powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order.ps1`
  - inspect one step:
    - `powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order.ps1 -Step 8`
  - checklist smoke:
    - `powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order-smoke.ps1`
- Frontend browser target discovery:
  - `powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-target-discovery.ps1`
  - discovery smoke:
    - `powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-target-discovery-smoke.ps1`
- Frontend browser session/apply preflight:
  - `powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight.ps1`
  - with a frontend URL:
    - `powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight.ps1 -FrontendUrl http://localhost:5173`
  - preflight smoke:
    - `powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight-smoke.ps1`
- Dashboard-only smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/dashboard-smoke.ps1`
- Lifecycle + dictionary + resume pool smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/lifecycle-dict-pool-smoke.ps1`
- Offer approval/issue/confirm smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke.ps1`
- Offer flow repeatability smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke-idempotency-smoke.ps1`
- Talent pool + blacklist smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/talent-pool-smoke.ps1`
- Interview scheduling smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/interview-schedule-smoke.ps1`
- HC approval smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/hc-approval-smoke.ps1`
- Onboarding smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/onboarding-smoke.ps1`
- Interview reminder smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/interview-reminder-smoke.ps1`
- Contract negative-case smoke (explicit 400/403/404/409; optional strict 503):
  - `powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1`
  - strict upstream-503 assertion mode:
    - `powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1 -ExpectDeepSeek503 1`
- Edge-case seed pack (overlay after full seed):
  - `cmd /c "mysql -uroot -p0107 smart_recruit < sql\\seed_contract_edge_cases.sql"`
- Seed reset verification:
  - verify current state:
    - `powershell -ExecutionPolicy Bypass -File scripts/seed-reset-verify-smoke.ps1 -ApplySeed 0`
  - apply full seed and verify:
    - `powershell -ExecutionPolicy Bypass -File scripts/seed-reset-verify-smoke.ps1 -ApplySeed 1`
- API contract matrix generation:
  - `powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-matrix.ps1`
- API contract matrix smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/api-contract-matrix-smoke.ps1`
- API contract Markdown summary generation:
  - `powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-summary.ps1`
- Full regression bundle (auto seed reset):
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1`
- Full regression with API contract matrix guard:
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1`
  - with negative contract cases:
    - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1 -IncludeNegativeContract 1`
- Backend health bundle (compile + contract refresh + full regression with contract guard):
  - `powershell -ExecutionPolicy Bypass -File scripts/backend-health-bundle.ps1`
- Post-seed readiness bundle:
  - optional current-state check (requires already-clean data):
    - `powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 0`
  - standard pre-frontend command, apply seed and verify full readiness:
    - `powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1`

## Build Note

- `mvnw.cmd` null-target startup issue has been fixed in this workspace.
- Compile with Java 17:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-17'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
cmd /c mvnw.cmd -q -DskipTests compile
```
