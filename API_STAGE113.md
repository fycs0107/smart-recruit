# API Stage 113

## Scope

- Complete CP-126: interview schedule/reminder and HC approval refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/interview-schedule-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/interview-reminder-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/hc-approval-smoke.ps1
```

## Result

- Interview schedule passed with `scheduleId=100`, `completedStatus=COMPLETED`, `detailStatus=COMPLETED`.
- Interview reminder passed with `calendarHasIcs=true`, `candidateNotifyStatus=SENT`, `interviewerNotifyStatus=SENT`.
- HC approval passed with `requestId=100`, `approve2Status=APPROVED`, `detailStatus=APPROVED`.

## Next Focus

- CP-127 should refresh offer, onboarding, and talent-pool state-machine evidence.
