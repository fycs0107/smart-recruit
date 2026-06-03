# API Stage 83

## Scope

- Complete CP-96: full regression with contract and negative guard.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1 -IncludeNegativeContract 1
```

## Result

- Combined regression passed with `total=3`, `passed=3`.
- Business module regression passed with `businessModuleTotal=7`, `businessModulePassed=7`.
- Contract endpoint count remained `93`.
- Negative contract cases passed with `400/403/404/409` and `copilotCode=200`.

## Next Focus

- CP-97 should refresh backend health bundle.
