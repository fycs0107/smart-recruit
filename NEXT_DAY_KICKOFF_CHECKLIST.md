# Next-Day Kickoff Checklist

## 1) Environment Readiness

- Confirm Java 17
- Confirm MySQL + Redis up
- Confirm app starts on `:8080`

## 2) Fast Validation

1. `cmd /c mvnw.cmd -q -DskipTests compile`
2. `powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1`
3. `powershell -ExecutionPolicy Bypass -File scripts/ai-health-check.ps1`
4. `powershell -ExecutionPolicy Bypass -File scripts/java-deepseek-connectivity.ps1`

## 3) Resume Point

- Start from `CP-25` in `CHECKPOINT_LOG.md`.
- If needed, say:
  - `继续上次检查点 CP-25`

## 4) Priority Suggestions

1. Decide whether to stabilize Java -> DeepSeek connectivity in this environment.
2. If stable, run full smoke (`scripts/smoke-test.ps1`) and refresh `SMOKE_TEST_RESULT.md`.
3. Continue requirement-driven business modules (match/interview follow-up flows).

## 5) Packaging

- Follow `COMMIT_PLAN_CP13_CP24.md` for grouped commits and lower merge risk.
