# QA Dry-Run Evidence (2026-06-02)

This file is the latest backend evidence pack before first-round frontend joint testing.

## Runtime State

- Spring Boot base URL: `http://localhost:8080`
- Current backend process after refresh:
  - process id: `37840`
  - port: `8080`
- Dry-run finding:
  - an older project backend process started at `2026-06-01 22:02:46` was still serving port `8080`
  - that stale process returned `500` for a bad-request offer-create case
  - after restarting the project backend, the same case returned the expected `400`

## Backend Health Bundle

Command:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-health-bundle.ps1
```

Result at `2026-06-02 11:01:13`:

- `total=3`
- `passed=3`
- `durationSeconds=13`
- compile: passed
- contract refresh:
  - `matrixEndpointCount=93`
  - `summaryEndpointCount=93`
  - `contractSmokeEndpointCount=93`
  - `duplicateCount=0`
- full regression with contract guard:
  - `businessModuleTotal=7`
  - `businessModulePassed=7`
  - `contractEndpointCount=93`

## Negative Contract Smoke

Command:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1
```

Result at `2026-06-02 11:00`:

- `adminLoginCode=200`
- `candidateLoginCode=200`
- `badRequestCode=400`
- `forbiddenCode=403`
- `notFoundCode=404`
- `conflictCode=409`
- `copilotCode=200`
- `copilotStrict503=0`

## Seed Recovery

Use this command whenever frontend testing needs a full baseline reset:

```powershell
cmd /c "mysql -uroot -p0107 smart_recruit < sql\seed_full_test_data.sql"
```

Optional edge-case overlay for contract/error-code regression:

```powershell
cmd /c "mysql -uroot -p0107 smart_recruit < sql\seed_contract_edge_cases.sql"
```

## Frontend-Test Invariants

- API contract snapshot endpoint count remains `93`.
- Business regression baseline remains `7/7`.
- Duplicate endpoint count remains `0`.
- Normal user tokens are obtained from `POST /sys/user/login`.
- HR/Admin APIs require role type `1` or `2`.
- Candidate-owned APIs should use candidate seed accounts such as `candidate_zhang`.
- DeepSeek-dependent endpoints may return `200` when upstream is available or `503` when intentionally unavailable.

## If A Contract Smoke Suddenly Fails

1. Confirm port `8080` is served by the current workspace backend, not an old Java process.
2. Recompile:

```powershell
cmd /c mvnw.cmd -q -DskipTests compile
```

3. Restart the Spring Boot process.
4. Re-run:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/backend-health-bundle.ps1
```

