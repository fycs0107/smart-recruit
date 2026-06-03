# API Stage 107

## Scope

- Complete CP-120: frontend run-order and browser blocker refresh.

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-target-discovery-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight-smoke.ps1
```

## Result

- Frontend joint-test order passed with `ok=true`, `total=12`, `firstArea=Login and Session`.
- Browser target discovery found no smart-recruit frontend target: `frontendMarkerCount=0`, `hasBrowserTarget=false`, `backendJsonOnly=true`.
- Browser session preflight remains blocked by missing `FrontendUrl`, with `backendReady=true`, `candidateApplyEvidenceReady=true`, `duplicateApplyCode=409`, `canRunBrowserSteps=false`.

## Next Focus

- CP-121 should reset seed data and verify post-seed readiness.
