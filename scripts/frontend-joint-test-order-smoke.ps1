param(
    [string]$ChecklistScript = "scripts/frontend-joint-test-order.ps1"
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path $ChecklistScript)) {
    throw "Frontend joint-test order script is missing: $ChecklistScript"
}

$raw = powershell -ExecutionPolicy Bypass -File $ChecklistScript
if ([string]::IsNullOrWhiteSpace($raw)) {
    throw "Frontend joint-test order script returned empty output."
}

$result = $raw | ConvertFrom-Json
if ($result.total -lt 10) {
    throw "Expected at least 10 joint-test steps, got total=$($result.total)."
}
if ($result.steps[0].area -ne "Login and Session") {
    throw "Expected first step to be Login and Session, got area=$($result.steps[0].area)."
}

$allCommands = ($result.steps | ForEach-Object { $_.evidenceCommands }) -join "`n"
if ($allCommands -notmatch "backend-process-guard-smoke.ps1") {
    throw "Expected backend process guard smoke command in checklist."
}
if ($allCommands -notmatch "contract-negative-smoke.ps1") {
    throw "Expected contract negative smoke command in checklist."
}

[pscustomobject]@{
    ok = $true
    total = $result.total
    firstArea = $result.steps[0].area
    hasGuardCommand = $true
    hasContractNegativeCommand = $true
} | ConvertTo-Json -Depth 10

