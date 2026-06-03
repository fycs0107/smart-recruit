# Backend Browser Blocker Refresh CP-89 (2026-06-02)

## Scope

- Refresh backend process guard and browser-track blocker state.

## Evidence

| Check | Result |
| --- | --- |
| Backend guard | `ok=true`, `isCurrentWorkspace=true`, `ready=true`, `port=8080` |
| Browser target discovery | `hasBrowserTarget=false`, `backendJsonOnly=true` |
| Browser session preflight | `status=blocked`, `backendReady=true`, `candidateApplyEvidenceReady=true`, `duplicateApplyCode=409`, `canRunBrowserSteps=false` |

## Blocker

- `FrontendUrl is required before browser-side login/apply validation.`
