param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$AdminUsername = "admin",
    [string]$AdminPassword = "123456",
    [string]$CandidateUsername = "candidate_li",
    [string]$CandidatePassword = "123456",
    [long]$OfferId = 1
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

$candidateLogin = Invoke-JsonPost -Uri "$BaseUrl/sys/user/login" -Headers @{} -Body @{
    username = $CandidateUsername
    password = $CandidatePassword
}
if ($candidateLogin.code -ne 200) {
    throw "Candidate login failed: $($candidateLogin.message)"
}
$candidateHeaders = @{ Authorization = $candidateLogin.data }

$detailByOffer = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/onboarding/detailByOffer/$OfferId" -Headers $candidateHeaders
if ($detailByOffer.code -ne 200) {
    throw "Onboarding detailByOffer failed: $($detailByOffer.message)"
}
$onboardingId = $detailByOffer.data.id
$currentStatus = $detailByOffer.data.status
$submitCode = 200
$submitStatus = $currentStatus

if ($currentStatus -eq "PENDING_SUBMISSION" -or $currentStatus -eq "REJECTED") {
    $submit = Invoke-JsonPost -Uri "$BaseUrl/sys/onboarding/submit/$OfferId" -Headers $candidateHeaders -Body @{
        realName = "Li Si"
        phone = "13800000004"
        email = "li@candidate.local"
        idCardNo = "310101199901011234"
        bankAccountName = "Li Si"
        bankAccountNo = "6222028888880001"
        bankName = "ICBC Shanghai"
        emergencyContactName = "Li Parent"
        emergencyContactPhone = "13800009999"
        educationProofUrl = "files/edu/li-master.png"
        identityCardFrontUrl = "files/id/li-front.png"
        identityCardBackUrl = "files/id/li-back.png"
        address = "Shanghai Pudong"
        remark = "smoke submit onboarding"
    }
    if ($submit.code -ne 200) {
        throw "Onboarding submit failed: $($submit.message)"
    }
    $submitCode = $submit.code
    $submitStatus = $submit.data.status
}

$adminLogin = Invoke-JsonPost -Uri "$BaseUrl/sys/user/login" -Headers @{} -Body @{
    username = $AdminUsername
    password = $AdminPassword
}
if ($adminLogin.code -ne 200) {
    throw "Admin login failed: $($adminLogin.message)"
}
$adminHeaders = @{ Authorization = $adminLogin.data }

$detailBeforeVerify = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/onboarding/detail/$onboardingId" -Headers $adminHeaders
$verifyCode = 200
$verifyStatus = $detailBeforeVerify.data.status
if ($detailBeforeVerify.data.status -eq "SUBMITTED") {
    $verify = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/onboarding/verify/$onboardingId" -Headers $adminHeaders
    $verifyCode = $verify.code
    $verifyStatus = $verify.data.status
}
$detail = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/onboarding/detail/$onboardingId" -Headers $adminHeaders
$myList = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/onboarding/myList?pageNo=1&pageSize=10" -Headers $candidateHeaders
$list = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/onboarding/list?pageNo=1&pageSize=10" -Headers $adminHeaders

[pscustomobject]@{
    candidateLoginCode = $candidateLogin.code
    submitCode = $submitCode
    onboardingId = $onboardingId
    submitStatus = $submitStatus
    adminLoginCode = $adminLogin.code
    verifyCode = $verifyCode
    verifyStatus = $verifyStatus
    detailCode = $detail.code
    detailStatus = $detail.data.status
    myListCode = $myList.code
    myListCount = $myList.data.records.Count
    listCode = $list.code
    listCount = $list.data.records.Count
} | ConvertTo-Json -Depth 10
