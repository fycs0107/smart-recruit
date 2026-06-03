# Final Regression Health CP-128 (2026-06-03)

## Scope

- Refresh AI/dashboard, full regression with negative guard, and backend health bundle.

## Evidence

| Check | Result |
| --- | --- |
| Shell AI health | `ok=true`, `statusCode=200`, `hasChoices=true`, `durationMs=1547` |
| Java DeepSeek connectivity | `ok=true`, `statusCode=200` |
| Dashboard endpoint codes | all returned `200`; `jobFunnelRows=4`, `leaderboardRows=1`, `dispersionRows=1`, `offerRankingRows=4`, `agingRows=4` |
| Full regression with negative guard | `total=3`, `passed=3`, `businessModulePassed=7`, `contractEndpointCount=93`, `includeNegativeContract=1` |
| Backend health bundle | `total=3`, `passed=3`, `durationSeconds=12`, `matrixEndpointCount=93`, `summaryEndpointCount=93`, `contractSmokeEndpointCount=93` |

## Time

- Backend health bundle started at `2026-06-03 08:04:31`.
- Backend health bundle finished at `2026-06-03 08:04:43`.
