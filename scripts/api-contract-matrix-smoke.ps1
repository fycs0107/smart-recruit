param(
    [string]$ControllerDir = "src/main/java/com/fycs/smartrecruit/controller",
    [string]$SnapshotPath = "API_CONTRACT_SNAPSHOT.json",
    [int]$Regenerate = 1
)

$ErrorActionPreference = "Stop"

if ($Regenerate -eq 1) {
    powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-matrix.ps1 `
        -ControllerDir $ControllerDir `
        -OutputPath $SnapshotPath | Out-Null
}

if (-not (Test-Path $SnapshotPath)) {
    throw "Snapshot not found: $SnapshotPath"
}

$snapshot = Get-Content -Path $SnapshotPath -Raw | ConvertFrom-Json
$mappingRegex = [regex]::new('(?m)^\s*@(Get|Post|Put|Delete|Patch)Mapping\s*\((?<args>[^)]*)\)')
$sourceMappingCount = 0
foreach ($file in Get-ChildItem -Path $ControllerDir -Filter "*.java") {
    $raw = Get-Content -Path $file.FullName -Raw
    $sourceMappingCount += $mappingRegex.Matches($raw).Count
}

if ($snapshot.endpointCount -ne $sourceMappingCount) {
    throw "Endpoint count mismatch: snapshot=$($snapshot.endpointCount), source=$sourceMappingCount"
}
if ($snapshot.endpoints.Count -ne $snapshot.endpointCount) {
    throw "Endpoint array count mismatch: endpointCount=$($snapshot.endpointCount), actual=$($snapshot.endpoints.Count)"
}

$unknownMethods = @($snapshot.endpoints | Where-Object { [string]::IsNullOrWhiteSpace($_.methodName) -or $_.methodName -eq "unknown" })
if ($unknownMethods.Count -gt 0) {
    throw "Unknown method names found in snapshot: $($unknownMethods.Count)"
}

$duplicates = @($snapshot.endpoints | Group-Object { "$($_.httpMethod) $($_.path)" } | Where-Object { $_.Count -gt 1 })
if ($duplicates.Count -gt 0) {
    throw "Duplicate endpoint contracts found: $($duplicates | ForEach-Object { $_.Name } | Join-String -Separator ', ')"
}

$missingRole = @($snapshot.endpoints | Where-Object { [string]::IsNullOrWhiteSpace($_.rolePolicy) })
if ($missingRole.Count -gt 0) {
    throw "Endpoints missing rolePolicy: $($missingRole.Count)"
}

$roleCounts = @{}
foreach ($group in ($snapshot.endpoints | Group-Object rolePolicy)) {
    $roleCounts[$group.Name] = $group.Count
}

[pscustomobject]@{
    endpointCount = $snapshot.endpointCount
    sourceMappingCount = $sourceMappingCount
    duplicateCount = $duplicates.Count
    unknownMethodCount = $unknownMethods.Count
    missingRoleCount = $missingRole.Count
    roleCounts = $roleCounts
} | ConvertTo-Json -Depth 10
