# API Stage 5 (Candidate Portal Convenience)

## Candidate Job Browse

- `GET /sys/candidate/jobs?pageNo=1&pageSize=10&keyword=java`
  - return job list with application status for current user

- `GET /sys/candidate/jobDetail/{jobPostId}`
  - return job info + current user's application status for this job

## Candidate Apply

- `POST /sys/candidate/quickApply`
  - body:
    - `jobPostId` (required)
    - `resumeId` (optional, latest resume will be used when empty)
  - behavior:
    - validate resume ownership
    - prevent duplicate application
    - create `biz_application` with `APPLIED`
    - create first application log

