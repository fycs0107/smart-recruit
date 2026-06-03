# API Stage 40

## Scope

- Complete CP-53:
  - add a stale backend process guard for local QA
  - detect whether port `8080` is served by the current workspace
  - provide an explicit safe restart mode for current-workspace backend processes

## New Artifacts

- `scripts/backend-process-guard.ps1`
- `scripts/backend-process-guard-smoke.ps1`

## Commands

Check current backend process:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard.ps1
```

Smoke the guard:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1
```

Restart current workspace backend if the process is stale:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard.ps1 -Restart 1
```

## Safety Rule

- `-Restart 1` stops a port owner only when its command line belongs to the current workspace.
- if port `8080` is owned by a process outside this workspace, the script returns `blocked_external_process` and asks for manual intervention.

## Verification

- RED:
  - `scripts/backend-process-guard-smoke.ps1` failed while `scripts/backend-process-guard.ps1` was absent
- GREEN:
  - `scripts/backend-process-guard-smoke.ps1` passed with:
    - `ok=true`
    - `isCurrentWorkspace=true`
    - `ready=true`

