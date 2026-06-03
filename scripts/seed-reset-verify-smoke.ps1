param(
    [string]$DbUser = "root",
    [string]$DbPassword = "0107",
    [string]$DbName = "smart_recruit",
    [int]$ApplySeed = 1
)

$ErrorActionPreference = "Stop"

$scriptPath = "scripts/seed-reset-verify.ps1"
if (-not (Test-Path $scriptPath)) {
    throw "Seed reset verification script is missing: $scriptPath"
}

$raw = powershell -ExecutionPolicy Bypass -File $scriptPath `
    -DbUser $DbUser `
    -DbPassword $DbPassword `
    -DbName $DbName `
    -ApplySeed $ApplySeed

if ([string]::IsNullOrWhiteSpace($raw)) {
    throw "Seed reset verification script returned empty output."
}

$result = $raw | ConvertFrom-Json
if ($result.ok -ne $true) {
    throw "Expected seed reset verification ok=true, got ok=$($result.ok)."
}
if ($result.requiredAccountsPresent -ne $true) {
    throw "Required seed accounts are missing."
}
if ($result.coreTablesReady -ne $true) {
    throw "Core seed tables are not ready."
}

[pscustomobject]@{
    ok = $true
    applySeed = $result.applySeed
    requiredAccountsPresent = $result.requiredAccountsPresent
    coreTablesReady = $result.coreTablesReady
    checkedTables = $result.tableCounts.Count
} | ConvertTo-Json -Depth 10

