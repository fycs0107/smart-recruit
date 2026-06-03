# Backend Health Bundle CP-82 (2026-06-02)

## Scope

- Refresh the one-command backend health bundle after CP-79 through CP-81.

## Command

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-health-bundle.ps1
```

## Evidence

| Check | Result |
| --- | --- |
| Bundle | `total=3`, `passed=3`, `durationSeconds=10` |
| Compile | `ok=true` |
| Contract refresh | `matrixEndpointCount=93`, `summaryEndpointCount=93`, `contractSmokeEndpointCount=93`, `duplicateCount=0` |
| Regression | `total=2`, `passed=2`, `businessModulePassed=7`, `contractEndpointCount=93` |

## Notes

- Bundle started at `2026-06-02 18:46:17` and finished at `2026-06-02 18:46:27`.
- MySQL printed the expected command-line password warning.
