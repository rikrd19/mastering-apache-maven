# Lab 20 — Commands Reference

All commands are executed from the repository root.

Define the project path:

```bash
PROJECT="20-maven-profiles/maven-projects/environment-profiles"
```

## 1. Inspect Available Profiles

List all profiles declared in the project:

```bash
./mvnw -f "$PROJECT/pom.xml" help:all-profiles
```

Inspect active profiles without specifying an environment:

```bash
./mvnw -f "$PROJECT/pom.xml" help:active-profiles
```

Inspect profiles activated by the production deployment property:

```bash
./mvnw -f "$PROJECT/pom.xml" \
  -DdeploymentTarget=production \
  help:active-profiles
```

Expected result: `production` appears among the active profiles.

## 2. Build the Default Configuration

Build the project without activating an environment profile:

```bash
./mvnw -f "$PROJECT/pom.xml" clean process-resources
```

Inspect the filtered resource:

```bash
cat "$PROJECT/target/classes/application.properties"
```

Expected output:

```properties
application.environment=default
application.api.url=http://localhost:8080
application.logging.level=INFO
```

## 3. Activate Environment Profiles

The environment profiles can be activated through the `deploymentTarget` system property.

### Development

```bash
./mvnw -f "$PROJECT/pom.xml" \
  -DdeploymentTarget=development \
  clean process-resources

cat "$PROJECT/target/classes/application.properties"
```

Expected output:

```properties
application.environment=development
application.api.url=http://localhost:8080
application.logging.level=DEBUG
```

### Staging

```bash
./mvnw -f "$PROJECT/pom.xml" \
  -DdeploymentTarget=staging \
  clean process-resources

cat "$PROJECT/target/classes/application.properties"
```

Expected output:

```properties
application.environment=staging
application.api.url=https://staging.example.com/api
application.logging.level=INFO
```

### Production

```bash
./mvnw -f "$PROJECT/pom.xml" \
  -DdeploymentTarget=production \
  clean process-resources

cat "$PROJECT/target/classes/application.properties"
```

Expected output:

```properties
application.environment=production
application.api.url=https://api.example.com
application.logging.level=WARN
```

## 4. Activate a Profile Explicitly

Profiles can also be activated by ID with `-P`.

```bash
./mvnw -f "$PROJECT/pom.xml" \
  -Pproduction \
  clean process-resources
```

Inspect the resulting resource:

```bash
cat "$PROJECT/target/classes/application.properties"
```

This is explicit profile activation, distinct from property-based activation with `-DdeploymentTarget=production`.

## 5. Verify Command-Line Property Precedence

Override the logging level defined by the production profile:

```bash
./mvnw -f "$PROJECT/pom.xml" \
  -DdeploymentTarget=production \
  -Dapplication.logging.level=DEBUG \
  clean process-resources
```

Inspect the filtered resource:

```bash
cat "$PROJECT/target/classes/application.properties"
```

Expected output:

```properties
application.environment=production
application.api.url=https://api.example.com
application.logging.level=DEBUG
```

The command-line property overrides the `WARN` value declared by the production profile during resource filtering.

## 6. Inspect the Effective POM

Generate the effective POM with the production profile active:

```bash
./mvnw -f "$PROJECT/pom.xml" \
  -DdeploymentTarget=production \
  help:effective-pom \
  -Doutput=target/effective-pom.xml
```

Inspect the resolved logging property:

```bash
grep -n -A 2 -B 2 "application.logging.level" \
  "$PROJECT/target/effective-pom.xml"
```

Compare the effective POM with the filtered resource:

```bash
cat "$PROJECT/target/classes/application.properties"
```

Remember:

- `effective-pom.xml` represents the effective Maven project model.
- `target/classes/application.properties` contains the final interpolated resource.

When using `-f`, the `-Doutput` path is resolved relative to the project directory. If the Help Plugin is already available locally, `-o` can be added to run Maven in offline mode.

## 7. Inspect Automatic Profile Activation

Inspect JDK and operating system profiles:

```bash
./mvnw -f "$PROJECT/pom.xml" help:active-profiles
```

The active profiles depend on the JDK and operating system running Maven.

On a compatible Apple Silicon Mac, the following profiles can activate together:

```text
jdk-21
os-macos
os-macos-arm64
```

The actual active JDK profile depends on the Maven runtime JDK.

### Inspect File-Based Activation

Inspect the profiles activated by the marker files:

```bash
./mvnw -f "$PROJECT/pom.xml" help:active-profiles
```

The project contains:

```text
config/local.properties
config/production.properties
```

With both files present:

- `local-config-present` is active.
- `local-config-missing` is inactive.

The `local-config-missing` profile activates when `config/production.properties` does not exist.

These files are empty activation markers, not application configuration files.

## 8. Inspect External Profiles

The project uses an external profile named `corporate-environment` in:

```text
~/.m2/settings.xml
```

Inspect active profiles:

```bash
./mvnw -f "$PROJECT/pom.xml" help:active-profiles
```

The output should include `corporate-environment` with an external source when it is activated through the `activeProfiles` section of `settings.xml`.

