# Full Regression Negative CP-96 (2026-06-02)

## Scope

- Run full regression with API contract and negative contract guard enabled.

## Evidence

| Check | Result |
| --- | --- |
| Combined regression | `total=3`, `passed=3` |
| Business modules | `businessModuleTotal=7`, `businessModulePassed=7` |
| Contract matrix | `contractEndpointCount=93`, `sourceMappingCount=93`, `duplicateCount=0` |
| Negative contract | `badRequestCode=400`, `forbiddenCode=403`, `notFoundCode=404`, `conflictCode=409`, `copilotCode=200` |
