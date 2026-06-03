# API Contract Summary

Source snapshot: API_CONTRACT_SNAPSHOT.json

## Overview

| Metric | Value |
| --- | ---: |
| Snapshot version | 1 |
| Endpoint count | 93 |
| Controller count | 13 |
| Public path count | 4 |

## Role Distribution

| Role policy | Endpoint count |
| --- | ---: |
| ADMIN | 2 |
| AUTHENTICATED | 4 |
| AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 23 |
| HR_OR_ADMIN | 60 |
| OWNER_OR_HR_ADMIN | 1 |
| PUBLIC | 3 |

## Controller Distribution

| Controller | Endpoint count |
| --- | ---: |
| ApplicationController | 7 |
| CandidateController | 4 |
| CvResumeController | 5 |
| DashboardController | 9 |
| DepartmentController | 5 |
| DictController | 5 |
| HcRequestController | 9 |
| InterviewController | 15 |
| JobPostController | 8 |
| OfferController | 9 |
| OnboardingController | 7 |
| SysUserController | 4 |
| TalentPoolController | 6 |

## Endpoint Matrix

### ApplicationController

| Method | Path | Role | Codes | Path vars | Query params | Body | Source |
| --- | --- | --- | --- | --- | --- | --- | --- |
| POST | /sys/application/apply | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,400,401 | - | - | req:ApplicationApplyReqDTO | src\main\java\com\fycs\smartrecruit\controller\ApplicationController.java:56 |
| POST | /sys/application/batchMove | HR_OR_ADMIN | 200,400,401,403 | - | - | req:ApplicationBatchMoveReqDTO | src\main\java\com\fycs\smartrecruit\controller\ApplicationController.java:109 |
| POST | /sys/application/generateCopilot | HR_OR_ADMIN | 200,400,401,403,503 | - | - | req:ApplicationCopilotReqDTO | src\main\java\com\fycs\smartrecruit\controller\ApplicationController.java:165 |
| GET | /sys/application/kanban | HR_OR_ADMIN | 200,401,403 | - | jobPostId?:Long | - | src\main\java\com\fycs\smartrecruit\controller\ApplicationController.java:86 |
| POST | /sys/application/move | HR_OR_ADMIN | 200,400,401,403 | - | - | req:ApplicationMoveReqDTO | src\main\java\com\fycs\smartrecruit\controller\ApplicationController.java:93 |
| GET | /sys/application/myList | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,400,401 | - | status?:String, pageNo:Integer, pageSize:Integer | - | src\main\java\com\fycs\smartrecruit\controller\ApplicationController.java:72 |
| GET | /sys/application/timeline/{applicationId} | OWNER_OR_HR_ADMIN | 200,400,401,403 | applicationId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\ApplicationController.java:136 |

### CandidateController

| Method | Path | Role | Codes | Path vars | Query params | Body | Source |
| --- | --- | --- | --- | --- | --- | --- | --- |
| GET | /sys/candidate/jobDetail/{jobPostId} | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,400,401 | jobPostId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\CandidateController.java:38 |
| GET | /sys/candidate/jobs | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,401 | - | keyword?:String, pageNo:Integer, pageSize:Integer | - | src\main\java\com\fycs\smartrecruit\controller\CandidateController.java:29 |
| POST | /sys/candidate/quickApply | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,400,401 | - | - | req:CandidateQuickApplyReqDTO | src\main\java\com\fycs\smartrecruit\controller\CandidateController.java:59 |
| GET | /sys/candidate/recommendJobs | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,400,401 | - | limit:Integer | - | src\main\java\com\fycs\smartrecruit\controller\CandidateController.java:48 |

### CvResumeController

| Method | Path | Role | Codes | Path vars | Query params | Body | Source |
| --- | --- | --- | --- | --- | --- | --- | --- |
| GET | /sys/resume/matchHistory | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,401 | - | resumeId:Long | - | src\main\java\com\fycs\smartrecruit\controller\CvResumeController.java:121 |
| POST | /sys/resume/matchScore | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,400,401,503 | - | - | req:MatchScoreReqDTO | src\main\java\com\fycs\smartrecruit\controller\CvResumeController.java:105 |
| GET | /sys/resume/myList | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,401 | - | - | - | src\main\java\com\fycs\smartrecruit\controller\CvResumeController.java:127 |
| GET | /sys/resume/poolSearch | HR_OR_ADMIN | 200,401,403 | - | keyword?:String, skill?:String, education?:String, recentCompany?:String, pageNo:Integer, pageSize:Integer | - | src\main\java\com\fycs\smartrecruit\controller\CvResumeController.java:136 |
| POST | /sys/resume/uploadAndParse | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,400,401,503 | - | file:MultipartFile | - | src\main\java\com\fycs\smartrecruit\controller\CvResumeController.java:67 |

