# Frontend Joint-Test API Checklist

Use this checklist for the first frontend-backend joint test round.

Baseline before testing:

```powershell
cmd /c "mysql -uroot -p0107 smart_recruit < sql\seed_full_test_data.sql"
powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1
```

## 1) Login And Session

| Step | Role | API | Expected |
| --- | --- | --- | --- |
| Login admin | Admin | `POST /sys/user/login` | `code=200`, token returned |
| Login HR | HR | `POST /sys/user/login` | `code=200`, token returned |
| Login candidate | Candidate | `POST /sys/user/login` | `code=200`, token returned |
| User info | Any authenticated | `GET /sys/user/info` | current user profile |
| Missing token check | None | any protected API | `code=401` |

## 2) Resume OCR And AI Parse

| Step | Role | API | Expected |
| --- | --- | --- | --- |
| Upload text PDF | Candidate | `POST /sys/resume/uploadAndParse` | resume row created |
| Upload image resume | Candidate | `POST /sys/resume/uploadAndParse` | OCR text parsed, no mock data |
| My resume list | Candidate | `GET /sys/resume/myList` | latest resume visible |
| Match score | Candidate | `POST /sys/resume/matchScore` | `score` and `evaluation` returned |
| Match history | Candidate | `GET /sys/resume/matchHistory?resumeId={id}` | history rows visible |

AI fallback note:

- If DeepSeek is unavailable, AI endpoints should return `503`.
- OCR environment issues should return `500`.
- Invalid file input should return `400`.

## 3) Candidate Job And Apply Flow

| Step | Role | API | Expected |
| --- | --- | --- | --- |
| Job list | Candidate | `GET /sys/candidate/jobs` | only open jobs visible |
| Job detail | Candidate | `GET /sys/candidate/jobDetail/{jobPostId}` | job detail returned |
| Recommended jobs | Candidate | `GET /sys/candidate/recommendJobs?limit=5` | ordered recommendations |
| Quick apply | Candidate | `POST /sys/candidate/quickApply` | application created |
| Duplicate apply | Candidate | `POST /sys/candidate/quickApply` again | conflict/error contract preserved |
| My applications | Candidate | `GET /sys/application/myList` | own applications visible |

## 4) HR Application Flow

| Step | Role | API | Expected |
| --- | --- | --- | --- |
| Kanban | HR/Admin | `GET /sys/application/kanban` | grouped applications |
| Move to screening | HR/Admin | `POST /sys/application/move` | status changed |
| Move to interview | HR/Admin | `POST /sys/application/move` | status changed |
| Batch move | HR/Admin | `POST /sys/application/batchMove` | moved count returned |
| Timeline | HR/Admin or owner | `GET /sys/application/timeline/{applicationId}` | status logs visible |
| AI copilot | HR/Admin | `POST /sys/application/generateCopilot` | AI data or `503` |

## 5) Interview Scheduling

| Step | Role | API | Expected |
| --- | --- | --- | --- |
| Create schedule | HR/Admin | `POST /sys/interview/schedule/create` | `PENDING` schedule created |
| Notify candidate | HR/Admin | `POST /sys/interview/schedule/notify/{scheduleId}` | notify status updated |
| Candidate confirm | Candidate | `POST /sys/interview/schedule/confirm/{scheduleId}` | candidate confirm state updated |
| Interviewer confirm | Interviewer/HR | `POST /sys/interview/schedule/confirm/{scheduleId}` | schedule can become `CONFIRMED` |
| Calendar export | Participant/HR | `GET /sys/interview/schedule/calendar/{scheduleId}` | `icsContent` returned |
| Complete schedule | HR/Admin | `POST /sys/interview/schedule/complete/{scheduleId}` | `COMPLETED` |

## 6) Interview Evaluation

| Step | Role | API | Expected |
| --- | --- | --- | --- |
| Submit evaluation | HR/Admin | `POST /sys/interview/evaluate` | evaluation row created |
| Evaluation detail | HR/Admin | `GET /sys/interview/detail/{applicationId}` | latest evaluation visible |
| Evaluation list | HR/Admin | `GET /sys/interview/list?applicationId={id}` | historical rows visible |

## 7) Offer Flow

| Step | Role | API | Expected |
| --- | --- | --- | --- |
| Create offer | HR/Admin | `POST /sys/offer/create` | `DRAFT` offer |
| Submit offer | HR/Admin | `POST /sys/offer/submit/{offerId}` | `PENDING_APPROVAL` |
| Approve offer | Admin | `POST /sys/offer/approve/{offerId}` | `APPROVED` |
| Issue offer | HR/Admin | `POST /sys/offer/issue/{offerId}` | `CANDIDATE_PENDING` |
| Candidate accept | Candidate | `POST /sys/offer/candidateConfirm/{offerId}` | `CANDIDATE_ACCEPTED` |
| Offer detail | Candidate/HR/Admin | `GET /sys/offer/detail/{offerId}` | role-scoped detail |

## 8) Onboarding Flow

| Step | Role | API | Expected |
| --- | --- | --- | --- |
| Detail by offer | Candidate | `GET /sys/onboarding/detailByOffer/{offerId}` | onboarding shell visible |
| Submit onboarding | Candidate | `POST /sys/onboarding/submit/{offerId}` | `SUBMITTED` |
| Verify onboarding | HR/Admin | `POST /sys/onboarding/verify/{onboardingId}` | `VERIFIED` |
| My onboarding list | Candidate | `GET /sys/onboarding/myList` | own records visible |
| HR onboarding list | HR/Admin | `GET /sys/onboarding/list` | records visible |

## 9) Talent Pool And Blacklist

| Step | Role | API | Expected |
| --- | --- | --- | --- |
| Upsert candidate | HR/Admin | `POST /sys/talent/upsert` | pool record created/updated |
| Move status | HR/Admin | `POST /sys/talent/moveStatus/{poolId}` | lifecycle state updated |
| Blacklist | HR/Admin | `POST /sys/talent/blacklist/{poolId}` | `BLACKLISTED` |
| Remove blacklist | HR/Admin | `POST /sys/talent/removeBlacklist/{poolId}` | restored to reserve |
| Talent list | HR/Admin | `GET /sys/talent/list` | filterable list |

## 10) HC Approval Flow

| Step | Role | API | Expected |
| --- | --- | --- | --- |
| Create HC | HR/Admin | `POST /sys/hc/create` | `DRAFT` |
| Submit HC | HR/Admin | `POST /sys/hc/submit/{requestId}` | `PENDING_MANAGER` |
| Manager approve | Approver/Admin | `POST /sys/hc/approve/{requestId}` | `PENDING_HRBP` |
| HRBP approve | Approver/Admin | `POST /sys/hc/approve/{requestId}` | `APPROVED` |
| HC list | HR/Admin | `GET /sys/hc/list` | filterable records |

## 11) Support Modules

| Step | Role | API | Expected |
| --- | --- | --- | --- |
| Department tree | HR/Admin | `GET /sys/department/tree` | tree data |
| Dict items | Authenticated | `GET /sys/dict/items?dictType=job_status` | dictionary values |
| Dashboard summary | HR/Admin | `GET /sys/dashboard/summary` | metrics returned |
| Dashboard analytics | HR/Admin | `GET /sys/dashboard/conversionMetrics` | metrics returned |

## 12) Contract And Error-Code Checks

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/api-contract-matrix-smoke.ps1
```

Expected:

- `400`: invalid payload/input
- `401`: missing or invalid token
- `403`: role forbidden
- `404`: missing resource in typed-service paths
- `409`: invalid state transition or duplicate business action
- `503`: DeepSeek dependency unavailable
