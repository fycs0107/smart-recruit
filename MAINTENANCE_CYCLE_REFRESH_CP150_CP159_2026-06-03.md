# Maintenance Cycle Refresh CP-150 to CP-159 (2026-06-03)

## Scope

- Refresh the third complete backend-side maintenance cycle while browser UI remains blocked by missing `FrontendUrl`.

## Evidence

| Checkpoint | Check | Result |
| --- | --- | --- |
| CP-150 | Frontend run-order/browser gate | `orderTotal=12`, `hasBrowserTarget=false`, `preflightStatus=blocked`, `canRunBrowserSteps=false`, `duplicateApplyCode=409` |
| CP-151 | Seed/readiness | `checkedTables=15`, `readinessTotal=4`, `readinessPassed=4`, `seedReady=true`, `backendReady=true`, `contractReady=true`, `healthReady=true` |
| CP-152 | Lifecycle support | `changedStatus=PAUSED`, `candidateCanSeePausedJob=false`, `dictRefreshCode=200`, `poolSearchCode=200`, `recommendCount=3` |
| CP-153 | Dedicated evidence | `firstApplyCode=200`, `duplicateApplyCode=409`, `createdInMyList=true`, `evaluationId=100`, `listedEvaluationFound=true` |
| CP-154 | Contract artifacts | `endpointCount=93`, `controllerCount=13`, `rolePolicyCount=6`, `sourceMappingCount=93`, `duplicateCount=0`, `endpointDelta=0` |
| CP-155 | Core/negative | `badRequestCode=400`, `forbiddenCode=403`, `notFoundCode=404`, `conflictCode=409`, `dashboardCode=200`, `moveCode=200`, `kanbanCode=200` |
| CP-156 | Interview/HC | `completedStatus=COMPLETED`, `detailStatus=COMPLETED`, `calendarHasIcs=true`, `approve2Status=APPROVED` |
| CP-157 | State machine | `secondOfferCode=409`, `secondOfferStatus=CANDIDATE_ACCEPTED`, `onboardingDetailStatus=VERIFIED`, `removeStatus=RESERVE`, `detailBlacklistFlag=0` |
| CP-158 | AI/regression/health | `aiStatusCode=200`, `aiDurationMs=1760`, `javaStatusCode=200`, `regressionPassed=3`, `businessModulePassed=7`, `contractEndpointCount=93`, `healthPassed=3`, `healthDurationSeconds=12` |

## Browser Track

- Browser UI remains paused while `FE-013` is open.
- Resume only after `scripts/frontend-browser-session-preflight.ps1 -FrontendUrl <frontend-url>` returns `canRunBrowserSteps=true`.
