# API Stage 37

## Scope

- Complete CP-50:
  - final morning handoff index
  - provide a single index linking QA command center, joint-test checklist, issue templates, contract artifacts, and latest checkpoint summaries

## New Artifact

- `MORNING_HANDOFF_INDEX_2026-06-02.md`

## Index Coverage

- start-here documents
- contract artifacts
- main smoke commands
- seed recovery commands
- latest checkpoint summaries
- resume pointer

## Verification

- handoff index read from disk
- combined regression with contract matrix guard:
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1`
