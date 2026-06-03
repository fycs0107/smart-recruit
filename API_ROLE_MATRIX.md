# API Role Matrix

## Role Definition

- `Admin` (`role_type=1`)
- `HR` (`role_type=2`)
- `Candidate` (`role_type=3`, legacy `5`)

## Auth Scope

- Public: `/sys/user/login`
- Auth required: all `/sys/**` business APIs except login

## Module Access Matrix

### Candidate-side

- `Candidate/Admin/HR`: `/sys/candidate/jobs`, `/sys/candidate/jobDetail/{id}`
- `Candidate`: `/sys/candidate/quickApply`, `/sys/candidate/recommendJobs`
- `Candidate`: `/sys/application/myList`, `/sys/application/timeline/{applicationId}` (own data)

### Resume & Match

- `Any authenticated`: `/sys/resume/uploadAndParse`, `/sys/resume/myList`, `/sys/resume/matchScore`, `/sys/resume/matchHistory`
- `HR/Admin`: `/sys/resume/poolSearch`

### Job/Department/Dictionary

- `Any authenticated`: `/sys/job/list`, `/sys/job/detail/{id}`
- `HR/Admin`: job create/update/delete/status/urgent/matchTop
- `HR/Admin`: all `/sys/department/*`
- `Any authenticated`: `/sys/dict/items`
- `HR/Admin`: dict create/update/delete/refresh

### Application Flow

- `Candidate`: apply/quickApply/myList/timeline
- `HR/Admin`: kanban/move/batchMove/generateCopilot

### Interview

- `HR/Admin`: evaluate/detail/list
- `HR/Admin`: schedule create/update/cancel/complete/notify/list/remind*
- `Candidate/Interviewer/HR/Admin`: schedule confirm/detail/myList/calendar (with ownership checks)

### Offer

- `HR/Admin`: create/submit/issue/list/detail
- `Admin`: approve/reject
- `Candidate`: candidateConfirm, myList, own detail

### Talent Pool

- `HR/Admin`: all `/sys/talent/*`

### HC Approval

- `HR/Admin`: create/update/submit/cancel/detail/myList/list
- Approver checks in service:
  - manager approve/reject on `PENDING_MANAGER`
  - hrbp approve/reject on `PENDING_HRBP`
  - admin can override

### Onboarding

- `Candidate`: submit/{offerId}, own detail/myList
- `HR/Admin`: verify/reject/list/detail

## Notes

- Role checks are enforced in `PermissionGuard` + service-level ownership checks.
- Unauthorized and forbidden responses are normalized to `401/403` in CP-39.