The external profile defines:

```properties
corporate.environment=corporate
corporate.api.url=https://api.corporate.example.com
corporate.logging.level=INFO
```

These properties are available to the Maven build but do not automatically replace the project's application properties unless the POM or resources reference them.

## 9. Run the Application

Compile and execute the application using the production profile and a command-line logging override:

```bash
./mvnw -f "$PROJECT/pom.xml" \
  -DdeploymentTarget=production \
  -Dapplication.logging.level=DEBUG \
  clean compile exec:java \
  -Dexec.mainClass="com.example.profiles.App"
```

Expected output:

```text
Environment: production
API URL: https://api.example.com
Logging Level: DEBUG
```

## 10. Run Automated Tests for All Environments

The JUnit test validates the filtered resource against expected values.

### Development

```bash
./mvnw -B -f "$PROJECT/pom.xml" clean verify \
  -DdeploymentTarget=development \
  -Dexpected.environment=development \
  -Dexpected.api.url=http://localhost:8080 \
  -Dexpected.logging.level=DEBUG
```

### Staging

```bash
./mvnw -B -f "$PROJECT/pom.xml" clean verify \
  -DdeploymentTarget=staging \
  -Dexpected.environment=staging \
  -Dexpected.api.url=https://staging.example.com/api \
  -Dexpected.logging.level=INFO
```

### Production

```bash
./mvnw -B -f "$PROJECT/pom.xml" clean verify \
  -DdeploymentTarget=production \
  -Dexpected.environment=production \
  -Dexpected.api.url=https://api.example.com \
  -Dexpected.logging.level=WARN
```

Expected result for each environment:

```text
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Verify That Incorrect Expectations Fail

Run a deliberately incorrect expectation:

```bash
./mvnw -B -f "$PROJECT/pom.xml" clean verify \
  -DdeploymentTarget=production \
  -Dexpected.environment=development \
  -Dexpected.api.url=https://api.example.com \
  -Dexpected.logging.level=WARN
```

Expected result: `BUILD FAILURE`, because the actual environment is `production`, not `development`.

This negative test demonstrates that the JUnit verification detects configuration mismatches.

## 11. Inspect Surefire Reports

After running `clean verify`, inspect the generated test reports:

```bash
find "$PROJECT/target/surefire-reports" -type f -print
```

The reports include:

```text
TEST-com.example.profiles.AppTest.xml
com.example.profiles.AppTest.txt
```

The XML report is consumed by GitLab CI as a JUnit test report.

## 12. GitLab CI Matrix

The root `.gitlab-ci.yml` defines three parallel jobs using a matrix:

```yaml
parallel:
  matrix:
    - DEPLOYMENT_TARGET: development
      EXPECTED_ENVIRONMENT: development
      EXPECTED_API_URL: "http://localhost:8080"
      EXPECTED_LOGGING_LEVEL: DEBUG

    - DEPLOYMENT_TARGET: staging
      EXPECTED_ENVIRONMENT: staging
      EXPECTED_API_URL: "https://staging.example.com/api"
      EXPECTED_LOGGING_LEVEL: INFO

    - DEPLOYMENT_TARGET: production
      EXPECTED_ENVIRONMENT: production
      EXPECTED_API_URL: "https://api.example.com"
      EXPECTED_LOGGING_LEVEL: WARN
```

Each matrix job executes `clean verify` and supplies the expected values to the JUnit test.

The pipeline publishes the Surefire XML report:

```yaml
artifacts:
  when: always
  reports:
    junit: 20-maven-profiles/maven-projects/environment-profiles/target/surefire-reports/TEST-*.xml
```

The full pipeline configuration is maintained in the repository root `.gitlab-ci.yml`.

## 13. Useful Maven Commands

Display the Maven runtime and Java version:

```bash
./mvnw -version
```

Display all profiles:

```bash
./mvnw -f "$PROJECT/pom.xml" help:all-profiles
```

Display active profiles:

```bash
./mvnw -f "$PROJECT/pom.xml" help:active-profiles
```

Generate the effective POM:

```bash
./mvnw -f "$PROJECT/pom.xml" help:effective-pom
```

Run the full verification lifecycle:

```bash
./mvnw -f "$PROJECT/pom.xml" clean verify
```

Run in offline mode when all required plugins and dependencies are already cached:

```bash
./mvnw -o -f "$PROJECT/pom.xml" clean verify
```

---

## Lab Completion Checklist

- [ ] Define default Maven properties.
- [ ] Configure development, staging, and production profiles.
- [ ] Activate profiles through system properties.
- [ ] Test explicit profile activation.
- [ ] Configure resource filtering.
- [ ] Verify command-line property precedence.
- [ ] Inspect the effective POM.
- [ ] Test JDK, OS, architecture, and file-based activation.
- [ ] Configure an external profile in `settings.xml`.
- [ ] Verify filtered resources with JUnit.
- [ ] Verify all three environments locally.
- [ ] Integrate the environment matrix into GitLab CI.
- [ ] Confirm all CI jobs pass.