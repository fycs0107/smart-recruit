# DeepSeek Connectivity Troubleshooting

Use this when:

- `/sys/application/generateCopilot` returns `code=500`
- `/sys/interview/evaluate` returns `code=500`
- Error message contains `DeepSeek request failed after 3 attempts` or `ConnectException`

## 1) Check AI endpoint from local shell

```powershell
powershell -ExecutionPolicy Bypass -File scripts/ai-health-check.ps1
```

Expected:

- `ok=true`
- `hasChoices=true`

If this fails, fix network/key/url first.

## 2) Check Java runtime connectivity separately

```powershell
powershell -ExecutionPolicy Bypass -File scripts/java-deepseek-connectivity.ps1
```

If shell check passes but Java check fails, the issue is Java outbound connectivity in current environment,
not application business logic.

## 3) Distinguish core-chain vs AI-chain

Run core business smoke (does not depend on DeepSeek):

```powershell
powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1
```

Run full smoke (includes AI chain):

```powershell
powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1
```

## 4) Known local behavior in current environment

- PowerShell (`Invoke-RestMethod`) can sometimes reach DeepSeek successfully.
- Java HTTP path may still hit intermittent connect timeout to DeepSeek.
- Code already includes retry/backoff in `AIResumeUtil`.

## 5) Operational recommendation

- Use `smoke-test-core.ps1` as baseline for local regression checks.
- Use full smoke only when AI connectivity is currently healthy.
- Keep this difference explicit in test records to avoid false regression alarms.
