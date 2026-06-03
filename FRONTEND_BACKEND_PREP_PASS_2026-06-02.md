# Frontend/Backend Joint-Test Prep Pass (2026-06-02)

## Scope

- CP-60 first prep pass before starting first-round frontend/backend joint testing.
- Source runbook: `LOCAL_QA_QUICKSTART.md`
- Contract review source: `scripts/contract-snapshot-review.ps1`

## Run Context

- executed at: `2026-06-02 12:19:31`
- backend base URL: `http://localhost:8080`
- workspace: `D:\bigdata\smart-recruit`
- seed mode: full seed reset applied through `-ApplySeed 1`

## Readiness Summary

| Gate | Command | Result | Key Signal |
| --- | --- | --- | --- |
| Backend process guard | `powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1` | passed | `ok=true`, `isCurrentWorkspace=true`, `ready=true`, `processId=37840` |
| Post-seed readiness | `powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1` | passed | `total=4`, `passed=4`, all readiness flags true |
| Contract review smoke | `powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review-smoke.ps1` | passed | `endpointCount=93`, `endpointDelta=0`, `duplicateCount=0`, `rolePolicyCount=6` |
| Joint-test order | `powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order.ps1` | passed | `total=12`, first area `Login and Session` |
| Full contract review | `powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review.ps1` | passed | `sourceMappingCount=93`, `sourceMappingDelta=0`, `missingRoleCount=0` |

## Contract Review Snapshot

- `ok=true`
- `expectedEndpointCount=93`
- `endpointCount=93`
- `endpointDelta=0`
- `sourceMappingCount=93`
- `sourceMappingDelta=0`
- `unknownMethodCount=0`
- `duplicate.count=0`
- `missingRole.count=0`
- `rolePolicyCount=6`

## Role Distribution

| Role Policy | Count |
| --- | ---: |
| `ADMIN` | 2 |
| `AUTHENTICATED` | 4 |
| `AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK` | 23 |
| `HR_OR_ADMIN` | 60 |
| `OWNER_OR_HR_ADMIN` | 1 |
| `PUBLIC` | 3 |

## Joint-Test Start Order

1. Login and Session
2. Dashboard Summary
3. Resume OCR and AI Parse
4. Candidate Job and Apply
5. HR Application Kanban
6. Interview Schedule
7. Interview Evaluation
8. Offer Flow
9. Onboarding
10. Talent Pool
11. HC Approval
12. Contract Negative Cases

## Handoff Notes

- Begin with `FRONTEND_JOINT_TEST_RUN_ORDER.md` and run steps in order.
- Before filing a backend bug, attach this prep pass plus the relevant backend smoke command output.
- Use `FRONTEND_TRIAGE_BOARD.md` for intake and `FRONTEND_ISSUE_TEMPLATES.md` for the issue body.
- If manual testing mutates seed state, rerun `powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1`.
