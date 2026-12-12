# Lab 20 — Maven Profiles, Resource Filtering & Property Precedence

## Objective

Understand how Apache Maven profiles customize build configuration per target environment, how resource filtering interpolates POM properties into packaged resources, and how command-line property overrides behave compared to the effective POM model.

This laboratory demonstrates how to:

- Define environment-specific Maven profiles (`development`, `staging`, `production`).
- Trigger automatic profile activation through system properties (`-DdeploymentTarget=...`).
- Enable resource filtering with `maven-resources-plugin` to interpolate `application.properties`.
- Verify CLI property precedence (`-Dapplication.logging.level=DEBUG` overriding a profile value).
- Distinguish between the effective POM (`help:effective-pom`) and the filtered resource artifact (`target/classes/application.properties`).

## Environment

| Component | Version |
|---|---|
| Java | 21 |
| Maven | Maven Wrapper (`./mvnw`) |
| Maven Compiler Plugin | 3.14.1 |
| Maven Surefire Plugin | 3.5.3 |
| Maven Resources Plugin | 3.5.0 |
| JUnit Jupiter | 5.12.2 |

## Project Structure

```text
20-maven-profiles/
├── README.md
├── COMMANDS.md
└── maven-projects/
    └── environment-profiles/
        ├── pom.xml
        └── src/
            └── main/
                ├── java/com/example/profiles/App.java
                └── resources/application.properties
```

## 1. Profile Configuration Matrix

The project defines baseline default properties in `<properties>` and three profiles activated automatically by the `deploymentTarget` system property (or explicitly with `-P<profile-id>`):

| Profile | Activation (`-DdeploymentTarget`) | `application.environment` | `application.api.url` | `application.logging.level` |
|---|---|---|---|---|
| *(default)* | *(none)* | `default` | `http://localhost:8080` | `INFO` |
| `development` | `development` | `development` | `http://localhost:8080` | `DEBUG` |
| `staging` | `staging` | `staging` | `https://staging.example.com/api` | `INFO` |
| `production` | `production` | `production` | `https://api.example.com` | `WARN` |

## 2. Resource Filtering

`src/main/resources/application.properties` contains Maven property placeholders:

```properties
application.environment=${application.environment}
application.api.url=${application.api.url}
application.logging.level=${application.logging.level}
```

With `<filtering>true</filtering>` configured under `<build><resources>` and UTF-8 encoding locked in `maven-resources-plugin`, Maven interpolates these placeholders during the `process-resources` phase and writes the resolved file to `target/classes/application.properties`.

At runtime, `App.java` loads `application.properties` from the classpath and prints the active environment, API URL, and logging level.

## 3. Experimental Verification & Property Precedence

Running the build with both automatic profile activation and a CLI property override:

```bash
./mvnw -f 20-maven-profiles/maven-projects/environment-profiles/pom.xml \
  -DdeploymentTarget=production \
  -Dapplication.logging.level=DEBUG \
  clean process-resources
```

### Verified Conclusions

1. **Automatic activation:** `-DdeploymentTarget=production` automatically selects the `production` profile without requiring `-Pproduction`.
2. **CLI precedence:** `-Dapplication.logging.level=DEBUG` overrides the `production` profile value (`WARN`) during resource filtering.
3. **Effective POM model:** `help:effective-pom` shows the properties declared in the project's effective POM model for the active profile.
4. **Filtered resource output:** `maven-resources-plugin` produces `target/classes/application.properties` with the final interpolated values used by the application.

### Crucial Distinction: `effective-pom.xml` vs. Filtered Resources

`effective-pom.xml` and `target/classes/application.properties` are **two different pieces of verification evidence** and must not be treated as showing identical configuration:

- `help:effective-pom` inspects the **effective POM model** (inherited/profile POM declarations).
- `target/classes/application.properties` captures the **actual interpolated resource output**, where command-line `-D` overrides take precedence during filtering.

> **Path note with `-f`:** When running `help:effective-pom` with `-f <path>/pom.xml`, `-Doutput` is resolved relative to `${project.basedir}` (the directory containing the POM), not the shell's current working directory. Use `-Doutput=target/effective-pom.xml`.

## References

- [Apache Maven — Introduction to Build Profiles](https://maven.apache.org/guides/introduction/introduction-to-profiles.html)
- [Apache Maven Resources Plugin — Filtering](https://maven.apache.org/plugins/maven-resources-plugin/examples/filter.html)
- [Apache Maven Help Plugin (`help:effective-pom`, `help:active-profiles`)](https://maven.apache.org/plugins/maven-help-plugin/)
