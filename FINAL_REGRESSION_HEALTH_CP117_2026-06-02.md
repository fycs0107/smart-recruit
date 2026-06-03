# Final Regression Health CP-117 (2026-06-02)

## Scope

- Refresh AI/dashboard, full regression with negative guard, and backend health bundle.

## Evidence

| Check | Result |
| --- | --- |
| Shell AI health | `ok=true`, `statusCode=200`, `hasChoices=true`, `durationMs=1576` |
| Java DeepSeek connectivity | `ok=true`, `statusCode=200` |
| Dashboard endpoint codes | all returned `200` |
| Full regression with negative guard | `total=3`, `passed=3`, `businessModulePassed=7`, `contractEndpointCount=93` |
| Backend health bundle | `total=3`, `passed=3`, `durationSeconds=10` |

## Time

- Backend health bundle started at `2026-06-02 19:35:34`.
- Backend health bundle finished at `2026-06-02 19:35:44`.
