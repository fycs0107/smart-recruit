param(
    [string]$ApiUrl = "",
    [string]$ApiKey = "",
    [int]$ConnectTimeoutSec = 20,
    [int]$ReadTimeoutSec = 30,
    [string]$JavaHome = "C:\Program Files\Java\jdk-17"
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

$javac = Join-Path $JavaHome "bin\javac.exe"
$java = Join-Path $JavaHome "bin\java.exe"
if (-not (Test-Path $javac) -or -not (Test-Path $java)) {
    throw "JDK not found under $JavaHome"
}

$tmpDir = Join-Path $env:TEMP "smart-recruit-deepseek-java-check"
if (-not (Test-Path $tmpDir)) {
    New-Item -ItemType Directory -Path $tmpDir | Out-Null
}

$javaFile = Join-Path $tmpDir "DeepSeekConnectivityCheck.java"
$className = "DeepSeekConnectivityCheck"
$source = @"
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
public class DeepSeekConnectivityCheck {
  public static void main(String[] args) throws Exception {
    String url = args[0];
    String key = args[1];
    int connectTimeout = Integer.parseInt(args[2]);
    int readTimeout = Integer.parseInt(args[3]);
    String body = "{\"model\":\"deepseek-chat\",\"messages\":[{\"role\":\"user\",\"content\":\"java connectivity check\"}]}";
    HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(connectTimeout)).build();
    HttpRequest req = HttpRequest.newBuilder()
      .uri(URI.create(url))
      .timeout(Duration.ofSeconds(readTimeout))
      .header("Authorization", "Bearer " + key)
      .header("Content-Type", "application/json")
      .POST(HttpRequest.BodyPublishers.ofString(body))
      .build();
    HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
    String out = "{\"ok\":true,\"statusCode\":" + resp.statusCode() + ",\"bodyPrefix\":\""
        + resp.body().replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").substring(0, Math.min(120, resp.body().length()))
        + "\"}";
    System.out.println(out);
  }
}
"@
[System.IO.File]::WriteAllText($javaFile, $source, [System.Text.UTF8Encoding]::new($false))

& $javac $javaFile

$outFile = Join-Path $tmpDir "java_check_out.txt"
$errFile = Join-Path $tmpDir "java_check_err.txt"
if (Test-Path $outFile) { Remove-Item -LiteralPath $outFile -Force }
if (Test-Path $errFile) { Remove-Item -LiteralPath $errFile -Force }

$proc = Start-Process -FilePath $java -ArgumentList '-cp', $tmpDir, $className, $ApiUrl, $ApiKey, "$ConnectTimeoutSec", "$ReadTimeoutSec" `
    -PassThru -NoNewWindow -RedirectStandardOutput $outFile -RedirectStandardError $errFile -Wait
$exitCode = $proc.ExitCode
$output = if (Test-Path $outFile) { Get-Content -Path $outFile -Raw } else { "" }
$errorOutput = if (Test-Path $errFile) { Get-Content -Path $errFile -Raw } else { "" }

if ($exitCode -eq 0) {
    $output
    exit 0
}

[pscustomobject]@{
    ok = $false
    statusCode = $null
    errorMessage = (($output + " " + $errorOutput).Trim())
} | ConvertTo-Json -Depth 5
exit 1
