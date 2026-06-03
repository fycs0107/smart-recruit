# API Stage 25

## Scope

- Complete CP-37 (Module-13 advanced):
  - interview reminder trigger APIs
  - reminder logs
  - interview calendar export (ICS)

## SQL

- `sql/smart_recruit_v14_interview_reminder.sql`
  - new table: `biz_interview_reminder_log`

## Interview Schedule Advanced APIs

Base path: `/sys/interview/schedule`

- `POST /remindUpcoming?hours=24` (HR/Admin)
- `POST /remindPendingConfirm?hours=6` (HR/Admin)
- `GET /calendar/{scheduleId}`

## Behavior

- Reminder APIs update schedule notify fields and insert reminder logs.
- Calendar API returns `icsContent` for schedule import into external calendar tools.

## Verification

- compile:
  - `mvnw.cmd -q -DskipTests compile` (JDK17)
- reminder smoke:
  - `powershell -ExecutionPolicy Bypass -File scripts/interview-reminder-smoke.ps1`
