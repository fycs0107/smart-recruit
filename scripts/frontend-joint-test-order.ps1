param(
    [int]$Step = 0
)

$ErrorActionPreference = "Stop"

$steps = @(
    [pscustomobject]@{
        stepNo = 1
        area = "Login and Session"
        endpoints = @("POST /sys/user/login")
        evidenceCommands = @(
            "powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1"
        )
        successCriteria = @(
            "login returns code=200",
            "token is copied into Authorization header",
            "expired or missing token returns code=401"
        )
        recovery = "Restart backend with scripts/backend-process-guard.ps1 -Restart 1 if guard smoke fails."
    },
    [pscustomobject]@{
        stepNo = 2
        area = "Dashboard Summary"
        endpoints = @("GET /sys/dashboard/summary")
        evidenceCommands = @(
            "powershell -ExecutionPolicy Bypass -File scripts/dashboard-smoke.ps1"
        )
        successCriteria = @(
            "summary returns code=200",
            "frontend displays numeric counts without null crashes"
        )
        recovery = "Run sql/seed_full_test_data.sql if counts look polluted by manual testing."
    },
    [pscustomobject]@{
        stepNo = 3
        area = "Resume OCR and AI Parse"
        endpoints = @(
            "POST /sys/resume/uploadAndParse",
            "GET /sys/resume/myList",
            "GET /sys/resume/poolSearch"
        )
        evidenceCommands = @(
            "powershell -ExecutionPolicy Bypass -File scripts/ai-health-check.ps1"
        )
        successCriteria = @(
            "text/image/PDF upload returns ResultDTO",
            "DeepSeek unavailable cases return documented code=503",
            "parsed resume appears in myList"
        )
        recovery = "Check OCR_SETUP.md and DEEPSEEK_CONNECTIVITY_TROUBLESHOOTING.md before filing an app bug."
    },
    [pscustomobject]@{
        stepNo = 4
        area = "Candidate Job and Apply"
        endpoints = @(
            "GET /sys/job/list",
            "GET /sys/candidate/recommendJobs",
            "POST /sys/candidate/quickApply",
            "GET /sys/application/myList"
        )
        evidenceCommands = @(
            "powershell -ExecutionPolicy Bypass -File scripts/quick-apply-duplicate-smoke.ps1"
        )
        successCriteria = @(
            "candidate can see jobs",
            "quick apply creates application",
            "duplicate apply returns code=409"
        )
        recovery = "Run full seed reset before duplicate-apply tests."
    },
    [pscustomobject]@{
        stepNo = 5
        area = "HR Application Kanban"
        endpoints = @(
            "GET /sys/application/kanban",
            "POST /sys/application/move",
            "GET /sys/application/timeline/{applicationId}",
            "POST /sys/application/generateCopilot"
        )
        evidenceCommands = @(
            "powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1"
        )
        successCriteria = @(
            "HR/Admin can load kanban",
            "move action updates status and timeline",
            "copilot returns code=200 or documented upstream code=503"
        )
        recovery = "Use FRONTEND_TRIAGE_BOARD.md item FE-005 or FE-012 for mismatches."
    },
    [pscustomobject]@{
        stepNo = 6
        area = "Interview Schedule"
        endpoints = @(
            "POST /sys/interview/schedule/create",
            "POST /sys/interview/schedule/confirm/{scheduleId}",
            "POST /sys/interview/schedule/complete/{scheduleId}",
            "GET /sys/interview/schedule/calendar/{scheduleId}"
        )
        evidenceCommands = @(
            "powershell -ExecutionPolicy Bypass -File scripts/interview-schedule-smoke.ps1",
            "powershell -ExecutionPolicy Bypass -File scripts/interview-reminder-smoke.ps1"
        )
        successCriteria = @(
            "schedule create/notify/confirm/complete follows state machine",
            "calendar endpoint returns ICS content"
        )
        recovery = "Reset seed if schedule id=100 has been consumed by manual testing."
    },
    [pscustomobject]@{
        stepNo = 7
        area = "Interview Evaluation"
        endpoints = @(
            "POST /sys/interview/evaluate",
            "GET /sys/interview/detail/{applicationId}",
            "GET /sys/interview/list"
        )
        evidenceCommands = @(
            "powershell -ExecutionPolicy Bypass -File scripts/interview-evaluation-smoke.ps1"
        )
        successCriteria = @(
            "evaluation scores persist",
            "AI suggestion JSON is displayed when available",
            "HR/Admin role guard is enforced"
        )
        recovery = "Use FRONTEND_ISSUE_TEMPLATES.md OCR/AI or API contract template depending on symptom."
    },
    [pscustomobject]@{
        stepNo = 8
        area = "Offer Flow"
        endpoints = @(
            "POST /sys/offer/create",
            "POST /sys/offer/submit/{offerId}",
            "POST /sys/offer/approve/{offerId}",
            "POST /sys/offer/issue/{offerId}",
            "POST /sys/offer/candidateConfirm/{offerId}"
        )
        evidenceCommands = @(
            "powershell -ExecutionPolicy Bypass -File scripts/offer-flow-smoke.ps1"
        )
        successCriteria = @(
            "Offer state machine follows DRAFT -> PENDING_APPROVAL -> APPROVED -> CANDIDATE_PENDING -> CANDIDATE_ACCEPTED",
            "invalid transitions return code=409",
            "candidate acceptance unlocks onboarding"
        )
        recovery = "Run sql/seed_full_test_data.sql before repeating offer state-machine tests."
    },
    [pscustomobject]@{
        stepNo = 9
        area = "Onboarding"
        endpoints = @(
            "POST /sys/onboarding/submit/{offerId}",
            "POST /sys/onboarding/verify/{onboardingId}",
            "GET /sys/onboarding/detailByOffer/{offerId}",
            "GET /sys/onboarding/myList"
        )
        evidenceCommands = @(
            "powershell -ExecutionPolicy Bypass -File scripts/onboarding-smoke.ps1"
        )
        successCriteria = @(
            "candidate can submit onboarding after accepted offer",
            "HR/Admin can verify or reject",
            "candidate ownership checks are enforced"
        )
        recovery = "Re-run offer smoke first if onboarding record is missing."
    },
    [pscustomobject]@{
        stepNo = 10
        area = "Talent Pool"
        endpoints = @(
            "POST /sys/talentPool/upsert",
            "POST /sys/talentPool/move/{poolId}",
            "POST /sys/talentPool/blacklist/{poolId}",
            "GET /sys/talentPool/list"
        )
        evidenceCommands = @(
            "powershell -ExecutionPolicy Bypass -File scripts/talent-pool-smoke.ps1"
        )
        successCriteria = @(
            "pool upsert/move/blacklist/remove flows work",
            "blacklist list and normal list remain consistent"
        )
        recovery = "Use seed reset if manual blacklist toggles make expected counts hard to compare."
    },
    [pscustomobject]@{
        stepNo = 11
        area = "HC Approval"
        endpoints = @(
            "POST /sys/hc/create",
            "POST /sys/hc/submit/{requestId}",
            "POST /sys/hc/approve/{requestId}",
            "POST /sys/hc/reject/{requestId}",
            "GET /sys/hc/list"
        )
        evidenceCommands = @(
            "powershell -ExecutionPolicy Bypass -File scripts/hc-approval-smoke.ps1"
        )
        successCriteria = @(
            "HC approval chain reaches APPROVED",
            "candidate role gets code=403 for HR-only list",
            "non-draft update returns code=409"
        )
        recovery = "Use sql/seed_contract_edge_cases.sql for explicit conflict/permission tests."
    },
    [pscustomobject]@{
        stepNo = 12
        area = "Contract Negative Cases"
        endpoints = @("cross-module negative API contracts")
        evidenceCommands = @(
            "powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1"
        )
        successCriteria = @(
            "bad request returns code=400",
            "forbidden returns code=403",
            "not found returns code=404",
            "conflict returns code=409"
        )
        recovery = "Run scripts/backend-process-guard-smoke.ps1 first if any code unexpectedly regresses."
    }
)

if ($Step -gt 0) {
    $steps = @($steps | Where-Object { $_.stepNo -eq $Step })
}

[pscustomobject]@{
    total = $steps.Count
    generatedAt = (Get-Date).ToString("yyyy-MM-dd HH:mm:ss")
    steps = $steps
} | ConvertTo-Json -Depth 20
