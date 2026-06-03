param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$HrUsername = "admin",
    [string]$HrPassword = "123456",
    [string]$InterviewerUsername = "hr_lead",
    [string]$InterviewerPassword = "123456",
    [string]$CandidateUsername = "candidate_zhang",
    [string]$CandidatePassword = "123456",
    [long]$ApplicationId = 2,
    [long]$InterviewerUserId = 2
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

$hrLogin = Invoke-JsonPost -Uri "$BaseUrl/sys/user/login" -Headers @{} -Body @{
    username = $HrUsername
    password = $HrPassword
}
if ($hrLogin.code -ne 200) {
    throw "HR login failed: $($hrLogin.message)"
}
$hrHeaders = @{ Authorization = $hrLogin.data }

$scheduledTime = (Get-Date).AddDays(1).ToString("yyyy-MM-dd HH:mm:ss")
$create = Invoke-JsonPost -Uri "$BaseUrl/sys/interview/schedule/create" -Headers $hrHeaders -Body @{
    applicationId = $ApplicationId
    interviewerUserId = $InterviewerUserId
    scheduledTime = $scheduledTime
    durationMinutes = 60
    meetingType = "ONLINE"
    meetingLink = "https://meeting.local/smoke"
    remark = "smoke schedule create"
}
if ($create.code -ne 200) {
    throw "Create schedule failed: $($create.message)"
}
$scheduleId = $create.data.id

$notifyCandidate = Invoke-JsonPost -Uri "$BaseUrl/sys/interview/schedule/notify/$scheduleId" -Headers $hrHeaders -Body @{
    target = "CANDIDATE"
    success = 1
}
$notifyInterviewer = Invoke-JsonPost -Uri "$BaseUrl/sys/interview/schedule/notify/$scheduleId" -Headers $hrHeaders -Body @{
    target = "INTERVIEWER"
    success = 1
}

$candidateLogin = Invoke-JsonPost -Uri "$BaseUrl/sys/user/login" -Headers @{} -Body @{
    username = $CandidateUsername
    password = $CandidatePassword
}
if ($candidateLogin.code -ne 200) {
    throw "Candidate login failed: $($candidateLogin.message)"
}
$candidateHeaders = @{ Authorization = $candidateLogin.data }

$candidateConfirm = Invoke-JsonPost -Uri "$BaseUrl/sys/interview/schedule/confirm/$scheduleId" -Headers $candidateHeaders -Body @{
    accept = 1
    reason = ""
}

$interviewerLogin = Invoke-JsonPost -Uri "$BaseUrl/sys/user/login" -Headers @{} -Body @{
    username = $InterviewerUsername
    password = $InterviewerPassword
}
if ($interviewerLogin.code -ne 200) {
    throw "Interviewer login failed: $($interviewerLogin.message)"
}
$interviewerHeaders = @{ Authorization = $interviewerLogin.data }

$interviewerConfirm = Invoke-JsonPost -Uri "$BaseUrl/sys/interview/schedule/confirm/$scheduleId" -Headers $interviewerHeaders -Body @{
    accept = 1
    reason = ""
}
$complete = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/interview/schedule/complete/$scheduleId" -Headers $hrHeaders

$detail = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/interview/schedule/detail/$scheduleId" -Headers $hrHeaders
$myList = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/interview/schedule/myList?pageNo=1&pageSize=10" -Headers $candidateHeaders
$list = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/interview/schedule/list?applicationId=$ApplicationId&pageNo=1&pageSize=10" -Headers $hrHeaders

[pscustomobject]@{
    hrLoginCode = $hrLogin.code
    createCode = $create.code
    scheduleId = $scheduleId
    notifyCandidateCode = $notifyCandidate.code
    notifyCandidateStatus = $notifyCandidate.data.candidateNotifyStatus
    notifyInterviewerCode = $notifyInterviewer.code
    notifyInterviewerStatus = $notifyInterviewer.data.interviewerNotifyStatus
    candidateConfirmCode = $candidateConfirm.code
    candidateConfirmStatus = $candidateConfirm.data.candidateConfirmStatus
    interviewerLoginCode = $interviewerLogin.code
    interviewerConfirmCode = $interviewerConfirm.code
    finalScheduleStatus = $interviewerConfirm.data.status
    completeCode = $complete.code
    completedStatus = $complete.data.status
    detailCode = $detail.code
    detailStatus = $detail.data.status
    myListCode = $myList.code
    myListCount = $myList.data.records.Count
    listCode = $list.code
    listCount = $list.data.records.Count
} | ConvertTo-Json -Depth 10