### DashboardController

| Method | Path | Role | Codes | Path vars | Query params | Body | Source |
| --- | --- | --- | --- | --- | --- | --- | --- |
| GET | /sys/dashboard/applicationAgingBuckets | HR_OR_ADMIN | 200,401,403 | - | - | - | src\main\java\com\fycs\smartrecruit\controller\DashboardController.java:127 |
| GET | /sys/dashboard/conversionMetrics | HR_OR_ADMIN | 200,401,403 | - | - | - | src\main\java\com\fycs\smartrecruit\controller\DashboardController.java:82 |
| GET | /sys/dashboard/interviewerLeaderboard | HR_OR_ADMIN | 200,401,403 | - | limit:Integer | - | src\main\java\com\fycs\smartrecruit\controller\DashboardController.java:88 |
| GET | /sys/dashboard/interviewerScoreDispersion | HR_OR_ADMIN | 200,401,403 | - | limit:Integer | - | src\main\java\com\fycs\smartrecruit\controller\DashboardController.java:99 |
| GET | /sys/dashboard/interviewStats | HR_OR_ADMIN | 200,401,403 | - | - | - | src\main\java\com\fycs\smartrecruit\controller\DashboardController.java:65 |
| GET | /sys/dashboard/jobFunnel | HR_OR_ADMIN | 200,401,403 | - | limit:Integer | - | src\main\java\com\fycs\smartrecruit\controller\DashboardController.java:71 |
| GET | /sys/dashboard/jobOfferConversionRanking | HR_OR_ADMIN | 200,401,403 | - | limit:Integer | - | src\main\java\com\fycs\smartrecruit\controller\DashboardController.java:110 |
| GET | /sys/dashboard/offerQualitySummary | HR_OR_ADMIN | 200,401,403 | - | - | - | src\main\java\com\fycs\smartrecruit\controller\DashboardController.java:121 |
| GET | /sys/dashboard/summary | HR_OR_ADMIN | 200,401,403 | - | - | - | src\main\java\com\fycs\smartrecruit\controller\DashboardController.java:51 |

### DepartmentController

| Method | Path | Role | Codes | Path vars | Query params | Body | Source |
| --- | --- | --- | --- | --- | --- | --- | --- |
| POST | /sys/department/create | HR_OR_ADMIN | 200,400,401,403 | - | - | req:DepartmentSaveReqDTO | src\main\java\com\fycs\smartrecruit\controller\DepartmentController.java:27 |
| POST | /sys/department/delete/{id} | HR_OR_ADMIN | 200,400,401,403 | id:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\DepartmentController.java:74 |
| GET | /sys/department/list | AUTHENTICATED | 200,401 | - | - | - | src\main\java\com\fycs\smartrecruit\controller\DepartmentController.java:93 |
| GET | /sys/department/tree | AUTHENTICATED | 200,401 | - | - | - | src\main\java\com\fycs\smartrecruit\controller\DepartmentController.java:102 |
| POST | /sys/department/update/{id} | HR_OR_ADMIN | 200,400,401,403 | id:Long | - | req:DepartmentSaveReqDTO | src\main\java\com\fycs\smartrecruit\controller\DepartmentController.java:46 |

### DictController

| Method | Path | Role | Codes | Path vars | Query params | Body | Source |
| --- | --- | --- | --- | --- | --- | --- | --- |
| POST | /sys/dict/create | HR_OR_ADMIN | 200,401,403 | - | - | req:SysDictSaveReqDTO | src\main\java\com\fycs\smartrecruit\controller\DictController.java:40 |
| POST | /sys/dict/delete/{id} | HR_OR_ADMIN | 200,401,403 | id:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\DictController.java:55 |
| GET | /sys/dict/items | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,400,401 | - | dictType:String | - | src\main\java\com\fycs\smartrecruit\controller\DictController.java:31 |
| POST | /sys/dict/refresh/{dictType} | HR_OR_ADMIN | 200,401,403 | dictType:String | - | - | src\main\java\com\fycs\smartrecruit\controller\DictController.java:63 |
| POST | /sys/dict/update/{id} | HR_OR_ADMIN | 200,401,403 | id:Long | - | req:SysDictSaveReqDTO | src\main\java\com\fycs\smartrecruit\controller\DictController.java:47 |

