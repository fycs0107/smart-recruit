param(
    [string]$WorkspaceRoot = "",
    [string[]]$CandidateUrls = @(
        "http://localhost:3000",
        "http://localhost:5173",
        "http://localhost:8080"
    ),
    [int]$TimeoutSec = 5
)

$ErrorActionPreference = "Stop"

if ([string]::IsNullOrWhiteSpace($WorkspaceRoot)) {
    $WorkspaceRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
}

function Find-FrontendMarkers {
    param([string]$Root)

    $patterns = @("package.json", "vite.config.js", "vite.config.ts", "index.html")
    $markers = @()
    foreach ($pattern in $patterns) {
        $found = Get-ChildItem -Path $Root -Recurse -Filter $pattern -ErrorAction SilentlyContinue |
            Where-Object { $_.FullName -notmatch "\\node_modules\\" } |
            Select-Object -ExpandProperty FullName
        foreach ($item in $found) {
            $markers += $item
        }
    }
    return @($markers | Sort-Object -Unique)
}

function Test-Url {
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
        looksLikeBackendJson = $false
        errorMessage = $null
    }

    try {
        $response = Invoke-WebRequest -UseBasicParsing -Uri $Url -TimeoutSec $Timeout
        $content = [string]$response.Content
        $probe.reachable = $true
        $probe.statusCode = [int]$response.StatusCode
        $probe.contentType = [string]$response.Headers["Content-Type"]
        $probe.looksLikeHtml = $content -match "(?i)<!doctype html|<html|<div\s+id="
        $probe.looksLikeBackendJson = $content -match '^\s*\{\s*"code"\s*:'
    } catch {
        $probe.errorMessage = if ($_.Exception -and $_.Exception.Message) {
            $_.Exception.Message
        } else {
            "Unknown probe error"
        }
    }

    return [pscustomobject]$probe
}

$markers = @(Find-FrontendMarkers -Root $WorkspaceRoot)
$probes = @()
foreach ($url in $CandidateUrls) {
    $probes += Test-Url -Url $url -Timeout $TimeoutSec
}

$browserTargets = @($probes | Where-Object { $_.reachable -and $_.looksLikeHtml })
$backendJsonTargets = @($probes | Where-Object { $_.reachable -and $_.looksLikeBackendJson })

[pscustomobject]@{
    ok = $true
    workspaceRoot = $WorkspaceRoot
    frontendMarkerCount = $markers.Count
    frontendMarkers = @($markers)
    candidateUrlCount = $CandidateUrls.Count
    hasBrowserTarget = $browserTargets.Count -gt 0
    browserReadyUrl = if ($browserTargets.Count -gt 0) { $browserTargets[0].url } else { $null }
    backendJsonOnly = ($browserTargets.Count -eq 0 -and $backendJsonTargets.Count -gt 0)
    probes = $probes
    nextAction = if ($browserTargets.Count -gt 0) {
        "Open browserReadyUrl and run frontend joint-test checklist."
    } else {
        "Provide or start the smart-recruit frontend URL before browser-side UI validation."
    }
} | ConvertTo-Json -Depth 10
