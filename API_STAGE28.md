# API Stage 28

## Scope

- Complete CP-41:
  - API contract hardening phase-3
  - normalize `AIResumeUtil` utility exceptions to typed `BizException`
  - unify OCR/PDF/DeepSeek error semantics with explicit codes

## Code-Level Changes

- Updated utility:
  - `src/main/java/com/fycs/smartrecruit/utils/AIResumeUtil.java`

- Normalized error mapping:
  - `400 BAD_REQUEST`:
    - unsupported upload type
    - missing DeepSeek API config
    - unreadable/invalid image or PDF content
  - `503 EXTERNAL_DEPENDENCY_ERROR`:
    - DeepSeek non-2xx responses
    - DeepSeek payload/contract anomalies
    - DeepSeek explicit error object responses
  - `500 INTERNAL_ERROR`:
    - OCR engine/runtime internal failures (e.g. traineddata/runtime environment issues)

- Current status:
  - project code no longer contains ad-hoc `throw new RuntimeException(...)` business throws.

## Verification

- compile:
  - `mvnw.cmd -q -DskipTests compile` (JDK17)
  - result: passed

- full regression:
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1`
  - result: `total=7`, `passed=7`
