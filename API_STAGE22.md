# API Stage 22

## Scope

- Complete CP-34 (Module-13 base):
  - interview scheduling
  - candidate/interviewer confirmation
  - notification status tracking

## SQL

- `sql/smart_recruit_v11_interview_schedule.sql`
  - new table: `biz_interview_schedule`
  - covers:
    - schedule status (`PENDING/CONFIRMED/CANCELLED/COMPLETED`)
    - participant confirm status
    - notification delivery status

## Interview Schedule APIs

Base path: `/sys/interview/schedule`

- `POST /create` (HR/Admin)
  - body:
    - `applicationId`
    - `interviewerUserId`
    - `scheduledTime` (`yyyy-MM-dd HH:mm:ss`)
    - `durationMinutes` (optional, default 60)
    - `meetingType` (`ONLINE/OFFLINE/PHONE`, optional)
    - `meetingLink` / `meetingAddress` / `remark` (optional)

- `POST /update/{scheduleId}` (HR/Admin)
- `POST /cancel/{scheduleId}` (HR/Admin)
  - query: `reason` (optional)
- `POST /confirm/{scheduleId}` (candidate/interviewer)
  - body:
    - `accept` (`1` accept, `0` decline)
    - `reason` (optional)
- `POST /complete/{scheduleId}` (HR/Admin)
- `POST /notify/{scheduleId}` (HR/Admin)
  - body:
    - `target` (`CANDIDATE`/`INTERVIEWER`)
    - `success` (`1` success, `0` failed)
- `GET /detail/{scheduleId}` (HR/Admin or related participant)
- `GET /myList` (current user)
  - query: `status`, `pageNo`, `pageSize`
- `GET /list` (HR/Admin)
  - query: `applicationId`, `candidateUserId`, `interviewerUserId`, `status`, `pageNo`, `pageSize`

## Status Rules

- Schedule state machine:
  - `PENDING -> CONFIRMED/CANCELLED`
  - `CONFIRMED -> COMPLETED/CANCELLED`
- `COMPLETED` and `CANCELLED` are terminal states.

## Verification

- compile:
  - `mvnw.cmd -q -DskipTests compile` (JDK17)
- schedule smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/interview-schedule-smoke.ps1`
