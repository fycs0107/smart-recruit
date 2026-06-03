param(
    [int]$ExpectedEndpointCount = 93
)

$ErrorActionPreference = "Stop"

$scriptPath = "scripts/contract-snapshot-review.ps1"
if (-not (Test-Path $scriptPath)) {
    throw "Contract snapshot review script is missing: $scriptPath"
}

$raw = powershell -ExecutionPolicy Bypass -File $scriptPath -ExpectedEndpointCount $ExpectedEndpointCount
if ([string]::IsNullOrWhiteSpace($raw)) {
    throw "Contract snapshot review script returned empty output."
}

$result = $raw | ConvertFrom-Json
if ($result.ok -ne $true) {
    throw "Expected contract snapshot review ok=true, got ok=$($result.ok)."
}
if ($result.endpointCount -ne $ExpectedEndpointCount) {
    throw "Expected endpointCount=$ExpectedEndpointCount, got endpointCount=$($result.endpointCount)."
}
if ($result.duplicateCount -ne 0) {
    throw "Expected duplicateCount=0, got duplicateCount=$($result.duplicateCount)."
}
if ($result.roleCounts.HR_OR_ADMIN -lt 1) {
    throw "Expected HR_OR_ADMIN role count to be present."
}
if ($result.rolePolicyCount -ne 6) {
    throw "Expected rolePolicyCount=6, got rolePolicyCount=$($result.rolePolicyCount)."
}
if ($result.endpoint.actualCount -ne $ExpectedEndpointCount) {
    throw "Expected endpoint.actualCount=$ExpectedEndpointCount, got endpoint.actualCount=$($result.endpoint.actualCount)."
}
if ($result.endpoint.delta -ne 0) {
    throw "Expected endpoint.delta=0, got endpoint.delta=$($result.endpoint.delta)."
}
if ($result.duplicate.count -ne 0) {
    throw "Expected duplicate.count=0, got duplicate.count=$($result.duplicate.count)."
}
if ($result.missingRole.count -ne 0) {
    throw "Expected missingRole.count=0, got missingRole.count=$($result.missingRole.count)."
}

[pscustomobject]@{
    ok = $true
    endpointCount = $result.endpointCount
    endpointDelta = $result.endpointDelta
    duplicateCount = $result.duplicateCount
    rolePolicyCount = $result.rolePolicyCount
} | ConvertTo-Json -Depth 10
