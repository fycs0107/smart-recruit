# Full Regression With Negative Guard CP-81 (2026-06-02)

## Scope

- Run the combined business regression, API contract guard, and negative contract cases in one pass.

## Command

```powershell
powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1 -IncludeNegativeContract 1
```

## Evidence

| Check | Result |
| --- | --- |
| Combined total | `total=3`, `passed=3` |
| Business modules | `businessModuleTotal=7`, `businessModulePassed=7` |
| Contract endpoints | `contractEndpointCount=93` |
| Negative contracts | `400/403/404/409`, `copilotCode=200` |

## Notes

- MySQL printed the expected command-line password warning.
- Command exit code was `0`.
