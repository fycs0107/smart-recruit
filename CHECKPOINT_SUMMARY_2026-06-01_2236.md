# Checkpoint Summary (CP-40)

## Scope
- API contract hardening phase-2: replace ad-hoc `RuntimeException` with typed `BizException` in service-layer business flows.

## Changed files
- `API_STAGE27.md`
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
- `CHECKPOINT_LOG.md`
- `SMOKE_TEST_RESULT.md`
- `API_PROGRESS.md`

## Result
- Service package business exception semantics now explicitly use `400/403/404/409`.
- Service package no longer contains `throw new RuntimeException(...)` business throws.
- Full regression remains green.

## Verification
- `mvnw.cmd -q -DskipTests compile`: passed
- `powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1`: passed (`total=7`, `passed=7`)

## Next checkpoint
- CP-41: normalize `AIResumeUtil` runtime exceptions to typed `BizException` and align external dependency error codes.
