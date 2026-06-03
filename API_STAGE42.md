# API Stage 42

## Scope

- Complete CP-55:
  - convert first-round frontend joint-test order into an executable checklist script
  - keep a Markdown run order for manual testers

## New Artifacts

- `scripts/frontend-joint-test-order.ps1`
- `scripts/frontend-joint-test-order-smoke.ps1`
- `FRONTEND_JOINT_TEST_RUN_ORDER.md`

## Commands

Generate full JSON checklist:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order.ps1
```

Generate one step:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order.ps1 -Step 8
```

Smoke the checklist:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/frontend-joint-test-order-smoke.ps1
```

## Verification

- RED:
  - smoke failed while `scripts/frontend-joint-test-order.ps1` was missing
- GREEN:
  - smoke passed with:
    - `total=12`
    - `firstArea=Login and Session`
    - guard command present
    - contract negative command present

