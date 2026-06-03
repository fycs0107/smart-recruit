# API Stage 102

## Scope

- Complete CP-115: interview schedule/reminder and HC approval refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/interview-schedule-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/interview-reminder-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/hc-approval-smoke.ps1
```

## Result

- Interview schedule passed with `completedStatus=COMPLETED`.
- Interview reminder passed with `calendarHasIcs=true`.
- HC approval passed with `detailStatus=APPROVED`.

## Next Focus

- CP-116 should refresh offer, onboarding, and talent-pool state-machine evidence.
