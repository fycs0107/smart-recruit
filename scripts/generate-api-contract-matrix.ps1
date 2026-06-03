param(
    [string]$ControllerDir = "src/main/java/com/fycs/smartrecruit/controller",
    [string]$OutputPath = "API_CONTRACT_SNAPSHOT.json"
)

$ErrorActionPreference = "Stop"

$PublicPaths = @(
    "/sys/user/login",
    "/sys/user/register",
    "/sys/user/test",
    "/sys/user/error"
)

function Join-ApiPath {
    param(
        [string]$BasePath,
        [string]$MethodPath
    )
    $base = if ([string]::IsNullOrWhiteSpace($BasePath)) { "" } else { $BasePath.Trim() }
    $method = if ([string]::IsNullOrWhiteSpace($MethodPath)) { "" } else { $MethodPath.Trim() }
    if ($base -eq "") { $base = "/" }
    if (-not $base.StartsWith("/")) { $base = "/" + $base }
    if ($base.Length -gt 1 -and $base.EndsWith("/")) { $base = $base.TrimEnd("/") }
    if ($method -eq "" -or $method -eq "/") { return $base }
    if (-not $method.StartsWith("/")) { $method = "/" + $method }
    return $base + $method
}

function Get-FirstQuotedValue {
    param([string]$Text)
    $match = [regex]::Match($Text, '"([^"]*)"')
    if ($match.Success) { return $match.Groups[1].Value }
    return ""
}

function Get-LineNumber {
    param(
        [string]$Text,
        [int]$Index
    )
    if ($Index -le 0) { return 1 }
    return ([regex]::Matches($Text.Substring(0, $Index), "`n")).Count + 1
}

function Add-Code {
    param(
        [System.Collections.Generic.HashSet[int]]$Set,
        [int]$Code
    )
    [void]$Set.Add($Code)
}

function Resolve-RolePolicy {
    param(
        [string]$FullPath,
        [string]$MethodBlock
    )
    if ($PublicPaths -contains $FullPath) { return "PUBLIC" }
    if ($MethodBlock -match "PermissionGuard\.requireAdmin") { return "ADMIN" }
    if ($MethodBlock -match "PermissionGuard\.requireHrOrAdmin") { return "HR_OR_ADMIN" }
    if ($MethodBlock -match "PermissionGuard\.isHrOrAdmin") { return "OWNER_OR_HR_ADMIN" }
    if ($MethodBlock -match "currentUserId") { return "AUTHENTICATED_WITH_OWNERSHIP_OR_SERVICE_CHECK" }
    return "AUTHENTICATED"
}

function Get-AnnotationParameters {
    param(
        [string]$MethodBlock,
        [string]$AnnotationName
    )
    $items = New-Object System.Collections.Generic.List[object]
    $pattern = "@" + [regex]::Escape($AnnotationName) + "(?:\((?<args>[^)]*)\))?\s+(?<type>[\w<>.?]+)\s+(?<name>\w+)"
    foreach ($m in [regex]::Matches($MethodBlock, $pattern)) {
        $args = $m.Groups["args"].Value
        $declared = Get-FirstQuotedValue $args
        $items.Add([ordered]@{
            name = $m.Groups["name"].Value
            type = $m.Groups["type"].Value
            declaredName = $declared
            required = if ($args -match "required\s*=\s*false") { $false } else { $true }
        })
    }
    return $items.ToArray()
}

function Resolve-DeclaredCodes {
    param(
        [string]$FullPath,
        [string]$MethodBlock,
        [string]$RolePolicy
    )
    $codes = [System.Collections.Generic.HashSet[int]]::new()
    Add-Code $codes 200

    if ($PublicPaths -notcontains $FullPath) {
        Add-Code $codes 401
    }
    if ($RolePolicy -eq "ADMIN" -or $RolePolicy -eq "HR_OR_ADMIN" -or $RolePolicy -eq "OWNER_OR_HR_ADMIN") {
        Add-Code $codes 403
    }
    if ($MethodBlock -match "ResultDTO\.error\(") {
        Add-Code $codes 400
    }
    if ($MethodBlock -match "ApiErrorCode\.UNAUTHORIZED") {
        Add-Code $codes 401
    }
    if ($MethodBlock -match "ApiErrorCode\.FORBIDDEN") {
        Add-Code $codes 403
    }
    if ($MethodBlock -match "ApiErrorCode\.NOT_FOUND") {
        Add-Code $codes 404
    }
    if ($MethodBlock -match "ApiErrorCode\.CONFLICT") {
        Add-Code $codes 409
    }
    if ($MethodBlock -match "deepSeekApiKey|deepSeekApiUrl|AIResumeUtil|applicationCopilotService|resumeMatchService\.matchScore|interviewService\.evaluate") {
        Add-Code $codes 503
    }
    return @($codes | Sort-Object)
}

