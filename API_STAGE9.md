# API Stage 9

## Scope

- Query efficiency pass for candidate/application list interfaces.
- Service-layer extraction for read-heavy list/detail APIs.
- Role boundary and failure-code contract notes for frontend/test use.

## Implementation Summary

### New Services

- `ApplicationQueryService`
  - `myList(...)`: moved from in-memory pagination to DB-side pagination (`limit offset,size`).
  - `kanban(...)`: keeps original behavior, but replaces N+1 resume/job queries with batch loads.
- `CandidateQueryService`
  - `jobs(...)`: moved from full-table scan + subList to DB-side pagination.
  - `jobDetail(...)`: unified job + apply-state view assembly.

### Controller Changes

- `ApplicationController`
  - `/sys/application/myList` -> delegates to `ApplicationQueryService.myList`.
  - `/sys/application/kanban` -> delegates to `ApplicationQueryService.kanban`.
- `CandidateController`
  - `/sys/candidate/jobs` -> delegates to `CandidateQueryService.jobs`.
  - `/sys/candidate/jobDetail/{jobPostId}` -> delegates to `CandidateQueryService.jobDetail`.

## Role Boundary Notes

Role convention:

- `1 = Admin`
- `2 = HR`
- `3 = Candidate`

Endpoints in this stage:

- Candidate accessible (any logged-in role):
  - `GET /sys/candidate/jobs`
  - `GET /sys/candidate/jobDetail/{jobPostId}`
  - `GET /sys/application/myList` (shows current user's own applications)
- HR/Admin only:
  - `GET /sys/application/kanban`
  - `POST /sys/application/move`
  - `POST /sys/application/generateCopilot`

## Failure Code Contract

Current project uses `ResultDTO` body code:

- `code=200`: success
- `code=500`: business/runtime error

Important: transport-level HTTP status may still be `200`, so clients must read `ResultDTO.code`.

### Endpoint Error Cases

- `GET /sys/candidate/jobs`
  - no business error for valid authenticated call
- `GET /sys/candidate/jobDetail/{jobPostId}`
  - `code=500`, `message=Job post not found.`
- `GET /sys/application/myList`
  - `code=500`, `message=Invalid application status.` when `status` not in `{APPLIED, SCREENING, INTERVIEW, OFFERED, REJECTED}`
- `GET /sys/application/kanban`
  - `code=500`, `message=Permission denied: HR or Admin role required.` for non-HR/Admin

## Compatibility

- No dependency/version changes.
- Preserves existing response schema and auth mechanism (`@RequestAttribute("currentUserId")`).
- Works with legacy-compatible schema path already introduced in prior checkpoints.
