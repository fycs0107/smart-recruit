# API Stage 36

## Scope

- Complete CP-49:
  - frontend integration issue template pack
  - standardize first-round issue reports for fast backend triage

## New Artifact

- `FRONTEND_ISSUE_TEMPLATES.md`

## Template Types

- API contract mismatch
- auth or role permission issue
- seed data or state issue
- OCR or AI issue
- state machine issue
- frontend display or interaction issue

## Verification

- document review:
  - issue template file read from disk
- combined regression with contract matrix guard:
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1`
