param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$DbUser = "root",
    [string]$DbPassword = "0107",
    [string]$DbName = "smart_recruit",
    [int]$ResetSeed = 1,
    [string]$JavaHome = "C:\Program Files\Java\jdk-17"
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

if (-not [string]::IsNullOrWhiteSpace($JavaHome)) {
    $env:JAVA_HOME = $JavaHome
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
}

cmd /c "mvnw.cmd -q -DskipTests compile"
if ($LASTEXITCODE -ne 0) {
    throw "Compile failed with exit code $LASTEXITCODE."
}
$results += [pscustomobject]@{
    name = "Compile"
    ok = $true
    snapshot = @{ command = "mvnw.cmd -q -DskipTests compile" }
}

$matrix = Invoke-JsonScript -Name "Generate API Contract Matrix" -File "scripts/generate-api-contract-matrix.ps1" -ArgsList @()
$summary = Invoke-JsonScript -Name "Generate API Contract Summary" -File "scripts/generate-api-contract-summary.ps1" -ArgsList @()
$matrixSmoke = Invoke-JsonScript -Name "API Contract Matrix Smoke" -File "scripts/api-contract-matrix-smoke.ps1" -ArgsList @("-Regenerate", "0")
$results += [pscustomobject]@{
    name = "Contract Refresh"
    ok = $true
    snapshot = @{
        matrixEndpointCount = $matrix.endpointCount
        summaryEndpointCount = $summary.endpointCount
        contractSmokeEndpointCount = $matrixSmoke.endpointCount
        duplicateCount = $matrixSmoke.duplicateCount
    }
}

$regressionArgs = @(
    "-BaseUrl", $BaseUrl,
    "-DbUser", $DbUser,
    "-DbPassword", $DbPassword,
    "-DbName", $DbName,
    "-ResetSeed", "$ResetSeed"
)
$regression = Invoke-JsonScript -Name "Full Regression With Contract" -File "scripts/full-regression-with-contract-smoke.ps1" -ArgsList $regressionArgs
$results += [pscustomobject]@{
    name = "Full Regression With Contract"
    ok = $true
    snapshot = $regression
}

$finishedAt = Get-Date
[pscustomobject]@{
    total = $results.Count
    passed = ($results | Where-Object { $_.ok }).Count
    startedAt = $startedAt.ToString("yyyy-MM-dd HH:mm:ss")
    finishedAt = $finishedAt.ToString("yyyy-MM-dd HH:mm:ss")
    durationSeconds = [int](New-TimeSpan -Start $startedAt -End $finishedAt).TotalSeconds
    results = $results
} | ConvertTo-Json -Depth 30
