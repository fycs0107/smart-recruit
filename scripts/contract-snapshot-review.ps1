param(
    [int]$ExpectedEndpointCount = 93,
    [string]$ControllerDir = "src/main/java/com/fycs/smartrecruit/controller",
    [string]$SnapshotPath = "API_CONTRACT_SNAPSHOT.json",
    [int]$Regenerate = 0
)

$ErrorActionPreference = "Stop"

if ($Regenerate -eq 1) {
    powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-matrix.ps1 `
        -ControllerDir $ControllerDir `
        -OutputPath $SnapshotPath | Out-Null
}

if (-not (Test-Path $SnapshotPath)) {
    throw "API contract snapshot not found: $SnapshotPath"
}
if (-not (Test-Path $ControllerDir)) {
    throw "Controller directory not found: $ControllerDir"
}

$snapshot = Get-Content -Raw $SnapshotPath | ConvertFrom-Json
$endpointItems = @($snapshot.endpoints)

$mappingRegex = [regex]::new('(?m)^\s*@(Get|Post|Put|Delete|Patch)Mapping\s*\((?<args>[^)]*)\)')
$sourceMappingCount = 0
foreach ($file in Get-ChildItem -Path $ControllerDir -Filter "*.java") {
    $raw = Get-Content -Path $file.FullName -Raw
    $sourceMappingCount += $mappingRegex.Matches($raw).Count
}

$duplicates = @(
    $endpointItems |
        Group-Object { "$($_.httpMethod) $($_.path)" } |
        Where-Object { $_.Count -gt 1 } |
        Sort-Object Name |
        ForEach-Object {
            $first = $_.Group | Select-Object -First 1
            [pscustomobject]@{
                key = $_.Name
                httpMethod = $first.httpMethod
                path = $first.path
                count = $_.Count
                endpoints = @(
                    $_.Group |
                        Sort-Object controller, methodName, sourceFile, sourceLine |
                        ForEach-Object {
                            [pscustomobject]@{
                                controller = $_.controller
                                methodName = $_.methodName
                                sourceFile = $_.sourceFile
                                sourceLine = $_.sourceLine
                                rolePolicy = $_.rolePolicy
                            }
                        }
                )
            }
        }
)

$missingRoleItems = @(
    $endpointItems |
        Where-Object { [string]::IsNullOrWhiteSpace($_.rolePolicy) } |
        Sort-Object path, httpMethod |
        ForEach-Object {
            [pscustomobject]@{
                httpMethod = $_.httpMethod
                path = $_.path
                controller = $_.controller
                methodName = $_.methodName
                sourceFile = $_.sourceFile
                sourceLine = $_.sourceLine
            }
        }
)

$unknownMethodItems = @(
    $endpointItems |
        Where-Object { [string]::IsNullOrWhiteSpace($_.methodName) -or $_.methodName -eq "unknown" } |
        Sort-Object path, httpMethod |
        ForEach-Object {
            [pscustomobject]@{
                httpMethod = $_.httpMethod
                path = $_.path
                controller = $_.controller
                methodName = $_.methodName
                sourceFile = $_.sourceFile
                sourceLine = $_.sourceLine
            }
        }
)

$controllerCounts = @()
$endpointItems |
    Group-Object controller |
    Sort-Object Name |
    ForEach-Object {
        $controllerCounts += [pscustomobject]@{
            controller = $_.Name
            endpointCount = $_.Count
        }
    }

$roleCounts = [ordered]@{}
$endpointItems |
    Where-Object { -not [string]::IsNullOrWhiteSpace($_.rolePolicy) } |
    Group-Object rolePolicy |
    Sort-Object Name |
    ForEach-Object {
        $roleCounts[$_.Name] = $_.Count
    }

$endpointCount = [int]$snapshot.endpointCount
$endpointArrayCount = $endpointItems.Count
$rolePolicyCount = $roleCounts.Count
$endpointDelta = $endpointCount - $ExpectedEndpointCount
$sourceMappingDelta = $sourceMappingCount - $endpointCount
$ok = $endpointDelta -eq 0 -and
        $endpointArrayCount -eq $endpointCount -and
        $duplicates.Count -eq 0 -and
        $missingRoleItems.Count -eq 0 -and
        $unknownMethodItems.Count -eq 0 -and
        $sourceMappingCount -eq $endpointCount

[pscustomobject]@{
    ok = $ok
    snapshotPath = $SnapshotPath
    expectedEndpointCount = $ExpectedEndpointCount
    endpointCount = $endpointCount
    endpointDelta = $endpointDelta
    sourceMappingCount = $sourceMappingCount
    sourceMappingDelta = $sourceMappingDelta
    endpoint = [pscustomobject]@{
        expectedCount = $ExpectedEndpointCount
        actualCount = $endpointCount
        delta = $endpointDelta
        snapshotArrayCount = $endpointArrayCount
        sourceMappingCount = $sourceMappingCount
        sourceMappingDelta = $sourceMappingDelta
        unknownMethodCount = $unknownMethodItems.Count
        unknownMethods = $unknownMethodItems
    }
    duplicateCount = $duplicates.Count
    duplicates = $duplicates
    duplicate = [pscustomobject]@{
        count = $duplicates.Count
        items = $duplicates
    }
    unknownMethodCount = $unknownMethodItems.Count
    missingRoleCount = $missingRoleItems.Count
    missingRoleItems = $missingRoleItems
    missingRole = [pscustomobject]@{
        count = $missingRoleItems.Count
        items = $missingRoleItems
    }
    rolePolicyCount = $rolePolicyCount
    roleCounts = $roleCounts
    controllerCount = $controllerCounts.Count
    controllerCounts = $controllerCounts
} | ConvertTo-Json -Depth 20
