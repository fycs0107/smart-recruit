param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$AdminUsername = "admin",
    [string]$AdminPassword = "123456",
    [string]$CandidateUsername = "candidate_zhang",
    [string]$CandidatePassword = "123456",
    [int]$ExpectDeepSeek503 = 0
)

$ErrorActionPreference = "Stop"

function Invoke-JsonPost {
    param(
        [string]$Uri,
        [hashtable]$Headers,
        [object]$Body
    )
    Invoke-RestMethod -Method Post -Uri $Uri -Headers $Headers -ContentType "application/json" -Body ($Body | ConvertTo-Json -Depth 20)
}

function Assert-Code {
    param(
        [object]$Resp,
        [int]$Expected,
        [string]$Label
    )
    if ($null -eq $Resp) {
        throw "$Label returned null response."
    }
    if ($Resp.code -ne $Expected) {
        throw "$Label expected code=$Expected but got code=$($Resp.code), message=$($Resp.message)"
    }
}

$adminLogin = Invoke-JsonPost -Uri "$BaseUrl/sys/user/login" -Headers @{} -Body @{
    username = $AdminUsername
    password = $AdminPassword
}
Assert-Code -Resp $adminLogin -Expected 200 -Label "admin login"
$adminHeaders = @{ Authorization = $adminLogin.data }

$candidateLogin = Invoke-JsonPost -Uri "$BaseUrl/sys/user/login" -Headers @{} -Body @{
    username = $CandidateUsername
    password = $CandidatePassword
}
Assert-Code -Resp $candidateLogin -Expected 200 -Label "candidate login"
$candidateHeaders = @{ Authorization = $candidateLogin.data }

# 400 BAD_REQUEST: missing required offerTitle
$badRequestResp = Invoke-JsonPost -Uri "$BaseUrl/sys/offer/create" -Headers $adminHeaders -Body @{
    applicationId = 3
}
Assert-Code -Resp $badRequestResp -Expected 400 -Label "bad-request offer create"

# 403 FORBIDDEN: candidate accesses HR-only HC list
$forbiddenResp = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/hc/list?pageNo=1&pageSize=1" -Headers $candidateHeaders
Assert-Code -Resp $forbiddenResp -Expected 403 -Label "forbidden hc list"

# 404 NOT_FOUND: offer detail for non-existing id
$notFoundResp = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/offer/detail/999999" -Headers $adminHeaders
Assert-Code -Resp $notFoundResp -Expected 404 -Label "not-found offer detail"

# 409 CONFLICT: only DRAFT HC request can update, seed id=1 is APPROVED
$conflictResp = Invoke-JsonPost -Uri "$BaseUrl/sys/hc/update/1" -Headers $adminHeaders -Body @{
    deptId = 2
    jobTitle = "Java Backend Engineer"
    levelName = "P6"
    headcount = 2
    budgetMin = 20000
    budgetMax = 32000
    urgency = "HIGH"
    reason = "conflict smoke"
    managerApproverUserId = 1
    hrbpApproverUserId = 2
    remark = "conflict check"
}
Assert-Code -Resp $conflictResp -Expected 409 -Label "conflict hc update"

# 503 EXTERNAL_DEPENDENCY_ERROR (optional strict mode)
$copilotResp = Invoke-JsonPost -Uri "$BaseUrl/sys/application/generateCopilot" -Headers $adminHeaders -Body @{
    applicationId = 2
}
if ($ExpectDeepSeek503 -eq 1) {
    Assert-Code -Resp $copilotResp -Expected 503 -Label "deepseek 503 strict check"
} else {
    if ($copilotResp.code -ne 200 -and $copilotResp.code -ne 503) {
        throw "copilot check expected code in {200,503} but got code=$($copilotResp.code), message=$($copilotResp.message)"
    }
}

[pscustomobject]@{
    adminLoginCode = $adminLogin.code
    candidateLoginCode = $candidateLogin.code
    badRequestCode = $badRequestResp.code
    forbiddenCode = $forbiddenResp.code
    notFoundCode = $notFoundResp.code
    conflictCode = $conflictResp.code
    copilotCode = $copilotResp.code
    copilotStrict503 = $ExpectDeepSeek503
} | ConvertTo-Json -Depth 10
