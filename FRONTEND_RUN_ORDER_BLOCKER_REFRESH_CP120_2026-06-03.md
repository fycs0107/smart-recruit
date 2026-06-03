# Frontend Run Order Blocker Refresh CP-120 (2026-06-03)

## Scope

- Refresh frontend joint-test order and browser blocker evidence.

## Evidence

| Check | Result |
| --- | --- |
| Run order smoke | `ok=true`, `total=12`, `firstArea=Login and Session`, `hasGuardCommand=true`, `hasContractNegativeCommand=true` |
| Browser target discovery | `ok=true`, `frontendMarkerCount=0`, `candidateUrlCount=3`, `hasBrowserTarget=false`, `backendJsonOnly=true` |
| Browser session preflight | `ok=true`, `status=blocked`, `backendReady=true`, `candidateApplyEvidenceReady=true`, `duplicateApplyCode=409`, `browserTargetReady=false`, `canRunBrowserSteps=false` |
| Browser blocker | `FrontendUrl is required before browser-side login/apply validation.` |
