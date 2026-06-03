param(
    [int]$Port = 8080,
    [string]$WorkspacePath = (Get-Location).Path,
    [string]$BaseUrl = "http://localhost:8080"
)

$ErrorActionPreference = "Stop"

$guardPath = "scripts/backend-process-guard.ps1"
if (-not (Test-Path $guardPath)) {
    throw "Backend process guard script is missing: $guardPath"
}

$raw = powershell -ExecutionPolicy Bypass -File $guardPath `
    -Port $Port `
    -WorkspacePath $WorkspacePath `
    -BaseUrl $BaseUrl `
    -Restart 0 `
    -WaitReady 1

if ([string]::IsNullOrWhiteSpace($raw)) {
    throw "Backend process guard returned empty output."
}

$result = $raw | ConvertFrom-Json
if ($result.port -ne $Port) {
    throw "Expected port=$Port but got port=$($result.port)."
}
if ($result.isCurrentWorkspace -ne $true) {
    throw "Expected port $Port to be served by current workspace, but got isCurrentWorkspace=$($result.isCurrentWorkspace)."
}
if ($result.ready -ne $true) {
    throw "Expected backend readiness probe to pass, but got ready=$($result.ready)."
}
if ($result.ok -ne $true) {
    throw "Expected backend process guard ok=true, but got ok=$($result.ok), recommendation=$($result.recommendation)."
}

[pscustomobject]@{
    ok = $true
    port = $result.port
    processId = $result.processId
    isCurrentWorkspace = $result.isCurrentWorkspace
    ready = $result.ready
    action = $result.action
} | ConvertTo-Json -Depth 10

