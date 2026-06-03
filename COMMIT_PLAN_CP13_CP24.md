# Commit Plan (CP-13 to CP-24)

This workspace has many accumulated changes. To reduce merge risk, use checkpoint bands.

## Band A: Core Service Refactor + AI Resilience

Includes:

- `AIResumeUtil` resilience and normalization updates
- `InterviewService`, `ResumeMatchService`, `ApplicationCopilotService`
- related controller slimming (`InterviewController`, `CvResumeController`, `ApplicationController`)
- `AI_RELIABILITY.md`

Risk:

- Medium (touches central request path and AI contract)

## Band B: Query Efficiency + Utility Consolidation

Includes:

- `PageRequestUtil`
- `ApplicationQueryService`, `CandidateQueryService`, `JobQueryService`
- list endpoint refactors in controllers
- `sql/smart_recruit_v7_query_index.sql`

Risk:

- Medium (query behavior/pagination)

## Band C: Dashboard Analytics Expansion

Includes:

- `DashboardAnalyticsService`
- dashboard endpoint additions in `DashboardController`
- `API_STAGE12.md` ~ `API_STAGE16.md`

Risk:

- Low/Medium (new endpoints, minimal impact to existing flow)

## Band D: Ops/Runbook/Checkpoint Docs

Includes:

- `SMOKE_TEST.md`, `SMOKE_TEST_RESULT.md`, `CHECKPOINT_LOG.md`
- `DASHBOARD_ANALYTICS_INDEX.md`
- `RUNBOOK_LOCAL_VALIDATION.md`
- `DEEPSEEK_CONNECTIVITY_TROUBLESHOOTING.md`
- `OPS_QUICKSTART.md`
- `CHECKPOINT_SUMMARY_2026-06-01.md`
- `RELEASE_NOTE_CP13_CP23.md`

Risk:

- Low (documentation-only)

## Recommended Commit Order

1. Band A
2. Band B
3. Band C
4. Band D

## Conflict Notes

- Controllers touched across multiple checkpoints; if splitting commits, re-run compile between each band.
- `AIResumeUtil` may conflict with any parallel branch that modified DeepSeek request code.
- Keep SQL migration order documented when sharing with teammates.
