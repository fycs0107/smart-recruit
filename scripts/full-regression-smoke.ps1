param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$DbUser = "root",
    [string]$DbPassword = "0107",
    [string]$DbName = "smart_recruit",
    [int]$ResetSeed = 1
)

$ErrorActionPreference = "Stop"

if ($ResetSeed -eq 1) {
    cmd /c "mysql -u$DbUser -p$DbPassword $DbName < sql\\seed_full_test_data.sql" | Out-Null
}

function Run-Smoke {
    param(
        [string]$Name,
        [string]$File
    )
    $json = powershell -ExecutionPolicy Bypass -File $File -BaseUrl $BaseUrl
    if ([string]::IsNullOrWhiteSpace($json)) {
        throw "$Name returned empty result."
    }
    $obj = $json | ConvertFrom-Json
    [pscustomobject]@{
        name = $Name
        ok = $true
        snapshot = $obj
    }
}

$results = @()
$results += Run-Smoke -Name "HC Approval" -File "scripts/hc-approval-smoke.ps1"
$results += Run-Smoke -Name "Onboarding" -File "scripts/onboarding-smoke.ps1"
$results += Run-Smoke -Name "Interview Reminder" -File "scripts/interview-reminder-smoke.ps1"
$results += Run-Smoke -Name "Interview Schedule" -File "scripts/interview-schedule-smoke.ps1"
$results += Run-Smoke -Name "Core Flow" -File "scripts/smoke-test-core.ps1"
$results += Run-Smoke -Name "Offer Flow" -File "scripts/offer-flow-smoke.ps1"
$results += Run-Smoke -Name "Talent Pool" -File "scripts/talent-pool-smoke.ps1"

[pscustomobject]@{
    total = $results.Count
    passed = ($results | Where-Object { $_.ok }).Count
    results = $results
} | ConvertTo-Json -Depth 20
