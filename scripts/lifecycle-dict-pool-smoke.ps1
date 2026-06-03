param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$Username = "admin",
    [string]$Password = "123456"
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

$ts = [DateTimeOffset]::Now.ToUnixTimeSeconds()

$login = Invoke-JsonPost -Uri "$BaseUrl/sys/user/login" -Headers @{} -Body @{
    username = $Username
    password = $Password
}
if ($login.code -ne 200) {
    throw "Login failed: $($login.message)"
}
$headers = @{ Authorization = $login.data }

$createJob = Invoke-JsonPost -Uri "$BaseUrl/sys/job/create" -Headers $headers -Body @{
    title = "CP30-Lifecycle-$ts"
    description = "lifecycle smoke"
    requiredSkills = "java,springboot"
    status = "OPEN"
    urgentFlag = 0
}
if ($createJob.code -ne 200) {
    throw "Create job failed: $($createJob.message)"
}
$jobId = $createJob.data.id

$pauseResp = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/job/changeStatus/${jobId}?status=PAUSED" -Headers $headers
$urgentResp = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/job/markUrgent/${jobId}?urgent=1" -Headers $headers
$listResp = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/job/list?status=PAUSED&urgentOnly=1&pageNo=1&pageSize=20" -Headers $headers
$pausedHit = $listResp.data.records | Where-Object { $_.id -eq $jobId } | Select-Object -First 1

$candidateJobs = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/candidate/jobs?pageNo=1&pageSize=20" -Headers $headers
$candidateSeesPaused = ($candidateJobs.data.records | Where-Object { $_.id -eq $jobId } | Measure-Object).Count -gt 0

$dictType = "cp30_test_$ts"
$dictItems = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/dict/items?dictType=job_status" -Headers $headers
$dictCreate = Invoke-JsonPost -Uri "$BaseUrl/sys/dict/create" -Headers $headers -Body @{
    dictType = $dictType
    dictCode = "CODE_A"
    dictLabel = "Label A"
    sortNo = 10
    enabled = 1
    remark = "smoke"
}
if ($dictCreate.code -ne 200) {
    throw "Create dict failed: $($dictCreate.message)"
}
$dictId = $dictCreate.data.id

$dictUpdate = Invoke-JsonPost -Uri "$BaseUrl/sys/dict/update/$dictId" -Headers $headers -Body @{
    dictType = $dictType
    dictCode = "CODE_A"
    dictLabel = "Label A-Updated"
    sortNo = 20
    enabled = 1
    remark = "smoke-update"
}
$dictRefresh = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/dict/refresh/$dictType" -Headers $headers
$dictDelete = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/dict/delete/$dictId" -Headers $headers

$poolSearch = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/resume/poolSearch?pageNo=1&pageSize=5" -Headers $headers
$recommend = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/candidate/recommendJobs?limit=5" -Headers $headers

[pscustomobject]@{
    loginCode = $login.code
    createJobCode = $createJob.code
    changeStatusCode = $pauseResp.code
    changedStatus = $pauseResp.data.status
    markUrgentCode = $urgentResp.code
    urgentFlag = $urgentResp.data.urgentFlag
    jobListCode = $listResp.code
    pausedJobVisibleInJobList = $null -ne $pausedHit
    candidateJobsCode = $candidateJobs.code
    candidateCanSeePausedJob = $candidateSeesPaused
    dictItemsCode = $dictItems.code
    dictItemsCount = $dictItems.data.Count
    dictCreateCode = $dictCreate.code
    dictUpdateCode = $dictUpdate.code
    dictRefreshCode = $dictRefresh.code
    dictRefreshCount = $dictRefresh.data.Count
    dictDeleteCode = $dictDelete.code
    poolSearchCode = $poolSearch.code
    poolTotal = $poolSearch.data.total
    recommendCode = $recommend.code
    recommendCount = $recommend.data.records.Count
    recommendTopScore = if ($recommend.data.records.Count -gt 0) { $recommend.data.records[0].recommendScore } else { $null }
} | ConvertTo-Json -Depth 10
