# API Stage 19

## Scope

- Close Module-3 gap for C-end:
  - add candidate-side Top-N recommended jobs API.

## New API

- `GET /sys/candidate/recommendJobs?limit=10`
  - Auth: logged-in candidate
  - Limit range: `1..20` (default `10`)
  - Logic:
    - use candidate latest resume (`cv_resume`) as recommendation profile
    - extract skill tokens from `coreSkills` + `aiParsedJson.coreSkills`
    - only evaluate `OPEN` jobs
    - score jobs by:
      - skill token overlap
      - title/skill textual relevance
      - urgent flag bonus
      - already-applied penalty
    - return top-N sorted list
  - Response payload:
    - `resumeId`
    - `skillTokens`
    - `totalCandidates`
    - `records[]` with:
      - job base fields (`id/title/description/requiredSkills/status/urgentFlag/createTime`)
      - `recommendScore` (`0-100`)
      - `reason`
      - `hitSkills`
      - applied status snapshot (`applied/applicationId/applicationStatus`)

## Verification

- compile:
  - `mvnw.cmd -q -DskipTests compile` (JDK17) passed
- endpoint check:
  - `GET /sys/candidate/recommendJobs?limit=5` -> `code=200`
  - response includes ordered `records` with `recommendScore`
- integrated smoke:
  - `scripts/lifecycle-dict-pool-smoke.ps1` now covers `recommendJobs` and passed
