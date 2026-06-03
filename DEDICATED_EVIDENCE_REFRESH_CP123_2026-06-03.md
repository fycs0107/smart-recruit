# Dedicated Evidence Refresh CP-123 (2026-06-03)

## Scope

- Refresh quick-apply duplicate and interview evaluation persistence evidence.

## Evidence

| Check | Result |
| --- | --- |
| Quick apply | `firstApplyCode=200`, `applicationId=100`, `applicationStatus=APPLIED`, `jobPostId=3` |
| Duplicate apply | `duplicateApplyCode=409`, `duplicateMessage=Application already exists.`, `createdInMyList=true` |
| Evaluation create | `evaluateCode=200`, `applicationId=2`, `evaluationId=100`, `technicalScore=88`, `communicationScore=82`, `potentialScore=90` |
| Evaluation readback | `hasAiSuggestion=true`, `detailCode=200`, `latestEvaluationId=100`, `listCode=200`, `listCount=2`, `listedEvaluationFound=true` |
