param(
    [int]$Port = 8080,
    [string]$WorkspacePath = (Get-Location).Path,
    [string]$BaseUrl = "http://localhost:8080",
    [int]$Restart = 0,
    [int]$WaitReady = 1,
    [string]$JavaHome = "C:\Program Files\Java\jdk-17",
    [string]$LogFile = "",
    [string]$ProbeUsername = "admin",
    [string]$ProbePassword = "123456"
)

$ErrorActionPreference = "Stop"

function Resolve-SafePath {
    param([string]$PathValue)
    return (Resolve-Path $PathValue).Path
}

function Test-Ready {
    param(
        [string]$Url,
        [string]$Username,
        [string]$Password
    )
    try {
        $body = @{ username = $Username; password = $Password } | ConvertTo-Json
        $resp = Invoke-RestMethod -Method Post -Uri "$Url/sys/user/login" -ContentType "application/json" -Body $body -TimeoutSec 5
        return $resp.code -eq 200
    } catch {
        return $false
    }
}

function Get-PortOwner {
    param([int]$TargetPort)
    $conn = Get-NetTCPConnection -LocalPort $TargetPort -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($null -eq $conn) {
        return $null
    }
    $proc = Get-CimInstance Win32_Process -Filter "ProcessId=$($conn.OwningProcess)" -ErrorAction SilentlyContinue
    if ($null -eq $proc) {
        return [pscustomobject]@{
            processId = $conn.OwningProcess
            commandLine = ""
            startTime = $null
        }
    }
    $startTime = $null
    try {
        $startTime = (Get-Process -Id $conn.OwningProcess -ErrorAction Stop).StartTime.ToString("yyyy-MM-dd HH:mm:ss")
    } catch {}
    return [pscustomobject]@{
        processId = $conn.OwningProcess
        commandLine = [string]$proc.CommandLine
        startTime = $startTime
    }
}

function Start-Backend {
    param(
        [string]$WorkDir,
        [string]$OutputLog,
        [string]$JdkHome
    )
    if (-not [string]::IsNullOrWhiteSpace($JdkHome)) {
        $env:JAVA_HOME = $JdkHome
        $env:Path = "$env:JAVA_HOME\bin;$env:Path"
    }
    $cmd = "cd /d `"$WorkDir`" && mvnw.cmd spring-boot:run > `"$OutputLog`" 2>&1"
    Start-Process -WindowStyle Hidden -FilePath "cmd.exe" -ArgumentList @("/c", $cmd)
}

$workspace = Resolve-SafePath $WorkspacePath
if ([string]::IsNullOrWhiteSpace($LogFile)) {
    $LogFile = Join-Path $workspace "run8080.log"
}

$owner = Get-PortOwner -TargetPort $Port
$action = "check"
$ready = $false
$recommendation = ""
$processId = $null
$processStartTime = $null
$commandLine = ""
$isCurrentWorkspace = $false

if ($null -ne $owner) {
    $processId = $owner.processId
    $processStartTime = $owner.startTime
    $commandLine = $owner.commandLine
    $isCurrentWorkspace = $commandLine.ToLowerInvariant().Contains($workspace.ToLowerInvariant())
}

if ($Restart -eq 1) {
    if ($null -ne $owner -and -not $isCurrentWorkspace) {
        $action = "blocked_external_process"
        $recommendation = "Port $Port is occupied by a process outside this workspace. Stop it manually or change the backend port."
    } else {
        if ($null -ne $owner) {
            Stop-Process -Id $owner.processId -Force
            Start-Sleep -Seconds 3
        }
        Start-Backend -WorkDir $workspace -OutputLog $LogFile -JdkHome $JavaHome
        $action = "restart"
        $owner = $null
        for ($i = 0; $i -lt 60; $i++) {
            Start-Sleep -Seconds 2
            $owner = Get-PortOwner -TargetPort $Port
            if ($null -ne $owner) {
                $processId = $owner.processId
                $processStartTime = $owner.startTime
                $commandLine = $owner.commandLine
                $isCurrentWorkspace = $commandLine.ToLowerInvariant().Contains($workspace.ToLowerInvariant())
                if ($WaitReady -eq 0 -or (Test-Ready -Url $BaseUrl -Username $ProbeUsername -Password $ProbePassword)) {
                    $ready = $true
                    break
                }
            }
        }
        if (-not $ready) {
            $recommendation = "Backend restart was requested, but readiness probe did not pass. Check $LogFile."
        }
    }
} elseif ($WaitReady -eq 1 -and $isCurrentWorkspace) {
    $ready = Test-Ready -Url $BaseUrl -Username $ProbeUsername -Password $ProbePassword
}

if ($Restart -eq 0) {
    if ($null -eq $owner) {
        $recommendation = "No process is listening on port $Port. Run with -Restart 1 to start the local backend."
    } elseif (-not $isCurrentWorkspace) {
        $recommendation = "Port $Port is occupied by a process outside this workspace. Do not trust local smoke results until the backend is restarted or the port is changed."
    } elseif ($WaitReady -eq 1 -and -not $ready) {
        $recommendation = "Current workspace owns port $Port, but the login readiness probe failed. Check $LogFile."
    } else {
        $recommendation = "Current workspace backend is serving port $Port."
    }
}

$ok = $isCurrentWorkspace -and ($WaitReady -eq 0 -or $ready)
$commandPreview = $commandLine
if ($commandPreview.Length -gt 240) {
    $commandPreview = $commandPreview.Substring(0, 240) + "..."
}

[pscustomobject]@{
    ok = $ok
    port = $Port
    baseUrl = $BaseUrl
    workspacePath = $workspace
    processId = $processId
    processStartTime = $processStartTime
    isCurrentWorkspace = $isCurrentWorkspace
    ready = $ready
    action = $action
    recommendation = $recommendation
    commandPreview = $commandPreview
} | ConvertTo-Json -Depth 10

