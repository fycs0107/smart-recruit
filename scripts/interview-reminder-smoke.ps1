param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$Username = "admin",
    [string]$Password = "123456",
    [long]$ScheduleId = 1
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

$login = Invoke-JsonPost -Uri "$BaseUrl/sys/user/login" -Headers @{} -Body @{
    username = $Username
    password = $Password
}
if ($login.code -ne 200) {
    throw "Login failed: $($login.message)"
}
$headers = @{ Authorization = $login.data }

$upcoming = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/interview/schedule/remindUpcoming?hours=48" -Headers $headers
$pending = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/interview/schedule/remindPendingConfirm?hours=48" -Headers $headers
$calendar = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/interview/schedule/calendar/$ScheduleId" -Headers $headers
$detail = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/interview/schedule/detail/$ScheduleId" -Headers $headers

[pscustomobject]@{
    loginCode = $login.code
    upcomingCode = $upcoming.code
    upcomingScheduleCount = $upcoming.data.scheduleCount
    pendingCode = $pending.code
    pendingScheduleCount = $pending.data.scheduleCount
    calendarCode = $calendar.code
    calendarHasIcs = $calendar.data.icsContent -like '*BEGIN:VCALENDAR*'
    detailCode = $detail.code
    candidateNotifyStatus = $detail.data.candidateNotifyStatus
    interviewerNotifyStatus = $detail.data.interviewerNotifyStatus
} | ConvertTo-Json -Depth 10
