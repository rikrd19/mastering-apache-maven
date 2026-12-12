# Lab 20 — Commands Reference

All commands are executed from the repository root. Define a helper variable for readability:

```bash
PROJECT="20-maven-profiles/maven-projects/environment-profiles"
```

## 1. Inspect Active Profiles

Verify which profile activates automatically when setting `deploymentTarget`:

```bash
./mvnw -o -f "$PROJECT/pom.xml" help:active-profiles -DdeploymentTarget=production
```

Expected result: `production` is listed as an active profile.

## 2. Build and Inspect Default Configuration

Process resources without activating any profile:

```bash
./mvnw -f "$PROJECT/pom.xml" clean process-resources
cat "$PROJECT/target/classes/application.properties"
```

Expected output:

```properties
application.environment=default
application.api.url=http://localhost:8080
application.logging.level=INFO
```

## 3. Activate the `production` Profile Automatically

```bash
./mvnw -f "$PROJECT/pom.xml" -DdeploymentTarget=production clean process-resources
cat "$PROJECT/target/classes/application.properties"
```

Expected output:

```properties
application.environment=production
application.api.url=https://api.example.com
application.logging.level=WARN
```

## 4. Verify CLI Property Override Precedence

Override `application.logging.level` from the command line while `production` is active:

```bash
./mvnw -f "$PROJECT/pom.xml" \
  -DdeploymentTarget=production \
  -Dapplication.logging.level=DEBUG \
  clean process-resources

cat "$PROJECT/target/classes/application.properties"
```

Expected output (`DEBUG` overrides `WARN`):

```properties
application.environment=production
application.api.url=https://api.example.com
application.logging.level=DEBUG
```

## 5. Generate and Inspect the Effective POM

> Note: With `-f`, `-Doutput` is resolved relative to `${project.basedir}`. Use `-Doutput=target/effective-pom.xml` (not `"$PROJECT/target/effective-pom.xml"`). Add `-o` (offline mode) when `maven-help-plugin` is already cached locally.

```bash
./mvnw -o -f "$PROJECT/pom.xml" \
  -DdeploymentTarget=production \
  -Dapplication.logging.level=DEBUG \
  help:effective-pom \
  -Doutput=target/effective-pom.xml

grep -n -A 2 -B 2 "application.logging.level" "$PROJECT/target/effective-pom.xml"
```

Compare this output against `$PROJECT/target/classes/application.properties`: `effective-pom.xml` reflects the effective POM model, whereas `target/classes/application.properties` reflects the final interpolated resource output including CLI `-D` overrides.

## 6. Compile and Run the Application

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
