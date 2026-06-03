param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$Username = "admin",
    [string]$Password = "123456",
    [long]$CandidateUserId = 3,
    [long]$ResumeId = 1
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

$upsert = Invoke-JsonPost -Uri "$BaseUrl/sys/talent/upsert" -Headers $headers -Body @{
    candidateUserId = $CandidateUserId
    resumeId = $ResumeId
    source = "MANUAL"
    poolStatus = "ACTIVE"
    tags = "smoke,backend"
    remark = "talent smoke init"
}
if ($upsert.code -ne 200) {
    throw "Talent upsert failed: $($upsert.message)"
}
$poolId = $upsert.data.id

$move = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/talent/moveStatus/${poolId}?status=COMMUNICATING" -Headers $headers
$black = Invoke-JsonPost -Uri "$BaseUrl/sys/talent/blacklist/$poolId" -Headers $headers -Body @{
    reason = "smoke blacklist reason"
}
$remove = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/talent/removeBlacklist/$poolId" -Headers $headers
$detail = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/talent/detail/$poolId" -Headers $headers
$list = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/talent/list?pageNo=1&pageSize=10" -Headers $headers
$blackList = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/talent/list?blacklistFlag=1&pageNo=1&pageSize=10" -Headers $headers

[pscustomobject]@{
    loginCode = $login.code
    upsertCode = $upsert.code
    poolId = $poolId
    moveCode = $move.code
    moveStatus = $move.data.poolStatus
    blacklistCode = $black.code
    blacklistStatus = $black.data.poolStatus
    removeCode = $remove.code
    removeStatus = $remove.data.poolStatus
    detailCode = $detail.code
    detailBlacklistFlag = $detail.data.blacklistFlag
    listCode = $list.code
    listCount = $list.data.records.Count
    blacklistListCode = $blackList.code
    blacklistListCount = $blackList.data.records.Count
} | ConvertTo-Json -Depth 10
