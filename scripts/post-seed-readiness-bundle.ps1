param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$DbUser = "root",
    [string]$DbPassword = "0107",
    [string]$DbName = "smart_recruit",
    [int]$ApplySeed = 1
)

$ErrorActionPreference = "Stop"
$startedAt = Get-Date

function Invoke-JsonScript {
    param(
        [string]$Name,
        [string]$File,
        [string[]]$ArgsList
    )
    $raw = powershell -ExecutionPolicy Bypass -File $File @ArgsList
    if ([string]::IsNullOrWhiteSpace($raw)) {
        throw "$Name returned empty result."
    }
    return $raw | ConvertFrom-Json
}

$results = @()

$seed = Invoke-JsonScript -Name "Seed Reset Verification" -File "scripts/seed-reset-verify-smoke.ps1" -ArgsList @(
    "-DbUser", $DbUser,
    "-DbPassword", $DbPassword,
    "-DbName", $DbName,
    "-ApplySeed", "$ApplySeed"
)
$seedReady = $seed.ok -eq $true
$results += [pscustomobject]@{
    name = "Seed Reset Verification"
    ok = $seedReady
    snapshot = $seed
}
if (-not $seedReady) {
    throw "Seed reset verification failed."
}

$guard = Invoke-JsonScript -Name "Backend Process Guard" -File "scripts/backend-process-guard-smoke.ps1" -ArgsList @(
    "-BaseUrl", $BaseUrl
)
$backendReady = $guard.ok -eq $true
$results += [pscustomobject]@{
    name = "Backend Process Guard"
    ok = $backendReady
    snapshot = $guard
}
if (-not $backendReady) {
    throw "Backend process guard failed."
}

$contract = Invoke-JsonScript -Name "Contract Negative Smoke" -File "scripts/contract-negative-smoke.ps1" -ArgsList @(
    "-BaseUrl", $BaseUrl
)
$contractReady = $contract.badRequestCode -eq 400 -and
        $contract.forbiddenCode -eq 403 -and
        $contract.notFoundCode -eq 404 -and
        $contract.conflictCode -eq 409
$results += [pscustomobject]@{
    name = "Contract Negative Smoke"
    ok = $contractReady
    snapshot = $contract
}
if (-not $contractReady) {
    throw "Contract negative smoke failed."
}

$health = Invoke-JsonScript -Name "Backend Health Bundle" -File "scripts/backend-health-bundle.ps1" -ArgsList @(
    "-BaseUrl", $BaseUrl,
    "-DbUser", $DbUser,
    "-DbPassword", $DbPassword,
    "-DbName", $DbName,
    "-ResetSeed", "0"
)
$healthReady = $health.passed -eq $health.total
$results += [pscustomobject]@{
    name = "Backend Health Bundle"
    ok = $healthReady
    snapshot = $health
}
if (-not $healthReady) {
    throw "Backend health bundle failed."
}

$finishedAt = Get-Date
[pscustomobject]@{
    total = $results.Count
    passed = ($results | Where-Object { $_.ok }).Count
    seedReady = $seedReady
    backendReady = $backendReady
    contractReady = $contractReady
    healthReady = $healthReady
    startedAt = $startedAt.ToString("yyyy-MM-dd HH:mm:ss")
    finishedAt = $finishedAt.ToString("yyyy-MM-dd HH:mm:ss")
    durationSeconds = [int](New-TimeSpan -Start $startedAt -End $finishedAt).TotalSeconds
    results = $results
} | ConvertTo-Json -Depth 40

