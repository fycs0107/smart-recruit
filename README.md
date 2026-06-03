# Smart Recruit Backend Handoff

This project is a Spring Boot backend for smart recruiting, including login, resume OCR/AI parsing, job posts, application flow, interview, offer, onboarding, HC, talent pool, dashboard, and contract smoke tooling.

## Delivery Files

- `smart_recruit_full_2026-06-03.sql`
  - Full MySQL export for the `smart_recruit` database, including table structures and current test data.
- `smart_recruit_backend_postman_collection.json`
  - Postman Collection with login and representative protected API calls.
- `tessdata/chi_sim.traineddata`
- `tessdata/eng.traineddata`
  - OCR language data that must be kept and referenced by absolute path.
- `API_CONTRACT_SUMMARY.md`
  - Generated API contract summary for all backend endpoints.

## Required Local Environment

- JDK 17
- MySQL 8.x
- Redis, running in the background before starting the backend
- Maven wrapper from this repo: `mvnw.cmd`
- Optional IDE: IntelliJ IDEA with Maven import

## Database Setup

1. Create/import the database from the exported SQL:

```powershell
cmd /c "mysql -uroot -p < smart_recruit_full_2026-06-03.sql"
```

2. Confirm `src/main/resources/application.properties` matches your local MySQL account:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smart_recruit?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=your-local-password
```

Seed users in the exported data:

| Role | Username | Password |
| --- | --- | --- |
| Admin | `admin` | `123456` |
| HR | `hr_lead` | `123456` |
| Candidate | `candidate_zhang` | `123456` |
| Candidate | `candidate_li` | `123456` |

## Redis Setup

Redis must be running before login because tokens are stored under `login_token:<userId>`.

Default config:

```properties
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.password=
spring.data.redis.database=0
```

## OCR Setup

The handoff package includes:

- `tessdata/chi_sim.traineddata`
- `tessdata/eng.traineddata`

Each developer must update `src/main/resources/application.properties` to point to their own absolute tessdata directory. Do not leave it as a relative path.

Example:

```properties
resume.ocr.tessdata-path=D:/bigdata/smart-recruit/tessdata
resume.ocr.language=chi_sim+eng
resume.ocr.psm=11
resume.ocr.scale-factor=1.8
```

## DeepSeek AI Key

Resume parsing calls DeepSeek. Fill the key locally before using `/sys/resume/uploadAndParse`.

Recommended:

```powershell
$env:DEEPSEEK_API_KEY="your_deepseek_key"
```

Or edit:

```properties
ai.deepseek.api-key=your_deepseek_key
ai.deepseek.api-url=https://api.deepseek.com/v1/chat/completions
```

## Start Backend

Compile:

```powershell
cmd /c mvnw.cmd -q -DskipTests compile
```

Run:

```powershell
cmd /c mvnw.cmd spring-boot:run
```

Default base URL:

```text
http://localhost:8080
```

## API Calling Rules

Login is public:

```http
POST /sys/user/login
Content-Type: application/json
```

Body:

```json
{
  "username": "admin",
  "password": "123456"
}
```

The response `data` is the JWT token.

Important: except `/sys/user/login`, every business API must include this header:

```http
Authorization: Bearer <token>
```

Resume upload and parse:

```http
POST /sys/resume/uploadAndParse
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Form-data:

| Key | Type | Required | Description |
| --- | --- | --- | --- |
| `file` | File | yes | PDF/JPG/JPEG/PNG resume file |

## Postman

Import `smart_recruit_backend_postman_collection.json`.

1. Run `Auth - Login`.
2. The test script saves `data` into collection variable `token`.
3. Run protected requests. They already include `Authorization: Bearer {{token}}`.

## Useful Verification Commands

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1
powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/quick-apply-duplicate-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/interview-evaluation-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1 -IncludeNegativeContract 1
```

Full endpoint contract:

- `API_CONTRACT_SUMMARY.md`
- `API_CONTRACT_SNAPSHOT.json`
