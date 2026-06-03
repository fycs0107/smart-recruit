# API Error Code Spec

## Scope

This document defines the unified response-code contract for all backend APIs.

Response envelope:

- `code`: integer business/http-like code
- `message`: human-readable message
- `data`: payload or `null`

## Code Map

- `200` success
- `400` bad request / validation failure
- `401` unauthorized (missing/invalid/expired token, login auth fail)
- `403` forbidden (role/permission denied)
- `404` not found
- `409` conflict (duplicate/existing resource conflict)
- `500` internal server error
- `503` external dependency unavailable (e.g. DeepSeek downstream failure)

## Normalization Rules

1. Controllers should return `ResultDTO.success(...)` for successful requests.
2. Controller-side parameter checks should return `ResultDTO.error(...)` (defaults to `400`).
3. Authentication and permission failures should throw `BizException` with:
   - `401` for auth failures
   - `403` for permission failures
4. Service-layer business failures should prefer clear runtime messages; global exception handler maps messages into standardized error codes.
5. Unknown/unhandled exceptions are normalized to `500`.

## Implemented in CP-39

- Added `ApiErrorCode` constants.
- `ResultDTO.error(String)` default changed from `500` to `400`.
- `AuthInterceptor` now throws `BizException(401, ...)`.
- `PermissionGuard` now throws `BizException(403, ...)`.
- `GlobalExceptionHandler` runtime exception mapping now resolves codes by message semantics.
