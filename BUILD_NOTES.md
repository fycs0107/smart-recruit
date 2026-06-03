# Build Notes

## Maven Wrapper Fix

`mvnw.cmd` previously failed before Maven started:

```text
Cannot index into a null array
Cannot start maven from wrapper
```

The wrapper script was patched to handle a normal non-symlink `.m2` directory whose `Target` is null.

## Java Version

Project target is Java 17. The machine default Java is JDK 24, which caused Lombok compiler failure:

```text
java.lang.ExceptionInInitializerError: com.sun.tools.javac.code.TypeTag :: UNKNOWN
```

Use JDK 17 for this project:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-17'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
cmd /c mvnw.cmd -DskipTests compile
```

## Current Compile Result

```powershell
cmd /c mvnw.cmd -q -DskipTests compile
```

Result: compile passed with JDK 17.
- API docs and smoke checklist were updated.

## DeepSeek Connectivity Check

When `/sys/application/generateCopilot` or `/sys/interview/evaluate` fails with external timeout,
run this quick check first:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/ai-health-check.ps1
```

The script reads `ai.deepseek.api-url` and `ai.deepseek.api-key` from `application.properties`
unless you pass them explicitly.
