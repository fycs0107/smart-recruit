param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$Username = "admin",
    [string]$Password = "123456",
    [int]$JobPostId = 2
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

function Move-ApplicationTo {
    param(
        [string]$BaseUrl,
        [hashtable]$Headers,
        [long]$ApplicationId,
        [string]$TargetStatus
    )
    Invoke-JsonPost -Uri "$BaseUrl/sys/application/move" -Headers $Headers -Body @{
        applicationId = $ApplicationId
        targetStatus = $TargetStatus
        remark = "offer flow smoke move"
    }
}

$login = Invoke-JsonPost -Uri "$BaseUrl/sys/user/login" -Headers @{} -Body @{
    username = $Username
    password = $Password
}
if ($login.code -ne 200) {
    throw "Login failed: $($login.message)"
}
$headers = @{ Authorization = $login.data }

$apply = Invoke-JsonPost -Uri "$BaseUrl/sys/candidate/quickApply" -Headers $headers -Body @{
    jobPostId = $JobPostId
}
if ($apply.code -eq 200) {
    $applicationId = $apply.data.id
    $currentStatus = $apply.data.status
} else {
    $mine = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/application/myList?pageNo=1&pageSize=50" -Headers $headers
    $existing = $mine.data.records | Where-Object { $_.jobPostId -eq $JobPostId } | Select-Object -First 1
    if ($null -eq $existing) {
        throw "Quick apply failed: $($apply.message)"
    }
    $applicationId = $existing.id
    $currentStatus = $existing.status
}

if ($currentStatus -eq "APPLIED") {
    $m1 = Move-ApplicationTo -BaseUrl $BaseUrl -Headers $headers -ApplicationId $applicationId -TargetStatus "SCREENING"
    $currentStatus = $m1.data.status
}
if ($currentStatus -eq "SCREENING") {
    $m2 = Move-ApplicationTo -BaseUrl $BaseUrl -Headers $headers -ApplicationId $applicationId -TargetStatus "INTERVIEW"
    $currentStatus = $m2.data.status
}
if ($currentStatus -eq "INTERVIEW") {
    $m3 = Move-ApplicationTo -BaseUrl $BaseUrl -Headers $headers -ApplicationId $applicationId -TargetStatus "OFFERED"
    $currentStatus = $m3.data.status
}
if ($currentStatus -ne "OFFERED") {
    throw "Application is not in OFFERED status: $currentStatus"
}

$createOffer = Invoke-JsonPost -Uri "$BaseUrl/sys/offer/create" -Headers $headers -Body @{
    applicationId = $applicationId
    offerTitle = "Offer-$([DateTimeOffset]::Now.ToUnixTimeSeconds())"
    offerContent = "Backend offer package"
    salaryMonthly = 35000
    expectedOnboardDate = "2026-07-01"
    remark = "offer smoke"
}
if ($createOffer.code -eq 200) {
    $offerId = $createOffer.data.id
    $reusedExistingOffer = $false
} elseif ($createOffer.code -eq 409 -and $createOffer.message -like "*Offer already exists*") {
    $offerList = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/offer/list?jobPostId=$JobPostId&pageNo=1&pageSize=50" -Headers $headers
    $existingOffer = $offerList.data.records | Where-Object { $_.applicationId -eq $applicationId } | Select-Object -First 1
    if ($null -eq $existingOffer) {
        throw "Create offer failed and existing offer was not found for applicationId=$applicationId."
    }
    $offerId = $existingOffer.id
    $reusedExistingOffer = $true
} else {
    throw "Create offer failed: $($createOffer.message)"
}

$detailBeforeFlow = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/offer/detail/$offerId" -Headers $headers
$currentOfferStatus = $detailBeforeFlow.data.status

if ($currentOfferStatus -eq "DRAFT") {
    $submit = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/offer/submit/$offerId" -Headers $headers
    $currentOfferStatus = $submit.data.status
} else {
    $submit = [pscustomobject]@{ code = 200; data = @{ status = $currentOfferStatus } }
}

if ($currentOfferStatus -eq "PENDING_APPROVAL") {
    $approve = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/offer/approve/$offerId" -Headers $headers
    $currentOfferStatus = $approve.data.status
} else {
    $approve = [pscustomobject]@{ code = 200; data = @{ status = $currentOfferStatus } }
}

if ($currentOfferStatus -eq "APPROVED") {
    $issue = Invoke-RestMethod -Method Post -Uri "$BaseUrl/sys/offer/issue/$offerId" -Headers $headers
    $currentOfferStatus = $issue.data.status
} else {
    $issue = [pscustomobject]@{ code = 200; data = @{ status = $currentOfferStatus } }
}

if ($currentOfferStatus -eq "CANDIDATE_PENDING") {
    $confirm = Invoke-JsonPost -Uri "$BaseUrl/sys/offer/candidateConfirm/$offerId" -Headers $headers -Body @{
        accept = 1
        remark = "accept by smoke"
    }
    $currentOfferStatus = $confirm.data.status
} elseif ($currentOfferStatus -eq "CANDIDATE_ACCEPTED") {
    $confirm = [pscustomobject]@{ code = 200; data = @{ status = $currentOfferStatus } }
} else {
    throw "Offer flow smoke cannot advance offerId=$offerId from status=$currentOfferStatus."
}

$detail = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/offer/detail/$offerId" -Headers $headers
$myList = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/offer/myList?pageNo=1&pageSize=5" -Headers $headers
$list = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/offer/list?pageNo=1&pageSize=5" -Headers $headers

[pscustomobject]@{
    loginCode = $login.code
    reusedExistingOffer = $reusedExistingOffer
    jobPostId = $JobPostId
    applicationId = $applicationId
    applicationStatus = $currentStatus
    createOfferCode = $createOffer.code
    submitCode = $submit.code
    submitStatus = $submit.data.status
    approveCode = $approve.code
    approveStatus = $approve.data.status
    issueCode = $issue.code
    issueStatus = $issue.data.status
    confirmCode = $confirm.code
    confirmStatus = $confirm.data.status
    detailCode = $detail.code
    myListCode = $myList.code
    myListCount = $myList.data.records.Count
    listCode = $list.code
    listCount = $list.data.records.Count
} | ConvertTo-Json -Depth 10
