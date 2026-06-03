# Final Regression Health CP-107 (2026-06-02)

## Scope

- Run final regression with negative guard and backend health bundle.

## Evidence

| Check | Result |
| --- | --- |
| Full regression with negative guard | `total=3`, `passed=3`, `businessModulePassed=7`, `contractEndpointCount=93` |
| Negative contract guard | `400/403/404/409`, `copilotCode=200` |
| Backend health bundle | `total=3`, `passed=3`, `durationSeconds=10` |
| Health contract refresh | `matrixEndpointCount=93`, `summaryEndpointCount=93`, `contractSmokeEndpointCount=93`, `duplicateCount=0` |

## Time

- Backend health bundle started at `2026-06-02 19:19:09`.
- Backend health bundle finished at `2026-06-02 19:19:19`.
