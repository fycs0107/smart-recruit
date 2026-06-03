param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$Username = "admin",
    [string]$Password = "123456",
    [long]$ApplicationId = 2,
    [string]$DbUser = "root",
    [string]$DbPassword = "0107",
    [string]$DbName = "smart_recruit",
    [int]$ApplySeed = 1
)

$ErrorActionPreference = "Stop"

function Invoke-JsonPost {
    param(
        [string]$Uri,
        [hashtable]$Headers,
        [object]$Body
    )
    Invoke-RestMethod -Method Post -Uri $Uri -Headers $Headers -ContentType "application/json" -Body ($Body | ConvertTo-Json -Depth 10)
}

if ($ApplySeed -eq 1) {
    cmd /c "mysql -u$DbUser -p$DbPassword $DbName < sql\seed_full_test_data.sql" | Out-Null
}

$login = Invoke-JsonPost -Uri "$BaseUrl/sys/user/login" -Headers @{} -Body @{
    username = $Username
    password = $Password
}
if ($login.code -ne 200) {
    throw "HR/Admin login failed: $($login.message)"
}
$headers = @{ Authorization = $login.data }

$riskNotes = "CP64 smoke risk note $([DateTimeOffset]::Now.ToUnixTimeMilliseconds())"
$overallComment = "CP64 smoke evaluation persistence"

$evaluate = Invoke-JsonPost -Uri "$BaseUrl/sys/interview/evaluate" -Headers $headers -Body @{
    applicationId = $ApplicationId
    technicalScore = 88
    communicationScore = 82
    potentialScore = 90
    riskNotes = $riskNotes
    overallComment = $overallComment
}
if ($evaluate.code -ne 200) {
    throw "Interview evaluate expected code=200 but got code=$($evaluate.code), message=$($evaluate.message)"
}
if ([string]::IsNullOrWhiteSpace($evaluate.data.aiSuggestionJson)) {
    throw "Interview evaluate returned blank aiSuggestionJson."
}
$evaluationId = $evaluate.data.id

$detail = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/interview/detail/$ApplicationId" -Headers $headers
if ($detail.code -ne 200) {
    throw "Interview detail expected code=200 but got code=$($detail.code), message=$($detail.message)"
}
$list = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/interview/list?applicationId=$ApplicationId" -Headers $headers
if ($list.code -ne 200) {
    throw "Interview list expected code=200 but got code=$($list.code), message=$($list.message)"
}

$latest = $detail.data.latestEvaluation
if ($null -eq $latest -or $latest.id -ne $evaluationId) {
    throw "Latest evaluation id did not match inserted id=$evaluationId."
}
$listed = $list.data | Where-Object { $_.id -eq $evaluationId } | Select-Object -First 1
if ($null -eq $listed) {
    throw "Inserted evaluation id=$evaluationId was not found in interview list."
}
if ($latest.riskNotes -ne $riskNotes -or $latest.overallComment -ne $overallComment) {
    throw "Latest evaluation did not preserve riskNotes/overallComment."
}
if ($null -eq $latest.aiSuggestionJson) {
    throw "Latest evaluation did not expose aiSuggestionJson."
}

[pscustomobject]@{
    ok = $true
    loginCode = $login.code
    evaluateCode = $evaluate.code
    applicationId = $ApplicationId
    evaluationId = $evaluationId
    technicalScore = $evaluate.data.technicalScore
    communicationScore = $evaluate.data.communicationScore
    potentialScore = $evaluate.data.potentialScore
    hasAiSuggestion = -not [string]::IsNullOrWhiteSpace($evaluate.data.aiSuggestionJson)
    detailCode = $detail.code
    latestEvaluationId = $latest.id
    listCode = $list.code
    listCount = $list.data.Count
    listedEvaluationFound = $true
} | ConvertTo-Json -Depth 10
