# API Stage 27

## Scope

- Complete CP-40:
  - API contract hardening phase-2
  - replace ad-hoc `RuntimeException` with typed `BizException` in core business services
  - keep message text stable while making error code explicit

## Code-Level Changes

- Service exception normalization (explicit `ApiErrorCode`):
  - `src/main/java/com/fycs/smartrecruit/service/HcRequestService.java`
  - `src/main/java/com/fycs/smartrecruit/service/OfferService.java`
  - `src/main/java/com/fycs/smartrecruit/service/OnboardingService.java`
  - `src/main/java/com/fycs/smartrecruit/service/InterviewScheduleService.java`
  - `src/main/java/com/fycs/smartrecruit/service/ApplicationFlowService.java`
  - `src/main/java/com/fycs/smartrecruit/service/TalentPoolService.java`
  - `src/main/java/com/fycs/smartrecruit/service/InterviewService.java`
  - `src/main/java/com/fycs/smartrecruit/service/ResumeMatchService.java`
  - `src/main/java/com/fycs/smartrecruit/service/DictService.java`
  - `src/main/java/com/fycs/smartrecruit/service/ApplicationCopilotService.java`

- Current status:
  - `service` package no longer uses `throw new RuntimeException(...)` for business flows.
  - `AIResumeUtil` still keeps utility-level runtime throws (to be normalized in next phase).

## Verification

- compile:
  - `mvnw.cmd -q -DskipTests compile` (JDK17)
  - result: passed

- full regression:
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1`
  - result: `total=7`, `passed=7`