function Resolve-ErrorSources {
    param(
        [string]$FullPath,
        [string]$MethodBlock,
        [string]$RolePolicy
    )
    $sources = New-Object System.Collections.Generic.List[string]
    if ($PublicPaths -notcontains $FullPath) { $sources.Add("auth-interceptor") }
    if ($RolePolicy -eq "ADMIN" -or $RolePolicy -eq "HR_OR_ADMIN") { $sources.Add("permission-guard") }
    if ($RolePolicy -eq "OWNER_OR_HR_ADMIN") { $sources.Add("inline-owner-or-hr-admin-check") }
    if ($MethodBlock -match "ResultDTO\.error\(") { $sources.Add("controller-validation") }
    if ($MethodBlock -match "currentUserId.*Service|currentUserId.*service|service\.[A-Za-z0-9_]+\([^;]*currentUserId") {
        $sources.Add("service-ownership-or-business-rule")
    }
    if ($MethodBlock -match "deepSeekApiKey|deepSeekApiUrl|AIResumeUtil|applicationCopilotService|resumeMatchService\.matchScore|interviewService\.evaluate") {
        $sources.Add("external-ai-or-ocr-chain")
    }
    return @($sources | Select-Object -Unique)
}

if (-not (Test-Path $ControllerDir)) {
    throw "Controller directory not found: $ControllerDir"
}

$endpoints = New-Object System.Collections.Generic.List[object]
$mappingRegex = [regex]::new('(?m)^\s*@(Get|Post|Put|Delete|Patch)Mapping\s*\((?<args>[^)]*)\)')

foreach ($file in Get-ChildItem -Path $ControllerDir -Filter "*.java" | Sort-Object Name) {
    $raw = Get-Content -Path $file.FullName -Raw
    $classBasePath = ""
    $classMapping = [regex]::Match($raw, '@RequestMapping\s*\((?<args>[^)]*)\)')
    if ($classMapping.Success) {
        $classBasePath = Get-FirstQuotedValue $classMapping.Groups["args"].Value
    }

    $mappingMatches = $mappingRegex.Matches($raw)
    for ($endpointIndex = 0; $endpointIndex -lt $mappingMatches.Count; $endpointIndex++) {
        $match = $mappingMatches[$endpointIndex]
        $nextIndex = if ($endpointIndex + 1 -lt $mappingMatches.Count) { $mappingMatches[$endpointIndex + 1].Index } else { $raw.Length }
        $block = $raw.Substring($match.Index, $nextIndex - $match.Index)
        $methodPath = Get-FirstQuotedValue $match.Groups["args"].Value
        $fullPath = Join-ApiPath -BasePath $classBasePath -MethodPath $methodPath

        $signatureMatch = [regex]::Match($block, '(?s)public\s+(?<returnType>[\w<>, ?]+)\s+(?<name>\w+)\s*\(')
        $methodName = if ($signatureMatch.Success) { $signatureMatch.Groups["name"].Value } else { "unknown" }
        $returnType = if ($signatureMatch.Success) { ($signatureMatch.Groups["returnType"].Value -replace "\s+", " ").Trim() } else { "" }

        $rolePolicy = Resolve-RolePolicy -FullPath $fullPath -MethodBlock $block
        $authRequired = $rolePolicy -ne "PUBLIC"
        $codes = Resolve-DeclaredCodes -FullPath $fullPath -MethodBlock $block -RolePolicy $rolePolicy
        $sources = Resolve-ErrorSources -FullPath $fullPath -MethodBlock $block -RolePolicy $rolePolicy

        $endpoints.Add([ordered]@{
            controller = $file.BaseName
            methodName = $methodName
            httpMethod = $match.Groups[1].Value.ToUpperInvariant()
            path = $fullPath
            classBasePath = $classBasePath
            methodPath = $methodPath
            sourceFile = $file.FullName.Replace((Get-Location).Path + "\", "")
            sourceLine = Get-LineNumber -Text $raw -Index $match.Index
            returnType = $returnType
            authRequired = $authRequired
            rolePolicy = $rolePolicy
            possibleCodes = @($codes)
            errorSources = @($sources)
            pathVariables = @(Get-AnnotationParameters -MethodBlock $block -AnnotationName "PathVariable")
            requestParams = @(Get-AnnotationParameters -MethodBlock $block -AnnotationName "RequestParam")
            requestBodies = @(Get-AnnotationParameters -MethodBlock $block -AnnotationName "RequestBody")
            usesCurrentUser = $block -match 'currentUserId'
        })
    }
}

$snapshot = [ordered]@{
    snapshotVersion = 1
    generator = "scripts/generate-api-contract-matrix.ps1"
    controllerDir = $ControllerDir
    publicPaths = $PublicPaths
    endpointCount = $endpoints.Count
    endpoints = @($endpoints | Sort-Object path, httpMethod)
}

$json = $snapshot | ConvertTo-Json -Depth 20
$json | Set-Content -Path $OutputPath -Encoding UTF8
$snapshot | ConvertTo-Json -Depth 20
