param(
    [string]$FrontendUrl = "",
    [string]$BackendBaseUrl = "http://localhost:8080",
    [int]$TimeoutSec = 10
)

$ErrorActionPreference = "Stop"

function Invoke-JsonScript {
    param(
        [string]$ScriptPath,
        [hashtable]$Arguments
    )

    if (-not (Test-Path $ScriptPath)) {
        throw "Required script is missing: $ScriptPath"
    }

    $resolvedPath = (Resolve-Path $ScriptPath).Path
    $previousErrorActionPreference = $ErrorActionPreference
    try {
        $ErrorActionPreference = "Continue"
        $raw = if ($Arguments.ContainsKey("BaseUrl")) {
            powershell -ExecutionPolicy Bypass -File $resolvedPath -BaseUrl $Arguments.BaseUrl 2>$null
        } else {
            powershell -ExecutionPolicy Bypass -File $resolvedPath 2>$null
        }
    } finally {
        $ErrorActionPreference = $previousErrorActionPreference
    }
    if ([string]::IsNullOrWhiteSpace($raw)) {
        throw "Script returned empty output: $ScriptPath"
    }
    return $raw | ConvertFrom-Json
}

function Test-FrontendUrl {
    param(
        [string]$Url,
        [int]$Timeout
    )

    $probe = [ordered]@{
        url = $Url
        reachable = $false
        statusCode = $null
        contentType = $null
        looksLikeHtml = $false
        errorMessage = $null
    }

    if ([string]::IsNullOrWhiteSpace($Url)) {
        $probe.errorMessage = "FrontendUrl was not provided."
        return [pscustomobject]$probe
    }

    try {
        $response = Invoke-WebRequest -UseBasicParsing -Uri $Url -TimeoutSec $Timeout
        $content = [string]$response.Content
        $probe.reachable = $true
        $probe.statusCode = [int]$response.StatusCode
        $probe.contentType = [string]$response.Headers["Content-Type"]
        $probe.looksLikeHtml = $content -match "(?i)<!doctype html|<html|<div\s+id="
    } catch {
        $probe.errorMessage = if ($_.Exception -and $_.Exception.Message) {
            $_.Exception.Message
        } else {
            "Unknown frontend probe error"
        }
    }

    return [pscustomobject]$probe
}

$guard = Invoke-JsonScript -ScriptPath (Join-Path $PSScriptRoot "backend-process-guard-smoke.ps1") -Arguments @{ BaseUrl = $BackendBaseUrl }
$quickApply = Invoke-JsonScript -ScriptPath (Join-Path $PSScriptRoot "quick-apply-duplicate-smoke.ps1") -Arguments @{ BaseUrl = $BackendBaseUrl }
$frontendProbe = Test-FrontendUrl -Url $FrontendUrl -Timeout $TimeoutSec

$backendReady = ($guard.ok -eq $true -and $guard.ready -eq $true)
$candidateApplyEvidenceReady = (
    $quickApply.ok -eq $true -and
    $quickApply.firstApplyCode -eq 200 -and
    $quickApply.duplicateApplyCode -eq 409 -and
    $quickApply.createdInMyList -eq $true
)
$browserTargetReady = ($frontendProbe.reachable -eq $true -and $frontendProbe.looksLikeHtml -eq $true)
$canRunBrowserSteps = ($backendReady -and $candidateApplyEvidenceReady -and $browserTargetReady)

$blocker = $null
if (-not $browserTargetReady) {
    $blocker = if ([string]::IsNullOrWhiteSpace($FrontendUrl)) {
        "FrontendUrl is required before browser-side login/apply validation."
    } elseif ($frontendProbe.reachable -ne $true) {
        "FrontendUrl is not reachable."
    } else {
        "FrontendUrl is reachable but does not look like an HTML frontend."
    }
}

[pscustomobject]@{
    ok = $true
    status = if ($canRunBrowserSteps) { "ready" } else { "blocked" }
    backendBaseUrl = $BackendBaseUrl
    frontendUrl = if ([string]::IsNullOrWhiteSpace($FrontendUrl)) { $null } else { $FrontendUrl }
    backendReady = $backendReady
    candidateApplyEvidenceReady = $candidateApplyEvidenceReady
    browserTargetReady = $browserTargetReady
    canRunBrowserSteps = $canRunBrowserSteps
    blocker = $blocker
    frontendProbe = $frontendProbe
    backendGuard = [pscustomobject]@{
        ok = $guard.ok
        ready = $guard.ready
        isCurrentWorkspace = $guard.isCurrentWorkspace
        port = $guard.port
    }
    candidateApplyEvidence = [pscustomobject]@{
        firstApplyCode = $quickApply.firstApplyCode
        applicationId = $quickApply.applicationId
        duplicateApplyCode = $quickApply.duplicateApplyCode
        createdInMyList = $quickApply.createdInMyList
    }
    nextAction = if ($canRunBrowserSteps) {
        "Open frontendUrl and execute login/session plus candidate apply browser checks."
    } else {
        "Start or provide the smart-recruit frontend URL, then rerun this preflight with -FrontendUrl."
    }
} | ConvertTo-Json -Depth 10
