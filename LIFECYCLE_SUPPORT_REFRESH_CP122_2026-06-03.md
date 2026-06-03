# Lifecycle Support Refresh CP-122 (2026-06-03)

## Scope

- Refresh lifecycle, dict, resume-pool, and recommendation support-module evidence.

## Evidence

| Check | Result |
| --- | --- |
| Job lifecycle | `createJobCode=200`, `changeStatusCode=200`, `changedStatus=PAUSED`, `markUrgentCode=200`, `urgentFlag=1` |
| Candidate visibility | `candidateJobsCode=200`, `candidateCanSeePausedJob=false` |
| Dict module | `dictCreateCode=200`, `dictUpdateCode=200`, `dictRefreshCode=200`, `dictRefreshCount=1`, `dictDeleteCode=200` |
| Resume pool and recommendation | `poolSearchCode=200`, `poolTotal=3`, `recommendCode=200`, `recommendCount=3`, `recommendTopScore=56` |