### HcRequestController

| Method | Path | Role | Codes | Path vars | Query params | Body | Source |
| --- | --- | --- | --- | --- | --- | --- | --- |
| POST | /sys/hc/approve/{requestId} | HR_OR_ADMIN | 200,401,403 | requestId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\HcRequestController.java:54 |
| POST | /sys/hc/cancel/{requestId} | HR_OR_ADMIN | 200,401,403 | requestId:Long | reason?:String | - | src\main\java\com\fycs\smartrecruit\controller\HcRequestController.java:70 |
| POST | /sys/hc/create | HR_OR_ADMIN | 200,401,403 | - | - | req:HcRequestCreateReqDTO | src\main\java\com\fycs\smartrecruit\controller\HcRequestController.java:32 |
| GET | /sys/hc/detail/{requestId} | HR_OR_ADMIN | 200,401,403 | requestId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\HcRequestController.java:78 |
| GET | /sys/hc/list | HR_OR_ADMIN | 200,401,403 | - | requesterUserId?:Long, approverUserId?:Long, deptId?:Long, status?:String, pageNo:Integer, pageSize:Integer | - | src\main\java\com\fycs\smartrecruit\controller\HcRequestController.java:101 |
| GET | /sys/hc/myList | HR_OR_ADMIN | 200,401,403 | - | status?:String, pageNo:Integer, pageSize:Integer | - | src\main\java\com\fycs\smartrecruit\controller\HcRequestController.java:85 |
| POST | /sys/hc/reject/{requestId} | HR_OR_ADMIN | 200,401,403 | requestId:Long | - | req?:HcRequestRejectReqDTO | src\main\java\com\fycs\smartrecruit\controller\HcRequestController.java:61 |
| POST | /sys/hc/submit/{requestId} | HR_OR_ADMIN | 200,401,403 | requestId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\HcRequestController.java:47 |
| POST | /sys/hc/update/{requestId} | HR_OR_ADMIN | 200,401,403 | requestId:Long | - | req:HcRequestUpdateReqDTO | src\main\java\com\fycs\smartrecruit\controller\HcRequestController.java:39 |

### InterviewController

| Method | Path | Role | Codes | Path vars | Query params | Body | Source |
| --- | --- | --- | --- | --- | --- | --- | --- |
| GET | /sys/interview/detail/{applicationId} | HR_OR_ADMIN | 200,401,403 | applicationId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\InterviewController.java:64 |
| POST | /sys/interview/evaluate | HR_OR_ADMIN | 200,400,401,403,503 | - | - | req:InterviewEvaluateReqDTO | src\main\java\com\fycs\smartrecruit\controller\InterviewController.java:47 |
| GET | /sys/interview/list | HR_OR_ADMIN | 200,401,403 | - | applicationId:Long | - | src\main\java\com\fycs\smartrecruit\controller\InterviewController.java:71 |
| GET | /sys/interview/schedule/calendar/{scheduleId} | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,401 | scheduleId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\InterviewController.java:183 |
| POST | /sys/interview/schedule/cancel/{scheduleId} | HR_OR_ADMIN | 200,401,403 | scheduleId:Long | reason?:String | - | src\main\java\com\fycs\smartrecruit\controller\InterviewController.java:97 |
| POST | /sys/interview/schedule/complete/{scheduleId} | HR_OR_ADMIN | 200,401,403 | scheduleId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\InterviewController.java:112 |
| POST | /sys/interview/schedule/confirm/{scheduleId} | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,401 | scheduleId:Long | - | req:InterviewScheduleConfirmReqDTO | src\main\java\com\fycs\smartrecruit\controller\InterviewController.java:105 |
| POST | /sys/interview/schedule/create | HR_OR_ADMIN | 200,401,403 | - | - | req:InterviewScheduleCreateReqDTO | src\main\java\com\fycs\smartrecruit\controller\InterviewController.java:82 |
| GET | /sys/interview/schedule/detail/{scheduleId} | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,401 | scheduleId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\InterviewController.java:127 |
| GET | /sys/interview/schedule/list | HR_OR_ADMIN | 200,401,403 | - | applicationId?:Long, candidateUserId?:Long, interviewerUserId?:Long, status?:String, pageNo:Integer, pageSize:Integer | - | src\main\java\com\fycs\smartrecruit\controller\InterviewController.java:148 |
| GET | /sys/interview/schedule/myList | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,401 | - | status?:String, pageNo:Integer, pageSize:Integer | - | src\main\java\com\fycs\smartrecruit\controller\InterviewController.java:133 |
| POST | /sys/interview/schedule/notify/{scheduleId} | HR_OR_ADMIN | 200,401,403 | scheduleId:Long | - | req:InterviewScheduleNotifyReqDTO | src\main\java\com\fycs\smartrecruit\controller\InterviewController.java:119 |
| POST | /sys/interview/schedule/remindPendingConfirm | HR_OR_ADMIN | 200,401,403 | - | hours?:Integer | - | src\main\java\com\fycs\smartrecruit\controller\InterviewController.java:176 |
| POST | /sys/interview/schedule/remindUpcoming | HR_OR_ADMIN | 200,401,403 | - | hours?:Integer | - | src\main\java\com\fycs\smartrecruit\controller\InterviewController.java:169 |
| POST | /sys/interview/schedule/update/{scheduleId} | HR_OR_ADMIN | 200,401,403 | scheduleId:Long | - | req:InterviewScheduleUpdateReqDTO | src\main\java\com\fycs\smartrecruit\controller\InterviewController.java:89 |

