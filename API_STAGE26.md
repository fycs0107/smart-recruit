# API Stage 26

## Scope

- Complete CP-39:
  - API contract audit
  - role matrix documentation
  - error-code normalization pass

## Code-Level Changes

- Added `ApiErrorCode` constants:
  - `src/main/java/com/fycs/smartrecruit/common/ApiErrorCode.java`
- Updated `ResultDTO` default error semantics:
  - `ResultDTO.error(String)` now defaults to `400` (request/business validation error)
- Permission and auth normalization:
  - `PermissionGuard` throws `BizException(403, ...)`
  - `AuthInterceptor` throws `BizException(401, ...)`
- Runtime exception code mapping:
  - `GlobalExceptionHandler` maps common runtime message patterns to:
    - `400/401/403/404/409/503/500`
- Login contract cleanup:
  - `SysUserController` validates login payload and returns standardized `400/401`.

## New Contract Docs

- `API_ERROR_CODE_SPEC.md`
- `API_ROLE_MATRIX.md`

## Verification

- compile:
  - `mvnw.cmd -q -DskipTests compile` (JDK17)
- full regression:
  - `powershell -ExecutionPolicy Bypass -File scripts/full-regression-smoke.ps1`
  - result: `total=7`, `passed=7`
