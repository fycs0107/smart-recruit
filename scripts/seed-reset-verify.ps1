param(
    [string]$DbUser = "root",
    [string]$DbPassword = "0107",
    [string]$DbName = "smart_recruit",
    [int]$ApplySeed = 1,
    [string]$SeedFile = "sql\seed_full_test_data.sql"
)

$ErrorActionPreference = "Stop"

function Invoke-MysqlScalar {
    param([string]$Sql)
    $prevErrorActionPreference = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    $raw = & mysql "-u$DbUser" "-p$DbPassword" "-N" "-B" $DbName "-e" $Sql 2>$null
    $exitCode = $LASTEXITCODE
    $ErrorActionPreference = $prevErrorActionPreference
    if ($exitCode -ne 0) {
        throw "MySQL scalar query failed: $Sql"
    }
    $line = ($raw | Select-Object -First 1)
    if ([string]::IsNullOrWhiteSpace($line)) {
        return 0
    }
    return [int]$line
}

if ($ApplySeed -eq 1) {
    if (-not (Test-Path $SeedFile)) {
        throw "Seed file not found: $SeedFile"
    }
    $prevErrorActionPreference = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    cmd /c "mysql -u$DbUser -p$DbPassword $DbName < `"$SeedFile`" 2>NUL" | Out-Null
    $seedExitCode = $LASTEXITCODE
    $ErrorActionPreference = $prevErrorActionPreference
    if ($seedExitCode -ne 0) {
        throw "Seed reset failed with exit code $seedExitCode."
    }
}

$requiredAccountCount = Invoke-MysqlScalar -Sql "select count(*) from sys_user where username in ('admin','hr_lead','candidate_zhang','candidate_li','interviewer_wang');"
$requiredAccountsPresent = $requiredAccountCount -eq 5

$expectations = @(
    @{ table = "sys_user"; minimum = 5 },
    @{ table = "hr_department"; minimum = 4 },
    @{ table = "job_post"; minimum = 4 },
    @{ table = "cv_resume"; minimum = 2 },
    @{ table = "job_match_record"; minimum = 2 },
    @{ table = "biz_application"; minimum = 4 },
    @{ table = "biz_application_log"; minimum = 4 },
    @{ table = "interview_evaluation"; minimum = 2 },
    @{ table = "biz_offer"; minimum = 1 },
    @{ table = "biz_onboarding_profile"; minimum = 1 },
    @{ table = "biz_hc_request"; minimum = 2 },
    @{ table = "biz_interview_schedule"; minimum = 2 },
    @{ table = "biz_interview_reminder_log"; minimum = 2 },
    @{ table = "biz_talent_pool"; minimum = 2 },
    @{ table = "sys_dict"; minimum = 19 }
)

$tableCounts = @()
foreach ($item in $expectations) {
    $count = Invoke-MysqlScalar -Sql "select count(*) from $($item.table);"
    $tableCounts += [pscustomobject]@{
        table = $item.table
        count = $count
        minimum = [int]$item.minimum
        ok = $count -ge [int]$item.minimum
    }
}

$coreTablesReady = (($tableCounts | Where-Object { -not $_.ok }).Count -eq 0)

[pscustomobject]@{
    ok = ($requiredAccountsPresent -and $coreTablesReady)
    applySeed = $ApplySeed
    seedFile = $SeedFile
    dbName = $DbName
    requiredAccountCount = $requiredAccountCount
    requiredAccountsPresent = $requiredAccountsPresent
    coreTablesReady = $coreTablesReady
    tableCounts = $tableCounts
} | ConvertTo-Json -Depth 20
