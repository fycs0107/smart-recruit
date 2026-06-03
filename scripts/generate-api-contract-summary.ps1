param(
    [string]$SnapshotPath = "API_CONTRACT_SNAPSHOT.json",
    [string]$OutputPath = "API_CONTRACT_SUMMARY.md"
)

$ErrorActionPreference = "Stop"

function Escape-Md {
    param([object]$Value)
    if ($null -eq $Value) { return "" }
    return ("" + $Value).Replace("|", "\|").Replace("`r", "").Replace("`n", " ")
}

function Format-ParamList {
    param([object[]]$Items)
    if ($null -eq $Items -or $Items.Count -eq 0) {
        return "-"
    }
    $parts = @()
    foreach ($item in $Items) {
        $required = if ($item.required) { "" } else { "?" }
        $declared = if ([string]::IsNullOrWhiteSpace($item.declaredName)) { $item.name } else { $item.declaredName }
        $parts += "$(Escape-Md $declared)${required}:$(Escape-Md $item.type)"
    }
    return ($parts -join ", ")
}

if (-not (Test-Path $SnapshotPath)) {
    throw "Snapshot not found: $SnapshotPath"
}

$snapshot = Get-Content -Path $SnapshotPath -Raw | ConvertFrom-Json
$lines = New-Object System.Collections.Generic.List[string]

$lines.Add("# API Contract Summary")
$lines.Add("")
$lines.Add("Source snapshot: " + $SnapshotPath)
$lines.Add("")
$lines.Add("## Overview")
$lines.Add("")
$lines.Add("| Metric | Value |")
$lines.Add("| --- | ---: |")
$lines.Add("| Snapshot version | $($snapshot.snapshotVersion) |")
$lines.Add("| Endpoint count | $($snapshot.endpointCount) |")
$lines.Add("| Controller count | $(($snapshot.endpoints | Group-Object controller).Count) |")
$lines.Add("| Public path count | $($snapshot.publicPaths.Count) |")
$lines.Add("")

$lines.Add("## Role Distribution")
$lines.Add("")
$lines.Add("| Role policy | Endpoint count |")
$lines.Add("| --- | ---: |")
foreach ($group in ($snapshot.endpoints | Group-Object rolePolicy | Sort-Object Name)) {
    $lines.Add("| $(Escape-Md $group.Name) | $($group.Count) |")
}
$lines.Add("")

$lines.Add("## Controller Distribution")
$lines.Add("")
$lines.Add("| Controller | Endpoint count |")
$lines.Add("| --- | ---: |")
foreach ($group in ($snapshot.endpoints | Group-Object controller | Sort-Object Name)) {
    $lines.Add("| $(Escape-Md $group.Name) | $($group.Count) |")
}
$lines.Add("")

$lines.Add("## Endpoint Matrix")
$lines.Add("")
foreach ($controllerGroup in ($snapshot.endpoints | Sort-Object controller, path, httpMethod | Group-Object controller)) {
    $lines.Add("### $(Escape-Md $controllerGroup.Name)")
    $lines.Add("")
    $lines.Add("| Method | Path | Role | Codes | Path vars | Query params | Body | Source |")
    $lines.Add("| --- | --- | --- | --- | --- | --- | --- | --- |")
    foreach ($ep in ($controllerGroup.Group | Sort-Object path, httpMethod)) {
        $pathVars = Format-ParamList @($ep.pathVariables)
        $queryParams = Format-ParamList @($ep.requestParams)
        $bodies = Format-ParamList @($ep.requestBodies)
        $codes = if ($ep.possibleCodes.Count -eq 0) { "-" } else { ($ep.possibleCodes -join ",") }
        $source = "$(Escape-Md $ep.sourceFile):$($ep.sourceLine)"
        $lines.Add("| $($ep.httpMethod) | $(Escape-Md $ep.path) | $(Escape-Md $ep.rolePolicy) | $codes | $pathVars | $queryParams | $bodies | $source |")
    }
    $lines.Add("")
}

$lines.Add("## Refresh Commands")
$lines.Add("")
$lines.Add('```powershell')
$lines.Add("powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-matrix.ps1")
$lines.Add("powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-summary.ps1")
$lines.Add("powershell -ExecutionPolicy Bypass -File scripts/api-contract-matrix-smoke.ps1")
$lines.Add('```')

$lines | Set-Content -Path $OutputPath -Encoding UTF8
[pscustomobject]@{
    outputPath = $OutputPath
    endpointCount = $snapshot.endpointCount
    controllerCount = ($snapshot.endpoints | Group-Object controller).Count
    rolePolicyCount = ($snapshot.endpoints | Group-Object rolePolicy).Count
} | ConvertTo-Json -Depth 5
