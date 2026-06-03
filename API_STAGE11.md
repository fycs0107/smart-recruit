# API Stage 11

## Scope

- External AI dependency contract hardening.
- Make timeout/unavailable states explicit for clients.

## Changes

### 1) Business Exception Type

- Added `BizException(code, message)` for explicit business code returns.
- `GlobalExceptionHandler` now handles `BizException` separately.

### 2) DeepSeek Failure Code

- `AIResumeUtil` now throws `BizException(503, ...)` when retries are exhausted.
- Affected endpoints:
  - `POST /sys/application/generateCopilot`
  - `POST /sys/interview/evaluate`
  - Any endpoint relying on DeepSeek calls in current chain

### 3) Diagnostics Script

- Added:
  - `scripts/java-deepseek-connectivity.ps1`
- Purpose:
  - Detect Java runtime outbound connectivity to DeepSeek independently from shell checks.

## Client Contract Update

- `code=200`: normal success
- `code=500`: internal/business runtime error
- `code=503`: upstream AI dependency unavailable or timeout after retries

Frontend recommendation:

- For `503`, show "AI service temporarily unavailable, please retry later".
- Keep user-entered data and allow retry operation.
