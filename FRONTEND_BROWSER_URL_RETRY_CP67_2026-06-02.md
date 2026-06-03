# Frontend Browser URL Retry CP-67 (2026-06-02)

## Scope

- Retry browser session/apply preflight with a concrete frontend URL.
- Candidate URL: `http://localhost:5173`.

## Command

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-browser-session-preflight.ps1 -FrontendUrl http://localhost:5173
```

## Evidence

| Check | Result |
| --- | --- |
| Backend ready | `true` |
| Candidate apply evidence ready | `true` |
| Duplicate apply code | `409` |
| Frontend URL | `http://localhost:5173` |
| Frontend reachable | `false` |
| Browser target ready | `false` |
| Browser steps runnable | `false` |
| Status | `blocked` |
| Blocker | `FrontendUrl is not reachable.` |

## Notes

- Login/session and candidate apply UI checks were not executed.
- Backend evidence remains ready for frontend testing.
- `FE-013` remains the active blocker.