### JobPostController

| Method | Path | Role | Codes | Path vars | Query params | Body | Source |
| --- | --- | --- | --- | --- | --- | --- | --- |
| POST | /sys/job/changeStatus/{id} | HR_OR_ADMIN | 200,400,401,403 | id:Long | status:String | - | src\main\java\com\fycs\smartrecruit\controller\JobPostController.java:121 |
| POST | /sys/job/create | HR_OR_ADMIN | 200,400,401,403 | - | - | req:JobPostSaveReqDTO | src\main\java\com\fycs\smartrecruit\controller\JobPostController.java:32 |
| POST | /sys/job/delete/{id} | HR_OR_ADMIN | 200,400,401,403 | id:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\JobPostController.java:83 |
| GET | /sys/job/detail/{id} | AUTHENTICATED | 200,400,401 | id:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\JobPostController.java:95 |
| GET | /sys/job/list | AUTHENTICATED | 200,401 | - | keyword?:String, status?:String, urgentOnly?:Integer, pageNo:Integer, pageSize:Integer | - | src\main\java\com\fycs\smartrecruit\controller\JobPostController.java:104 |
| POST | /sys/job/markUrgent/{id} | HR_OR_ADMIN | 200,400,401,403 | id:Long | urgent:Integer | - | src\main\java\com\fycs\smartrecruit\controller\JobPostController.java:138 |
| GET | /sys/job/matchTop/{jobPostId} | HR_OR_ADMIN | 200,400,401,403 | jobPostId:Long | limit:Integer | - | src\main\java\com\fycs\smartrecruit\controller\JobPostController.java:152 |
| POST | /sys/job/update/{id} | HR_OR_ADMIN | 200,400,401,403 | id:Long | - | req:JobPostSaveReqDTO | src\main\java\com\fycs\smartrecruit\controller\JobPostController.java:54 |

### OfferController

| Method | Path | Role | Codes | Path vars | Query params | Body | Source |
| --- | --- | --- | --- | --- | --- | --- | --- |
| POST | /sys/offer/approve/{offerId} | ADMIN | 200,401,403 | offerId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\OfferController.java:46 |
| POST | /sys/offer/candidateConfirm/{offerId} | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,401 | offerId:Long | - | req:OfferCandidateConfirmReqDTO | src\main\java\com\fycs\smartrecruit\controller\OfferController.java:69 |
| POST | /sys/offer/create | HR_OR_ADMIN | 200,401,403 | - | - | req:OfferCreateReqDTO | src\main\java\com\fycs\smartrecruit\controller\OfferController.java:32 |
| GET | /sys/offer/detail/{offerId} | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,401 | offerId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\OfferController.java:76 |
| POST | /sys/offer/issue/{offerId} | HR_OR_ADMIN | 200,401,403 | offerId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\OfferController.java:62 |
| GET | /sys/offer/list | HR_OR_ADMIN | 200,401,403 | - | status?:String, candidateUserId?:Long, jobPostId?:Long, pageNo:Integer, pageSize:Integer | - | src\main\java\com\fycs\smartrecruit\controller\OfferController.java:97 |
| GET | /sys/offer/myList | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,401 | - | status?:String, pageNo:Integer, pageSize:Integer | - | src\main\java\com\fycs\smartrecruit\controller\OfferController.java:82 |
| POST | /sys/offer/reject/{offerId} | ADMIN | 200,401,403 | offerId:Long | - | req?:OfferRejectReqDTO | src\main\java\com\fycs\smartrecruit\controller\OfferController.java:53 |
| POST | /sys/offer/submit/{offerId} | HR_OR_ADMIN | 200,401,403 | offerId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\OfferController.java:39 |

