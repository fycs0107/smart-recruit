param(
    [string]$ApiUrl = "",
    [string]$ApiKey = "",
    [int]$TimeoutMs = 20000
)

$ErrorActionPreference = "Stop"

function Read-PropertyValue {
    param(
        [string]$FilePath,
        [string]$Key
    )
    if (-not (Test-Path $FilePath)) {
        return ""
    }
    $line = Select-String -Path $FilePath -Pattern "^$Key=" | Select-Object -First 1
    if ($null -eq $line) {
        return ""
    }
    return ($line.Line -replace "^$Key=", "").Trim()
}

$appProps = Join-Path $PSScriptRoot "..\src\main\resources\application.properties"
if ([string]::IsNullOrWhiteSpace($ApiUrl)) {
    $ApiUrl = Read-PropertyValue -FilePath $appProps -Key "ai.deepseek.api-url"
}
if ([string]::IsNullOrWhiteSpace($ApiKey)) {
    $ApiKey = Read-PropertyValue -FilePath $appProps -Key "ai.deepseek.api-key"
}

if ([string]::IsNullOrWhiteSpace($ApiUrl) -or [string]::IsNullOrWhiteSpace($ApiKey)) {
    throw "DeepSeek api-url or api-key is empty."
}

$body = @{
    model = "deepseek-chat"
    messages = @(
        @{ role = "system"; content = "Return JSON only: {""ok"":true}" },
        @{ role = "user"; content = "health check" }
    )
} | ConvertTo-Json -Depth 10

$headers = @{
    Authorization = "Bearer $ApiKey"
}

$begin = Get-Date
try {
    $resp = Invoke-RestMethod -Method Post -Uri $ApiUrl -Headers $headers -ContentType "application/json" -Body $body -TimeoutSec ([Math]::Ceiling($TimeoutMs / 1000.0))
    $durationMs = [int]((Get-Date) - $begin).TotalMilliseconds

    [pscustomobject]@{
        ok = ($null -ne $resp -and $null -ne $resp.choices -and $resp.choices.Count -gt 0)
        statusCode = 200
        durationMs = $durationMs
        hasChoices = ($null -ne $resp -and $null -ne $resp.choices -and $resp.choices.Count -gt 0)
        errorMessage = $null
    } | ConvertTo-Json -Depth 5
} catch {
    $durationMs = [int]((Get-Date) - $begin).TotalMilliseconds
    $errorType = if ($_.Exception -and $_.Exception.GetType()) { $_.Exception.GetType().FullName } else { "UnknownException" }
    $errorMessage = if ($_.Exception -and $_.Exception.Message) { $_.Exception.Message } else { "Unknown error" }
    if ($_.Exception -and $_.Exception.InnerException -and $_.Exception.InnerException.Message) {
        $errorMessage = $errorMessage + " | Inner: " + $_.Exception.InnerException.Message
    }
    [pscustomobject]@{
        ok = $false
        statusCode = $null
        durationMs = $durationMs
        hasChoices = $false
        errorMessage = "${errorType}: $errorMessage"
    } | ConvertTo-Json -Depth 5
    exit 1
}
