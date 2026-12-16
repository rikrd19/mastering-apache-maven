# Lab 21 — Commands Reference

All commands are executed from the repository root. Define the project path helper:

```bash
PROJECT="21-maven-build-quality/maven-projects/build-quality"
```

> **Java 21 requirement:** `maven-enforcer-plugin` enforces Java `[21,22)`. If your shell defaults to another JDK, export `JAVA_HOME` for Java 21 first:
>
> ```bash
> export JAVA_HOME="/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home"
> export PATH="$JAVA_HOME/bin:$PATH"
> ```

## 1. Run the Full Quality Verification Lifecycle

Execute Enforcer (`validate`), compilation, JUnit 5 tests (`CalculatorTest`), Checkstyle (`verify`), and SpotBugs (`verify`):

```bash
./mvnw -f "$PROJECT/pom.xml" clean verify
```

Expected result:

- Enforcer rules pass (`requireMavenVersion`, `requireJavaVersion`, `dependencyConvergence`, `banDuplicatePomDependencyVersions`).
- `CalculatorTest` passes (`Tests run: 5, Failures: 0, Errors: 0, Skipped: 0`).
- Checkstyle reports `0` violations across main and test sources.
- SpotBugs reports `0` defects after fixing `HE_EQUALS_USE_HASHCODE` in `SpotBugsProbe.java`.
- Final status: `BUILD SUCCESS`.

## 2. Run Individual Quality Plugins

### Enforcer only

```bash
./mvnw -f "$PROJECT/pom.xml" enforcer:enforce
```

### Checkstyle only

```bash
./mvnw -f "$PROJECT/pom.xml" checkstyle:check
```

### SpotBugs check only (requires compiled classes)

```bash
./mvnw -f "$PROJECT/pom.xml" test-compile spotbugs:check
```

## 3. Generate Visual SpotBugs HTML Report

Generate the HTML report under `target/site/spotbugs.html` (in addition to `target/spotbugsXml.xml` and `target/checkstyle-result.xml`):

```bash
./mvnw -f "$PROJECT/pom.xml" clean verify spotbugs:spotbugs
```

Open the HTML report on macOS:

```bash
open "$PROJECT/target/site/spotbugs.html"
```

## 4. Inspect Generated Report Files

List all quality report artifacts generated under `target/`:

```bash
find "$PROJECT/target" -maxdepth 2 \( -name "*spotbugs*" -o -name "*checkstyle*" \) | sort
```

Expected files:

```text
target/checkstyle-cachefile
target/checkstyle-checker.xml
target/checkstyle-result.xml
target/site/spotbugs.html
target/spotbugsXml.xml
```

Inspect Checkstyle XML output directly:

```bash
cat "$PROJECT/target/checkstyle-result.xml"
```

## 5. Run the Sample Application

```bash
./mvnw -f "$PROJECT/pom.xml" compile exec:java -Dexec.mainClass="com.example.quality.App"
```

## 6. Verify Source Tree and `.gitignore` Protection

Confirm the source layout:

```bash
find "$PROJECT/src" -type f | sort
```

Confirm that Git ignores `target/` and all generated reports:

```bash
git check-ignore -v "$PROJECT/target"
```

Expected output:

```text
.gitignore:2:**/target/	21-maven-build-quality/maven-projects/build-quality/target
```