### OnboardingController

| Method | Path | Role | Codes | Path vars | Query params | Body | Source |
| --- | --- | --- | --- | --- | --- | --- | --- |
| GET | /sys/onboarding/detail/{onboardingId} | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,401 | onboardingId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\OnboardingController.java:54 |
| GET | /sys/onboarding/detailByOffer/{offerId} | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,401 | offerId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\OnboardingController.java:60 |
| GET | /sys/onboarding/list | HR_OR_ADMIN | 200,401,403 | - | status?:String, candidateUserId?:Long, pageNo:Integer, pageSize:Integer | - | src\main\java\com\fycs\smartrecruit\controller\OnboardingController.java:81 |
| GET | /sys/onboarding/myList | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,401 | - | status?:String, pageNo:Integer, pageSize:Integer | - | src\main\java\com\fycs\smartrecruit\controller\OnboardingController.java:66 |
| POST | /sys/onboarding/reject/{onboardingId} | HR_OR_ADMIN | 200,401,403 | onboardingId:Long | - | req?:OnboardingReviewReqDTO | src\main\java\com\fycs\smartrecruit\controller\OnboardingController.java:45 |
| POST | /sys/onboarding/submit/{offerId} | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,401 | offerId:Long | - | req:OnboardingSubmitReqDTO | src\main\java\com\fycs\smartrecruit\controller\OnboardingController.java:31 |
| POST | /sys/onboarding/verify/{onboardingId} | HR_OR_ADMIN | 200,401,403 | onboardingId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\OnboardingController.java:38 |

### SysUserController

| Method | Path | Role | Codes | Path vars | Query params | Body | Source |
| --- | --- | --- | --- | --- | --- | --- | --- |
| GET | /sys/user/error | PUBLIC | 200 | - | - | - | src\main\java\com\fycs\smartrecruit\controller\SysUserController.java:63 |
| GET | /sys/user/info | AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK | 200,401 | - | - | - | src\main\java\com\fycs\smartrecruit\controller\SysUserController.java:51 |
| POST | /sys/user/login | PUBLIC | 200,400,401 | - | - | req:LoginReqDTO | src\main\java\com\fycs\smartrecruit\controller\SysUserController.java:30 |
| GET | /sys/user/test | PUBLIC | 200 | - | - | - | src\main\java\com\fycs\smartrecruit\controller\SysUserController.java:57 |

### TalentPoolController

| Method | Path | Role | Codes | Path vars | Query params | Body | Source |
| --- | --- | --- | --- | --- | --- | --- | --- |
| POST | /sys/talent/blacklist/{poolId} | HR_OR_ADMIN | 200,401,403 | poolId:Long | - | req?:TalentPoolBlacklistReqDTO | src\main\java\com\fycs\smartrecruit\controller\TalentPoolController.java:46 |
| GET | /sys/talent/detail/{poolId} | HR_OR_ADMIN | 200,401,403 | poolId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\TalentPoolController.java:62 |
| GET | /sys/talent/list | HR_OR_ADMIN | 200,401,403 | - | keyword?:String, poolStatus?:String, blacklistFlag?:Integer, ownerUserId?:Long, pageNo:Integer, pageSize:Integer | - | src\main\java\com\fycs\smartrecruit\controller\TalentPoolController.java:69 |
| POST | /sys/talent/moveStatus/{poolId} | HR_OR_ADMIN | 200,401,403 | poolId:Long | status:String | - | src\main\java\com\fycs\smartrecruit\controller\TalentPoolController.java:38 |
| POST | /sys/talent/removeBlacklist/{poolId} | HR_OR_ADMIN | 200,401,403 | poolId:Long | - | - | src\main\java\com\fycs\smartrecruit\controller\TalentPoolController.java:55 |
| POST | /sys/talent/upsert | HR_OR_ADMIN | 200,401,403 | - | - | req:TalentPoolUpsertReqDTO | src\main\java\com\fycs\smartrecruit\controller\TalentPoolController.java:31 |

## Refresh Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-matrix.ps1
powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-summary.ps1
powershell -ExecutionPolicy Bypass -File scripts/api-contract-matrix-smoke.ps1
```
