param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$AdminUsername = "admin",
    [string]$AdminPassword = "123456",
    [string]$HrbpUsername = "hr_lead",
    [string]$HrbpPassword = "123456"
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

$adminLogin = Invoke-JsonPost -Uri "$BaseUrl/sys/user/login" -Headers @{} -Body @{
    username = $AdminUsername
    password = $AdminPassword
}
if ($adminLogin.code -ne 200) {
    throw "Admin login failed: $($adminLogin.message)"
}
$adminHeaders = @{ Authorization = $adminLogin.data }

$create = Invoke-JsonPost -Uri "$BaseUrl/sys/hc/create" -Headers $adminHeaders -Body @{
    deptId = 2
    jobTitle = "Smoke HC Java Engineer"
    levelName = "P6"
    headcount = 1
    budgetMin = 18000
    budgetMax = 28000
    urgency = "HIGH"
    reason = "smoke hc request"
    managerApproverUserId = 1
    hrbpApproverUserId = 2
    remark = "smoke create"
}
if ($create.code -ne 200) {
    throw "HC create failed: $($create.message)"
}
$requestId = $create.data.id

$submit = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/hc/submit/$requestId" -Headers $adminHeaders
$approve1 = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/hc/approve/$requestId" -Headers $adminHeaders

$hrbpLogin = Invoke-JsonPost -Uri "$BaseUrl/sys/user/login" -Headers @{} -Body @{
    username = $HrbpUsername
    password = $HrbpPassword
}
if ($hrbpLogin.code -ne 200) {
    throw "HRBP login failed: $($hrbpLogin.message)"
}
$hrbpHeaders = @{ Authorization = $hrbpLogin.data }
$approve2 = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/hc/approve/$requestId" -Headers $hrbpHeaders

$detail = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/hc/detail/$requestId" -Headers $adminHeaders
$list = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/hc/list?pageNo=1&pageSize=10" -Headers $adminHeaders

[pscustomobject]@{
    adminLoginCode = $adminLogin.code
    createCode = $create.code
    requestId = $requestId
    submitCode = $submit.code
    submitStatus = $submit.data.status
    approve1Code = $approve1.code
    approve1Status = $approve1.data.status
    hrbpLoginCode = $hrbpLogin.code
    approve2Code = $approve2.code
    approve2Status = $approve2.data.status
    detailCode = $detail.code
    detailStatus = $detail.data.status
    listCode = $list.code
    listCount = $list.data.records.Count
} | ConvertTo-Json -Depth 10
