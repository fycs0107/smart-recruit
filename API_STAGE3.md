# API Stage 3 (Application Flow + Department + AI Copilot)

## 1) Department

- `POST /sys/department/create`
  - body:
    - `parentId` (optional, default 0)
    - `name` (required)
    - `managerUserId` (optional)
    - `sortNo` (optional, default 0)

- `POST /sys/department/update/{id}`
  - body: same as create

- `POST /sys/department/delete/{id}`

- `GET /sys/department/list`
  - return flat list ordered by parent + sort

- `GET /sys/department/tree`
  - return hierarchical tree (`children`)

## 2) Application Flow

- `POST /sys/application/apply`
  - body:
    - `resumeId` (required)
    - `jobPostId` (required)
  - behavior:
    - create `biz_application`
    - insert first flow log `APPLIED`

- `GET /sys/application/myList?pageNo=1&pageSize=10&status=APPLIED`
  - return candidate's application list

- `GET /sys/application/kanban?jobPostId={id}`
  - return grouped records by status

- `POST /sys/application/move`
  - body:
    - `applicationId` (required)
    - `targetStatus` (required)
    - `remark` (optional)
  - behavior:
    - status transition + flow log

- `GET /sys/application/timeline/{applicationId}`
  - return transition logs ordered by time

## 3) AI Copilot (Pre-interview)

- `POST /sys/application/generateCopilot`
  - body:
    - `applicationId` (required)
  - behavior:
    - read resume JSON + job info
    - call DeepSeek
    - store result to `biz_application.ai_copilot_data`
  - output JSON format:
    - `radar` object:
      - `skillMatch`
      - `experienceMatch`
      - `communicationRisk`
      - `stabilityRisk`
      - `learningAbility`
    - `questions` array:
      - item: `question`, `intent`

