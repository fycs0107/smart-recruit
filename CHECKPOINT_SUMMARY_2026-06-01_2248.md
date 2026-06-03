# Checkpoint Summary (CP-42)

## Scope
- Contract-oriented negative-case smoke coverage for explicit API error-code assertions.

## Changed files
- `API_STAGE29.md`
- `scripts/contract-negative-smoke.ps1`
- `SMOKE_TEST.md`
- `SMOKE_TEST_RESULT.md`
- `CHECKPOINT_LOG.md`
- `API_PROGRESS.md`

## Result
- Added deterministic assertions for 400/403/404/409.
- Added optional strict assertion mode for 503 (`-ExpectDeepSeek503 1`).
- Verified script on a fresh latest-code process (port 18080).

## Verification
- `mvnw.cmd -q -DskipTests compile`: passed
- `powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1`: passed (`total=7`, `passed=7`)
- `powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1 -BaseUrl http://localhost:18080 -ExpectDeepSeek503 0`: passed

## Next checkpoint
- CP-43: seed data evolution pack for richer conflict/permission regression scenarios.
