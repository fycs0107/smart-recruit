# API Stage 68

## Scope

- Complete CP-81: run full regression with the API contract guard and negative contract cases enabled.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1 -IncludeNegativeContract 1
```

## Result

- Combined regression passed with `total=3`, `passed=3`.
- Business module regression passed with `businessModuleTotal=7`, `businessModulePassed=7`.
- Contract matrix guard passed with `contractEndpointCount=93`.
- Negative contract cases passed with `badRequestCode=400`, `forbiddenCode=403`, `notFoundCode=404`, `conflictCode=409`, `copilotCode=200`.
- MySQL printed the expected command-line password warning; the command exit code remained `0`.

## Next Focus

- CP-82 should refresh the backend health bundle.
