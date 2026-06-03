param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$Username = "admin",
    [string]$Password = "123456",
    [int]$JobPostId = 1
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

function Resolve-NextStatus {
    param(
        [string]$CurrentStatus
    )
    if ($CurrentStatus -eq "APPLIED") { return "SCREENING" }
    if ($CurrentStatus -eq "SCREENING") { return "INTERVIEW" }
    if ($CurrentStatus -eq "INTERVIEW") { return "OFFERED" }
    if ($CurrentStatus -eq "OFFERED") { return "OFFERED" }
    if ($CurrentStatus -eq "REJECTED") { return "REJECTED" }
    return "SCREENING"
}

$login = Invoke-JsonPost -Uri "$BaseUrl/sys/user/login" -Headers @{} -Body @{
    username = $Username
    password = $Password
}

if ($login.code -ne 200) {
    throw "Login failed: $($login.message)"
}

$headers = @{ Authorization = $login.data }

$jobs = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/candidate/jobs?pageNo=1&pageSize=5" -Headers $headers
$dashboard = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/dashboard/summary" -Headers $headers

$apply = Invoke-JsonPost -Uri "$BaseUrl/sys/candidate/quickApply" -Headers $headers -Body @{
    jobPostId = $JobPostId
}

if ($apply.code -eq 200) {
    $applicationId = $apply.data.id
    $currentStatus = $apply.data.status
} else {
    $mineForExisting = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/application/myList?pageNo=1&pageSize=20" -Headers $headers
    $existing = $mineForExisting.data.records | Where-Object { $_.jobPostId -eq $JobPostId } | Select-Object -First 1
    if ($null -eq $existing) {
        throw "Quick apply failed: $($apply.message)"
    }
    $applicationId = $existing.id
    $currentStatus = $existing.status
}

$targetStatus = Resolve-NextStatus -CurrentStatus $currentStatus
$move = Invoke-JsonPost -Uri "$BaseUrl/sys/application/move" -Headers $headers -Body @{
    applicationId = $applicationId
    targetStatus = $targetStatus
    remark = "smoke test move"
}

$timeline = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/application/timeline/$applicationId" -Headers $headers
$copilot = Invoke-JsonPost -Uri "$BaseUrl/sys/application/generateCopilot" -Headers $headers -Body @{
    applicationId = $applicationId
}
$evaluation = Invoke-JsonPost -Uri "$BaseUrl/sys/interview/evaluate" -Headers $headers -Body @{
    applicationId = $applicationId
    technicalScore = 86
    communicationScore = 78
    potentialScore = 82
    riskNotes = "Need deeper project follow-up"
    overallComment = "Solid foundation and good job fit"
}

[pscustomobject]@{
    loginCode = $login.code
    jobTotal = $jobs.data.total
    dashboardCode = $dashboard.code
    applicationId = $applicationId
    fromStatus = $currentStatus
    targetStatus = $targetStatus
    moveCode = $move.code
    movedStatus = $move.data.status
    timelineCount = $timeline.data.Count
    copilotCode = $copilot.code
    copilotQuestionCount = $copilot.data.questions.Count
    evaluationCode = $evaluation.code
    evaluationId = $evaluation.data.id
} | ConvertTo-Json -Depth 10
