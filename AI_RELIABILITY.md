# AI Reliability Notes

This document records the resilience guardrails for DeepSeek calls in the current codebase.

## Scope

- File: `src/main/java/com/fycs/smartrecruit/utils/AIResumeUtil.java`
- Model: `deepseek-chat`
- Timeout: `30000ms`

## Request Hardening

- All DeepSeek calls now use one shared request path: `requestDeepSeekContent(...)`.
- Guardrails added before and after request:
  - reject blank `api-key` / `api-url`
  - verify HTTP status is `2xx`
  - parse response body JSON safely
  - detect and throw on DeepSeek `error` payload
  - ensure `choices[0].message.content` exists
  - strip Markdown code fences from model output

## JSON Normalization Policy

The service now enforces output contracts before returning to controller/business logic:

- Resume Parse (`callDeepSeekToParse`)
  - always returns keys: `name`, `phone`, `education`, `recentCompany`, `coreSkills`
  - missing scalar fields default to `Not provided`
  - `coreSkills` always normalized to string array

- Match Score (`callDeepSeekToMatchScore`)
  - always returns exactly: `score`, `evaluation`
  - `score` clamped to `0~100`
  - `evaluation` defaults when missing and truncated to 100 chars

- Application Copilot (`callDeepSeekToGenerateCopilot`)
  - always returns: `radar`, `questions`
  - `radar` contains normalized integer scores `0~100`
  - `questions` always outputs 5 items with `question` + `intent`
  - missing or malformed questions are backfilled with defaults

- Interview Suggestion (`callDeepSeekToGenerateInterviewSuggestion`)
  - always returns: `hiringSuggestion`, `strengths`, `risks`, `nextStep`
  - `hiringSuggestion` normalized to `HIRE|HOLD|REJECT` (fallback `HOLD`)
  - `strengths` / `risks` normalized to arrays with fallback values
  - `nextStep` defaulted when missing and truncated to 60 chars

## Why This Matters

- Reduces random production failures caused by malformed model output.
- Keeps controller/service code focused on business flow instead of ad hoc JSON repair.
- Makes smoke tests more stable for `/sys/application/generateCopilot` and `/sys/interview/evaluate`.

## Verification

- Compile: `mvnw.cmd -q -DskipTests compile` (JDK 17)
- Smoke: `powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1`
