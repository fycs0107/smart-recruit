# Frontend Browser Preflight CP-66 (2026-06-02)

## Scope

- Prepare the first browser-side frontend run for login/session and candidate apply.
- Verify backend evidence is ready before asking for manual/browser UI execution.
- Keep the UI run blocked until a smart-recruit frontend URL is available.

## Preflight Command

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight.ps1
```

With a frontend URL:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight.ps1 -FrontendUrl http://localhost:5173
```

## Result

| Check | Result |
| --- | --- |
| Backend guard | `backendReady=true` |
| Candidate apply evidence | `candidateApplyEvidenceReady=true` |
| Duplicate apply contract | `duplicateApplyCode=409` |
| Browser target | `browserTargetReady=false` |
| Browser steps runnable | `canRunBrowserSteps=false` |
| Status | `blocked` |
| Blocker | `FrontendUrl is required before browser-side login/apply validation.` |

## Notes

- Backend evidence for login/session readiness and candidate apply duplicate behavior is available.
- No browser UI step was executed because the frontend URL is still missing.
- This checkpoint keeps `FE-013` open.
