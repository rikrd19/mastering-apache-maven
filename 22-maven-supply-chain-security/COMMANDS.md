# Lab 22 — Commands Reference

All commands are executed from the repository root. Define the project path helper:

```bash
PROJECT="22-maven-supply-chain-security/maven-projects/supply-chain-project"
```

> **Java 21 requirement:** `maven-enforcer-plugin` enforces Java `[21,22)`. If your shell defaults to another JDK, export `JAVA_HOME` for Temurin 21 first:
>
> ```bash
> export JAVA_HOME="/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home"
> export PATH="$JAVA_HOME/bin:$PATH"
> ```

## 1. Run Unit Tests and Generate CycloneDX SBOM

Run the `package` lifecycle (Enforcer, compilation, 4 JUnit 5 tests, deterministic JAR packaging, and CycloneDX `makeBom`):

```bash
./mvnw -B -f "$PROJECT/pom.xml" clean package
```

Inspect generated SBOM files:

```bash
ls -lh "$PROJECT/target/bom.json" "$PROJECT/target/bom.xml"
```

Inspect components listed in the JSON SBOM:

```bash
grep -E '"(name|version|purl)"' "$PROJECT/target/bom.json" | head -n 30
```

## 2. Run OWASP Dependency-Check Vulnerability Scan

Export your NVD API key in the current shell session (never commit the key to Git):

```bash
export NVD_API_KEY="<your-nvd-api-key>"
```

Run the full `verify` lifecycle (includes Enforcer, tests, CycloneDX SBOM, and OWASP Dependency-Check with `failBuildOnCVSS=7.0`):

```bash
./mvnw -B -f "$PROJECT/pom.xml" clean verify
```

Expected result:

- JUnit 5: `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0`.
- CycloneDX generates `target/bom.json` and `target/bom.xml`.
- OWASP Dependency-Check analyzes 8 dependencies with 0 vulnerabilities detected (`CVSS < 7.0`).
- Final status: `BUILD SUCCESS`.

Open the HTML vulnerability report on macOS:

```bash
open "$PROJECT/target/dependency-check-report.html"
```

Inspect the JSON vulnerability report:

```bash
ls -lh "$PROJECT/target/dependency-check-report.html" "$PROJECT/target/dependency-check-report.json"
```

## 3. Verify Reproducible Builds (SHA-256 Comparison)

Run two independent clean builds and compare the SHA-256 digests of the packaged JAR:

```bash
# Build 1
./mvnw -B -f "$PROJECT/pom.xml" clean package
HASH1=$(shasum -a 256 "$PROJECT/target/supply-chain-project-1.0.0-SNAPSHOT.jar" | awk '{print $1}')

# Build 2
./mvnw -B -f "$PROJECT/pom.xml" clean package
HASH2=$(shasum -a 256 "$PROJECT/target/supply-chain-project-1.0.0-SNAPSHOT.jar" | awk '{print $1}')

echo "Build 1 SHA-256: $HASH1"
echo "Build 2 SHA-256: $HASH2"
test "$HASH1" = "$HASH2" && echo "REPRODUCIBLE BUILD: PASS" || echo "REPRODUCIBLE BUILD: FAIL"
```

Verified SHA-256 on macOS ARM64 with Temurin 21 and Maven Wrapper `3.10.0`:

```text
83fb55ef5656a1f33bc40c807c232987e2bff346155999d066bf70e50bbdff40
```

## 4. Inspect Generated Artifacts and `.gitignore` Protection

List generated security and build artifacts under `target/`:

```bash
find "$PROJECT/target" -maxdepth 2 -type f | sort
```

Confirm that Git ignores `target/`:

```bash
git check-ignore -v "$PROJECT/target"
```

Expected output:

```text
.gitignore:2:**/target/	22-maven-supply-chain-security/maven-projects/supply-chain-project/target
```
