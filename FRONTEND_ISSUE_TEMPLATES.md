# Frontend Integration Issue Templates

Use these templates during first-round joint testing. Keep reports short, concrete, and reproducible.

## 1) API Contract Mismatch

```text
Type: API Contract Mismatch
Frontend page:
API:
Method:
Request payload/query:
Expected response:
Actual response:
Response code:
Token role used:
Related checklist step:
Screenshot/log:
```

Checklist before filing:

- Re-run `powershell -ExecutionPolicy Bypass -File scripts/api-contract-matrix-smoke.ps1`
- Check `API_CONTRACT_SUMMARY.md`
- Confirm the frontend is calling the documented path and method

## 2) Auth Or Role Permission Issue

```text
Type: Auth / Role Permission
Frontend page:
API:
Role used: Admin / HR / Candidate
Token source:
Expected code: 200 / 401 / 403
Actual code:
Actual message:
Steps to reproduce:
```

Checklist before filing:

- Confirm login token is from `POST /sys/user/login`
- Confirm `Authorization` header is present
- Compare role against `API_ROLE_MATRIX.md`

## 3) Seed Data Or State Issue

```text
Type: Seed / State
API or page:
Seed command used:
Record id involved:
Expected state:
Actual state:
Was full seed reset before test: yes/no
Was edge-case seed overlay applied: yes/no
Steps to reproduce:
```

Checklist before filing:

- Reset baseline seed:
  - `cmd /c "mysql -uroot -p0107 smart_recruit < sql\seed_full_test_data.sql"`
- Re-run the target smoke script
- Use high-range edge records only after applying `sql/seed_contract_edge_cases.sql`

## 4) OCR Or AI Issue

```text
Type: OCR / AI
Frontend page:
API:
File type or input:
Expected behavior:
Actual response code:
Actual message:
DeepSeek reachable from shell: yes/no
DeepSeek reachable from Java: yes/no
OCR file sample name:
```

Checklist before filing:

- Run:
  - `powershell -ExecutionPolicy Bypass -File scripts/ai-health-check.ps1`
  - `powershell -ExecutionPolicy Bypass -File scripts/java-deepseek-connectivity.ps1`
- Expected DeepSeek outage code: `503`
- Expected invalid upload code: `400`
- Expected OCR runtime environment issue code: `500`

## 5) State Machine Issue

```text
Type: State Machine
Module: application / interview schedule / offer / onboarding / HC / talent pool
API:
Current state:
Target state:
Expected result:
Actual response code:
Actual message:
Record id:
Steps to reproduce:
```

Checklist before filing:

- Check current record state before transition
- Confirm transition is allowed by module smoke behavior
- Expected invalid transition code: `409`

## 6) Frontend Display Or Interaction Issue

```text
Type: Frontend Display / Interaction
Page:
Component:
API data involved:
Browser:
Viewport:
Expected display:
Actual display:
Screenshot:
Steps to reproduce:
```

Checklist before filing:

- Include raw API response when display data is wrong
- Include screenshot when layout/interaction is wrong
- Include role and token user when data visibility is wrong

## 7) Minimal Reproduction Commands

```powershell
cmd /c "mysql -uroot -p0107 smart_recruit < sql\seed_full_test_data.sql"
powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/contract-negative-smoke.ps1
```
