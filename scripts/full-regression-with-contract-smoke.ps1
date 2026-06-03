param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$DbUser = "root",
    [string]$DbPassword = "0107",
    [string]$DbName = "smart_recruit",
    [int]$ResetSeed = 1,
    [int]$IncludeNegativeContract = 0,
    [int]$ExpectDeepSeek503 = 0
)

$ErrorActionPreference = "Stop"

function Invoke-SmokeJson {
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

$businessArgs = @(
    "-BaseUrl", $BaseUrl,
    "-DbUser", $DbUser,
    "-DbPassword", $DbPassword,
    "-DbName", $DbName,
    "-ResetSeed", "$ResetSeed"
)
$business = Invoke-SmokeJson -Name "Business Full Regression" -File "scripts/full-regression-smoke.ps1" -ArgsList $businessArgs
$businessOk = $business.passed -eq $business.total
if (-not $businessOk) {
    throw "Business full regression failed: passed=$($business.passed), total=$($business.total)"
}

$contract = Invoke-SmokeJson -Name "API Contract Matrix" -File "scripts/api-contract-matrix-smoke.ps1" -ArgsList @()

$results = @(
    [pscustomobject]@{
        name = "Business Full Regression"
        ok = $true
        snapshot = $business
    },
    [pscustomobject]@{
        name = "API Contract Matrix"
        ok = $true
        snapshot = $contract
    }
)

if ($IncludeNegativeContract -eq 1) {
    $negativeArgs = @(
        "-BaseUrl", $BaseUrl,
        "-ExpectDeepSeek503", "$ExpectDeepSeek503"
    )
    $negative = Invoke-SmokeJson -Name "Contract Negative Cases" -File "scripts/contract-negative-smoke.ps1" -ArgsList $negativeArgs
    $results += [pscustomobject]@{
        name = "Contract Negative Cases"
        ok = $true
        snapshot = $negative
    }
}

[pscustomobject]@{
    total = $results.Count
    passed = ($results | Where-Object { $_.ok }).Count
    businessModuleTotal = $business.total
    businessModulePassed = $business.passed
    contractEndpointCount = $contract.endpointCount
    includeNegativeContract = $IncludeNegativeContract
    results = $results
} | ConvertTo-Json -Depth 30
