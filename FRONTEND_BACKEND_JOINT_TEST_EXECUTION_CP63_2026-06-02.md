# Frontend/Backend Joint-Test Execution CP-63 (2026-06-02)

## Scope

- Steps covered: 9-12 from `FRONTEND_JOINT_TEST_RUN_ORDER.md`
- Areas:
  9. Onboarding
  10. Talent Pool
  11. HC Approval
  12. Contract Negative Cases

## Baseline

```powershell
powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1
```

Result:

- `ok=true`
- `total=4`
- `passed=4`
- `seedReady=true`
- `backendReady=true`
- `contractReady=true`
- `healthReady=true`

## Evidence Results

| Step | Area | Command | Result | Key Signal |
| --- | --- | --- | --- | --- |
| 9 | Onboarding | `scripts/onboarding-smoke.ps1` | passed | `onboardingId=1`, `detailStatus=VERIFIED`, `myListCode=200` |
| 10 | Talent Pool | `scripts/talent-pool-smoke.ps1` | passed | `blacklistStatus=BLACKLISTED`, `removeStatus=RESERVE`, `detailBlacklistFlag=0` |
| 11 | HC Approval | `scripts/hc-approval-smoke.ps1` | passed | `requestId=101`, `approve2Status=APPROVED`, `detailStatus=APPROVED` |
| 12 | Contract Negative Cases | `scripts/contract-negative-smoke.ps1` | passed | `400/403/404/409` held, `copilotCode=200` |

## Notes For Frontend

- No backend mismatch was found in steps 9-12 evidence commands.
- The current DeepSeek-dependent copilot negative check returned `200`, which is allowed by the default non-strict mode.
