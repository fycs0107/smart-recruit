param(
    [string]$WorkspaceRoot = "",
    [string[]]$CandidateUrls = @(
        "http://localhost:3000",
        "http://localhost:5173",
        "http://localhost:8080"
    )
)

$ErrorActionPreference = "Stop"

$scriptPath = Join-Path $PSScriptRoot "frontend-browser-target-discovery.ps1"
$result = & $scriptPath -WorkspaceRoot $WorkspaceRoot -CandidateUrls $CandidateUrls | ConvertFrom-Json

if ($result.ok -ne $true) {
    throw "Expected discovery ok=true."
}
if ([string]::IsNullOrWhiteSpace($result.workspaceRoot)) {
    throw "Expected workspaceRoot to be populated."
}
if ($result.candidateUrlCount -lt 1) {
    throw "Expected at least one candidate URL to be probed."
}
if ($null -eq $result.hasBrowserTarget) {
    throw "Expected hasBrowserTarget boolean to be present."
}
if ($null -eq $result.probes -or $result.probes.Count -lt 1) {
    throw "Expected at least one probe result."
}

[pscustomobject]@{
    ok = $true
    workspaceRoot = $result.workspaceRoot
    frontendMarkerCount = $result.frontendMarkerCount
    candidateUrlCount = $result.candidateUrlCount
    hasBrowserTarget = $result.hasBrowserTarget
    browserReadyUrl = $result.browserReadyUrl
    backendJsonOnly = $result.backendJsonOnly
    nextAction = $result.nextAction
} | ConvertTo-Json -Depth 10
