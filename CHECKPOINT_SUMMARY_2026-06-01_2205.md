# Checkpoint Summary (2026-06-01 22:05 +08:00)

This summary captures CP-35 to CP-37 delivery.

## Completed

- CP-35: HC request + multi-level approval workflow
- CP-36: onboarding registration closure after offer acceptance
- CP-37: interview scheduling advanced features (reminders + calendar export)

## Recovery Assets

- Schema migrations:
  - `sql/smart_recruit_v12_hc_request.sql`
  - `sql/smart_recruit_v13_onboarding_profile.sql`
  - `sql/smart_recruit_v14_interview_reminder.sql`
- Full seed:
  - `sql/seed_full_test_data.sql`
- API docs:
  - `API_STAGE23.md`
  - `API_STAGE24.md`
  - `API_STAGE25.md`
- Smoke scripts:
  - `scripts/hc-approval-smoke.ps1`
  - `scripts/onboarding-smoke.ps1`
  - `scripts/interview-reminder-smoke.ps1`

## Verification

- compile: passed
- HC smoke: passed
- onboarding smoke: passed
- reminder smoke: passed
- core/offer/talent/schedule regression smokes: passed

## Resume Command

- `继续上次检查点 CP-38`
