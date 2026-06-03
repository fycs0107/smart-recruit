# Local Validation Runbook

Use this sequence for reliable local validation when external AI may fluctuate.

## 0) Environment

1. Java 17

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-17'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
```

2. Redis running on `localhost:6379`
3. Spring Boot app running on `localhost:8080`

## 1) Compile Gate

```powershell
cmd /c mvnw.cmd -q -DskipTests compile
```

Pass required before API checks.

## 2) Core Business Smoke (no external AI dependency)

```powershell
powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1
```

Expected: all response `code=200`.

## 3) AI Connectivity Checks

1. Shell-level AI availability:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/ai-health-check.ps1
```

2. Java runtime AI availability:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/java-deepseek-connectivity.ps1
```

Interpretation:

- Shell pass + Java fail: Java outbound connectivity issue in local runtime.
- Both fail: upstream/network/key/url issue.

## 4) Full Smoke (includes AI chain)

```powershell
powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1
```

Expected when AI is available:

- `copilotCode=200`
- `evaluationCode=200`

Expected when AI unavailable:

- `copilotCode=503`
- `evaluationCode=503`

## 5) Dashboard Analytics Checks

```text
GET /sys/dashboard/interviewStats
GET /sys/dashboard/jobFunnel?limit=5
GET /sys/dashboard/conversionMetrics
GET /sys/dashboard/interviewerLeaderboard?limit=5
GET /sys/dashboard/interviewerScoreDispersion?limit=5
GET /sys/dashboard/jobOfferConversionRanking?limit=5
GET /sys/dashboard/offerQualitySummary
GET /sys/dashboard/applicationAgingBuckets
```

All above should return `code=200` independently from AI availability.
