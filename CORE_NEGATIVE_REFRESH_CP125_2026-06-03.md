# Core Negative Refresh CP-125 (2026-06-03)

## Scope

- Refresh negative contract and core flow evidence.

## Evidence

| Check | Result |
| --- | --- |
| Negative contract | `badRequestCode=400`, `forbiddenCode=403`, `notFoundCode=404`, `conflictCode=409`, `copilotCode=200`, `copilotStrict503=0` |
| Core flow | `loginCode=200`, `candidateJobsCode=200`, `jobListCode=200`, `dashboardCode=200`, `applicationId=5`, `moveCode=200`, `kanbanCode=200` |
| Core readback | `fromStatus=REJECTED`, `targetStatus=REJECTED`, `movedStatus=REJECTED`, `timelineCount=3`, `myListCode=200`, `myListCount=1` |
