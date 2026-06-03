param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$DbUser = "root",
    [string]$DbPassword = "0107",
    [string]$DbName = "smart_recruit"
)

$ErrorActionPreference = "Stop"

cmd /c "mysql -u$DbUser -p$DbPassword $DbName < sql\seed_full_test_data.sql" | Out-Null

function Invoke-OfferFlow {
    param(
        [int]$RunNo
    )

    $output = & powershell -ExecutionPolicy Bypass -File "scripts/offer-flow-smoke.ps1" -BaseUrl $BaseUrl 2>&1
    $exitCode = $LASTEXITCODE
    $raw = ($output | Out-String).Trim()
    if ($exitCode -ne 0) {
        throw "Offer flow run $RunNo failed with exit code $exitCode. Output: $raw"
    }
    if ([string]::IsNullOrWhiteSpace($raw)) {
        throw "Offer flow run $RunNo returned empty output."
    }
    return $raw | ConvertFrom-Json
}

$first = Invoke-OfferFlow -RunNo 1
$second = Invoke-OfferFlow -RunNo 2

[pscustomobject]@{
    ok = $true
    firstOfferCode = $first.createOfferCode
    firstOfferStatus = $first.confirmStatus
    firstJobPostId = $first.jobPostId
    firstApplicationId = $first.applicationId
    secondOfferCode = $second.createOfferCode
    secondOfferStatus = $second.confirmStatus
    secondJobPostId = $second.jobPostId
    secondApplicationId = $second.applicationId
} | ConvertTo-Json -Depth 10
