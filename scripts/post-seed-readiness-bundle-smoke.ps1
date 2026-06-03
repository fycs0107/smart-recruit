param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$DbUser = "root",
    [string]$DbPassword = "0107",
    [string]$DbName = "smart_recruit",
    [int]$ApplySeed = 1
)

$ErrorActionPreference = "Stop"

$bundlePath = "scripts/post-seed-readiness-bundle.ps1"
if (-not (Test-Path $bundlePath)) {
    throw "Post-seed readiness bundle script is missing: $bundlePath"
}

$raw = powershell -ExecutionPolicy Bypass -File $bundlePath `
    -BaseUrl $BaseUrl `
    -DbUser $DbUser `
    -DbPassword $DbPassword `
    -DbName $DbName `
    -ApplySeed $ApplySeed

if ([string]::IsNullOrWhiteSpace($raw)) {
    throw "Post-seed readiness bundle returned empty output."
}

$result = $raw | ConvertFrom-Json
if ($result.total -lt 4) {
    throw "Expected at least 4 readiness checks, got total=$($result.total)."
}
if ($result.passed -ne $result.total) {
    throw "Expected all readiness checks to pass, got passed=$($result.passed), total=$($result.total)."
}
if ($result.seedReady -ne $true -or $result.backendReady -ne $true -or $result.contractReady -ne $true -or $result.healthReady -ne $true) {
    throw "Expected seed/backend/contract/health readiness flags to be true."
}

[pscustomobject]@{
    ok = $true
    total = $result.total
    passed = $result.passed
    seedReady = $result.seedReady
    backendReady = $result.backendReady
    contractReady = $result.contractReady
    healthReady = $result.healthReady
} | ConvertTo-Json -Depth 10

