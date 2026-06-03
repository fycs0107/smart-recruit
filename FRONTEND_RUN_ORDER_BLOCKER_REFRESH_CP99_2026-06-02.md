# Frontend Run Order Blocker Refresh CP-99 (2026-06-02)

## Scope

- Refresh frontend joint-test run order and browser blocker status.

## Evidence

| Check | Result |
| --- | --- |
| Run order smoke | `ok=true`, `total=12`, `firstArea=Login and Session` |
| Browser target discovery | `hasBrowserTarget=false`, `backendJsonOnly=true` |
| Browser session preflight | `status=blocked`, `backendReady=true`, `candidateApplyEvidenceReady=true`, `duplicateApplyCode=409`, `canRunBrowserSteps=false` |

## Blocker

- `FrontendUrl is required before browser-side login/apply validation.`
