param(
    [string]$FrontendUrl = "",
    [string]$BackendBaseUrl = "http://localhost:8080"
)

$ErrorActionPreference = "Stop"

$scriptPath = Join-Path $PSScriptRoot "frontend-browser-session-preflight.ps1"
$result = & $scriptPath -FrontendUrl $FrontendUrl -BackendBaseUrl $BackendBaseUrl | ConvertFrom-Json

if ($result.ok -ne $true) {
    throw "Expected preflight ok=true."
}
if ($result.backendReady -ne $true) {
    throw "Expected backendReady=true."
}
if ($result.candidateApplyEvidenceReady -ne $true) {
    throw "Expected candidateApplyEvidenceReady=true."
}
if ($result.candidateApplyEvidence.duplicateApplyCode -ne 409) {
    throw "Expected duplicateApplyCode=409."
}
if ([string]::IsNullOrWhiteSpace($FrontendUrl)) {
    if ($result.status -ne "blocked") {
        throw "Expected blocked status when FrontendUrl is empty."
    }
    if ($result.canRunBrowserSteps -ne $false) {
        throw "Expected canRunBrowserSteps=false when FrontendUrl is empty."
    }
    if ([string]::IsNullOrWhiteSpace($result.blocker)) {
        throw "Expected blocker message when FrontendUrl is empty."
    }
}

[pscustomobject]@{
    ok = $true
    status = $result.status
    backendReady = $result.backendReady
    candidateApplyEvidenceReady = $result.candidateApplyEvidenceReady
    duplicateApplyCode = $result.candidateApplyEvidence.duplicateApplyCode
    browserTargetReady = $result.browserTargetReady
    canRunBrowserSteps = $result.canRunBrowserSteps
    blocker = $result.blocker
    nextAction = $result.nextAction
} | ConvertTo-Json -Depth 10
