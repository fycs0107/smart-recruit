# API Stage 63

## Scope

- Complete CP-76: dashboard analytics refresh.

## Command

```powershell
powershell -ExecutionPolicy Bypass -File scripts/dashboard-smoke.ps1
```

## Result

- dashboard codes:
  - summary `200`
  - interview stats `200`
  - job funnel `200`
  - conversion `200`
  - leaderboard `200`
  - dispersion `200`
  - offer ranking `200`
  - offer summary `200`
  - aging `200`
- rows:
  - `jobFunnelRows=4`
  - `leaderboardRows=1`
  - `dispersionRows=1`
  - `offerRankingRows=4`
  - `agingRows=4`
