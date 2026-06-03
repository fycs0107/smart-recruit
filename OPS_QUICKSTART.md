# Ops Quickstart (Smart Recruit)

This page is the fastest entry point for local operation, validation, and recovery.

## 1) Startup Baseline

1. Use Java 17
2. Start Redis (`localhost:6379`)
3. Start Spring Boot (`localhost:8080`)

Reference: [BUILD_NOTES.md](D:/bigdata/smart-recruit/BUILD_NOTES.md)

## 2) Compile

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-17'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
cmd /c mvnw.cmd -q -DskipTests compile
```

## 3) Validation Sequence

1. Core smoke (internal chain):
   - `powershell -ExecutionPolicy Bypass -File scripts/smoke-test-core.ps1`
2. AI shell check:
   - `powershell -ExecutionPolicy Bypass -File scripts/ai-health-check.ps1`
3. AI Java runtime check:
   - `powershell -ExecutionPolicy Bypass -File scripts/java-deepseek-connectivity.ps1`
4. Full smoke (includes AI chain):
   - `powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1`

Reference: [RUNBOOK_LOCAL_VALIDATION.md](D:/bigdata/smart-recruit/RUNBOOK_LOCAL_VALIDATION.md)

## 4) Analytics API Map

Reference: [DASHBOARD_ANALYTICS_INDEX.md](D:/bigdata/smart-recruit/DASHBOARD_ANALYTICS_INDEX.md)

## 5) AI Connectivity Troubleshooting

Reference: [DEEPSEEK_CONNECTIVITY_TROUBLESHOOTING.md](D:/bigdata/smart-recruit/DEEPSEEK_CONNECTIVITY_TROUBLESHOOTING.md)

## 6) Recovery / Resume Development

- Checkpoint ledger:
  - [CHECKPOINT_LOG.md](D:/bigdata/smart-recruit/CHECKPOINT_LOG.md)
- Today summary:
  - [CHECKPOINT_SUMMARY_2026-06-01.md](D:/bigdata/smart-recruit/CHECKPOINT_SUMMARY_2026-06-01.md)
- Resume command:
  - `继续上次检查点 CP-xx`
