# API Stage 53

## Scope

- Complete CP-66:
  - add a browser session/apply preflight gate for the first browser-side frontend checks
  - verify backend readiness and candidate quick-apply duplicate evidence before UI execution
  - keep the actual browser UI run blocked until `FrontendUrl` is provided

## New Artifacts

- `scripts/frontend-browser-session-preflight.ps1`
- `scripts/frontend-browser-session-preflight-smoke.ps1`
- `FRONTEND_BROWSER_PREFLIGHT_CP66_2026-06-02.md`

## Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight.ps1
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight-smoke.ps1
```

When a frontend URL is available:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight.ps1 -FrontendUrl http://localhost:5173
```

## Result

- preflight:
  - `ok=true`
  - `status=blocked`
  - `backendReady=true`
  - `candidateApplyEvidenceReady=true`
  - `duplicateApplyCode=409`
  - `browserTargetReady=false`
  - `canRunBrowserSteps=false`
  - blocker: `FrontendUrl is required before browser-side login/apply validation.`

## Next Focus

- CP-67 should provide or start the smart-recruit frontend URL and rerun `scripts/frontend-browser-session-preflight.ps1 -FrontendUrl <url>`.
- If the URL is browser-ready, CP-67 should execute the login/session and candidate apply UI checks.
