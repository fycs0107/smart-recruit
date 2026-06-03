param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$Username = "admin",
    [string]$Password = "123456"
)

$ErrorActionPreference = "Stop"

$login = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/user/login" -ContentType "application/json" -Body (@{
    username = $Username
    password = $Password
} | ConvertTo-Json)

if ($login.code -ne 200) {
    throw "Login failed: $($login.message)"
}

$headers = @{ Authorization = $login.data }

$summary = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/dashboard/summary" -Headers $headers
$interviewStats = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/dashboard/interviewStats" -Headers $headers
$jobFunnel = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/dashboard/jobFunnel?limit=5" -Headers $headers
$conversion = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/dashboard/conversionMetrics" -Headers $headers
$leaderboard = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/dashboard/interviewerLeaderboard?limit=5" -Headers $headers
$dispersion = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/dashboard/interviewerScoreDispersion?limit=5" -Headers $headers
$offerRanking = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/dashboard/jobOfferConversionRanking?limit=5" -Headers $headers
$offerSummary = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/dashboard/offerQualitySummary" -Headers $headers
$aging = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/dashboard/applicationAgingBuckets" -Headers $headers

[pscustomobject]@{
    summaryCode = $summary.code
    interviewStatsCode = $interviewStats.code
    jobFunnelCode = $jobFunnel.code
    conversionCode = $conversion.code
    leaderboardCode = $leaderboard.code
    dispersionCode = $dispersion.code
    offerRankingCode = $offerRanking.code
    offerSummaryCode = $offerSummary.code
    agingCode = $aging.code
    jobFunnelRows = $jobFunnel.data.rows.Count
    leaderboardRows = $leaderboard.data.rows.Count
    dispersionRows = $dispersion.data.rows.Count
    offerRankingRows = $offerRanking.data.rows.Count
    agingRows = $aging.data.rows.Count
} | ConvertTo-Json -Depth 6
