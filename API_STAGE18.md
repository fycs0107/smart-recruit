# API Stage 18

## Scope

- Close Module-9/10/7 core gaps:
  - job lifecycle status + urgent control
  - HR-side resume pool reverse search
  - dynamic dictionary CRUD + Redis cache
- Harden SQL upgrade path for legacy `sys_dict` schema.

## SQL / Migration

- `sql/smart_recruit_v8_lifecycle_dict.sql`
  - adds/aligns `job_post.status`, `job_post.urgent_flag`, `job_post.update_time`
  - creates/aligns `sys_dict` to new schema (`dict_code`, `dict_label`, `sort_no`, `enabled`, `remark`, timestamps)
  - legacy bridge:
    - migrates old `dict_key/dict_value/sort_order` data
    - drops old columns
    - drops old unique index `uk_type_key`
    - enforces new unique key `uk_dict_type_code(dict_type, dict_code)`
    - adds `idx_dict_type_enabled_sort`
- `sql/seed_sys_dict.sql`
  - seed: `education_level`, `job_status`.

## New/Updated APIs

### 1) Job Lifecycle

- `POST /sys/job/changeStatus/{id}?status=OPEN|PAUSED|OFFLINE` (HR/Admin)
  - updates explicit job lifecycle status.
- `POST /sys/job/markUrgent/{id}?urgent=0|1` (HR/Admin)
  - updates urgent flag.
- `GET /sys/job/list`
  - new query filters:
    - `status` (optional)
    - `urgentOnly=1` (optional)
  - default ordering: urgent first, then create time desc.

### 2) Candidate-Side Visibility Rule

- `GET /sys/candidate/jobs`
  - only returns `OPEN` jobs.
  - urgent jobs ranked first.
- `GET /sys/candidate/jobDetail/{id}`
  - returns not found semantics for non-`OPEN` jobs.

### 3) Application Submission Rule

- `POST /sys/candidate/quickApply`
  - now rejects non-`OPEN` jobs.

### 4) Resume Pool Reverse Search (HR/Admin)

- `GET /sys/resume/poolSearch`
  - query params:
    - `keyword` (optional)
    - `skill` (optional)
    - `education` (optional)
    - `recentCompany` (optional)
    - `pageNo`, `pageSize`
  - returns parsed summary fields + latest application status snapshot.

### 5) Dictionary Service

- `GET /sys/dict/items?dictType=...`
- `POST /sys/dict/create`
- `POST /sys/dict/update/{id}`
- `POST /sys/dict/delete/{id}`
- `POST /sys/dict/refresh/{dictType}`

Cache contract:

- key pattern: `sys:dict:{dictType}`
- TTL: 12 hours
- write operations evict or refresh cache.

## Verification

- `mvnw.cmd -q -DskipTests compile`: passed.
- `powershell -ExecutionPolicy Bypass -File scripts/lifecycle-dict-pool-smoke.ps1`: passed.
