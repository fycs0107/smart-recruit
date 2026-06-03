# API Stage 4 (Interview Evaluation + Dashboard)

## 1) Interview Evaluation

- `POST /sys/interview/evaluate`
  - body:
    - `applicationId` (required)
    - `technicalScore` (0-100)
    - `communicationScore` (0-100)
    - `potentialScore` (0-100)
    - `riskNotes`
    - `overallComment`
  - behavior:
    - save interviewer score
    - generate `aiSuggestionJson` by DeepSeek

- `GET /sys/interview/detail/{applicationId}`
  - return:
    - application info
    - latest evaluation
    - resume core skills
    - job title

- `GET /sys/interview/list?applicationId={id}`
  - return all evaluations for one application

## 2) Dashboard

- `GET /sys/dashboard/summary`
  - return:
    - `resumeCount`
    - `jobPostCount`
    - `applicationCount`
    - `matchRecordCount`
    - `avgMatchScore`
    - `statusStats`

