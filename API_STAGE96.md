# API Stage 96

## Scope

- Complete CP-109: frontend run-order and browser blocker refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-target-discovery-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight-smoke.ps1
```

## Result

- Run-order smoke passed with `total=12`, `firstArea=Login and Session`.
- Browser target discovery returned `hasBrowserTarget=false`.
- Browser preflight stayed `status=blocked`, with backend evidence ready and `duplicateApplyCode=409`.

## Next Focus

- CP-110 should reset seed data and refresh post-seed readiness.
