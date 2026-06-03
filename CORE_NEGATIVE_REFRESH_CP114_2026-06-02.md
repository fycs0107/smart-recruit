# Core Negative Refresh CP-114 (2026-06-02)

## Scope

- Refresh negative contract and core flow evidence.

## Evidence

| Check | Result |
| --- | --- |
| Negative contract | `badRequestCode=400`, `forbiddenCode=403`, `notFoundCode=404`, `conflictCode=409`, `copilotCode=200` |
| Core flow | `loginCode=200`, `candidateJobsCode=200`, `jobListCode=200`, `dashboardCode=200`, `moveCode=200`, `kanbanCode=200` |
| Core readback | `timelineCount=3`, `myListCount=1` |
