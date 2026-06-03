# API Stage 43

## Scope

- Complete CP-56:
  - add a seed reset verification helper
  - apply full seed data on demand
  - verify required accounts and core table minimum counts immediately after reset

## New Artifacts

- `scripts/seed-reset-verify.ps1`
- `scripts/seed-reset-verify-smoke.ps1`

## Commands

Verify current seed state without applying seed:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/seed-reset-verify-smoke.ps1 -ApplySeed 0
```

Apply full seed and verify:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/seed-reset-verify-smoke.ps1 -ApplySeed 1
```

## Assertions

- required accounts:
  - `admin`
  - `hr_lead`
  - `candidate_zhang`
  - `candidate_li`
  - `interviewer_wang`
- core tables:
  - `sys_user`
  - `hr_department`
  - `job_post`
  - `cv_resume`
  - `job_match_record`
  - `biz_application`
  - `biz_application_log`
  - `interview_evaluation`
  - `biz_offer`
  - `biz_onboarding_profile`
  - `biz_hc_request`
  - `biz_interview_schedule`
  - `biz_interview_reminder_log`
  - `biz_talent_pool`
  - `sys_dict`

## Verification

- RED:
  - smoke failed while `scripts/seed-reset-verify.ps1` was missing
- GREEN:
  - `-ApplySeed 0` passed
  - `-ApplySeed 1` passed
  - `checkedTables=15`

