# API Stage 7 (Role-aware Permission Guard)

## Role Convention

`sys_user.role_type`:

- `1`: Admin
- `2`: HR
- `3`: Candidate

## HR/Admin Only APIs

- `POST /sys/job/create`
- `POST /sys/job/update/{id}`
- `POST /sys/job/delete/{id}`
- `GET /sys/job/matchTop/{jobPostId}`
- `POST /sys/department/create`
- `POST /sys/department/update/{id}`
- `POST /sys/department/delete/{id}`
- `GET /sys/application/kanban`
- `POST /sys/application/move`
- `POST /sys/application/generateCopilot`
- `POST /sys/interview/evaluate`
- `GET /sys/interview/detail/{applicationId}`
- `GET /sys/interview/list`
- `GET /sys/dashboard/summary`

## Candidate APIs

- `GET /sys/candidate/jobs`
- `GET /sys/candidate/jobDetail/{jobPostId}`
- `POST /sys/candidate/quickApply`
- `GET /sys/application/myList`
- `GET /sys/application/timeline/{applicationId}`

