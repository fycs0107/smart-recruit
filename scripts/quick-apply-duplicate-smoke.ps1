param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$Username = "candidate_zhang",
    [string]$Password = "123456",
    [int]$JobPostId = 3,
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
    throw "Candidate login failed: $($login.message)"
}
$headers = @{ Authorization = $login.data }

$jobs = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/candidate/jobs?pageNo=1&pageSize=10" -Headers $headers
if ($jobs.code -ne 200) {
    throw "Candidate jobs expected code=200 but got code=$($jobs.code), message=$($jobs.message)"
}
$recommend = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/candidate/recommendJobs?limit=5" -Headers $headers
if ($recommend.code -ne 200) {
    throw "Candidate recommendJobs expected code=200 but got code=$($recommend.code), message=$($recommend.message)"
}

$firstApply = Invoke-JsonPost -Uri "$BaseUrl/sys/candidate/quickApply" -Headers $headers -Body @{
    jobPostId = $JobPostId
}
if ($firstApply.code -ne 200) {
    throw "First quick apply expected code=200 but got code=$($firstApply.code), message=$($firstApply.message)"
}

$duplicateApply = Invoke-JsonPost -Uri "$BaseUrl/sys/candidate/quickApply" -Headers $headers -Body @{
    jobPostId = $JobPostId
}
if ($duplicateApply.code -ne 409) {
    throw "Duplicate quick apply expected code=409 but got code=$($duplicateApply.code), message=$($duplicateApply.message)"
}

$myList = Invoke-RestMethod -Method Get -Uri "$BaseUrl/sys/application/myList?pageNo=1&pageSize=20" -Headers $headers
if ($myList.code -ne 200) {
    throw "Candidate myList expected code=200 but got code=$($myList.code), message=$($myList.message)"
}
$created = $myList.data.records | Where-Object { $_.id -eq $firstApply.data.id } | Select-Object -First 1
if ($null -eq $created) {
    throw "Created application id=$($firstApply.data.id) was not found in myList."
}

[pscustomobject]@{
    ok = $true
    loginCode = $login.code
    jobsCode = $jobs.code
    recommendCode = $recommend.code
    jobPostId = $JobPostId
    firstApplyCode = $firstApply.code
    applicationId = $firstApply.data.id
    applicationStatus = $firstApply.data.status
    duplicateApplyCode = $duplicateApply.code
    duplicateMessage = $duplicateApply.message
    myListCode = $myList.code
    createdInMyList = $true
} | ConvertTo-Json -Depth 10
