# Lab 20 — Maven Profiles, Resource Filtering & Property Precedence

## Objective

Understand how Apache Maven profiles customize build configuration for different environments, how profile activation mechanisms work, how resource filtering interpolates Maven properties into packaged resources, and how command-line properties influence the final build output.

This laboratory demonstrates how to:

- Define environment-specific Maven profiles: `development`, `staging`, and `production`.
- Activate profiles using system properties and explicit profile selection.
- Configure automatic profile activation based on JDK version, operating system, architecture, and file existence.
- Define external Maven profiles in `settings.xml`.
- Enable resource filtering with `maven-resources-plugin`.
- Understand property precedence between profile configuration and command-line properties.
- Distinguish the effective POM model from the final filtered resource.
- Verify environment-specific configuration using JUnit 5.
- Execute environment-specific verification jobs through a GitLab CI matrix.

## Environment

| Component | Version |
|---|---|
| Java | 21 |
| Maven | Maven Wrapper (`./mvnw`) |
| Maven Compiler Plugin | 3.14.1 |
| Maven Resources Plugin | 3.5.0 |
| Maven Surefire Plugin | 3.5.3 |
| JUnit Jupiter | 5.12.2 |

## Project Structure

```text
20-maven-profiles/
├── README.md
├── COMMANDS.md
└── maven-projects/
    └── environment-profiles/
        ├── pom.xml
        ├── config/
        │   ├── local.properties
        │   └── production.properties
        └── src/
            ├── main/
            │   ├── java/com/example/profiles/App.java
            │   └── resources/application.properties
            └── test/
                └── java/com/example/profiles/AppTest.java
```

The two files under `config/` are empty activation markers used to demonstrate file-based profile activation. They are not production configuration files and must not contain credentials.

## 1. Environment Profile Configuration

The project defines baseline properties in the POM and three environment-specific profiles.

| Profile | Activation property | Environment | API URL | Logging |
|---|---|---|---|---|
| Default | None | default | `http://localhost:8080` | INFO |
| development | `deploymentTarget=development` | development | `http://localhost:8080` | DEBUG |
| staging | `deploymentTarget=staging` | staging | `https://staging.example.com/api` | INFO |
| production | `deploymentTarget=production` | production | `https://api.example.com` | WARN |

The environment profiles use property-based activation:

```xml
<activation>
    <property>
        <name>deploymentTarget</name>
        <value>production</value>
    </property>
</activation>
```

For example:

```bash
./mvnw -f 20-maven-profiles/maven-projects/environment-profiles/pom.xml \
  -DdeploymentTarget=production \
  clean package
```

The `production` profile is activated automatically. Explicit activation with `-Pproduction` is also possible, but it is a separate activation mechanism.

## 2. Automatic Profile Activation

Maven supports automatic activation through several conditions. This laboratory implements the following examples:

| Profile | Activation condition | Purpose |
|---|---|---|
| `jdk-21` | JDK version 21 | Detect the Maven runtime JDK |
| `jdk-26` | JDK version 26 | Detect an alternative Maven runtime JDK |
| `os-macos` | macOS operating system family | Detect the operating system |
| `os-macos-arm64` | macOS and `aarch64` architecture | Detect Apple Silicon |
| `local-config-present` | `config/local.properties` exists | Detect a local configuration marker |
| `local-config-missing` | `config/production.properties` is missing | Detect the absence of a production configuration marker |

Multiple automatic profiles can be active simultaneously. For example, on an Apple Silicon Mac running JDK 21, the operating-system, architecture, and JDK profiles can all activate together.

The JDK activation condition identifies the JDK running Maven. It does not determine the project's Java compilation target.

File-based activation is evaluated relative to the project directory containing the POM.

## 3. External Profiles in settings.xml

Maven profiles can also be declared outside the project POM, in the user's Maven settings file:

```text
~/.m2/settings.xml
```

The laboratory uses an external profile named `corporate-environment`, containing properties such as:

```xml
<profile>
    <id>corporate-environment</id>
    <properties>
        <corporate.environment>corporate</corporate.environment>
        <corporate.api.url>https://api.corporate.example.com</corporate.api.url>
        <corporate.logging.level>INFO</corporate.logging.level>
    </properties>
</profile>
```

It is activated through the `activeProfiles` section:

```xml
<activeProfiles>
    <activeProfile>corporate-environment</activeProfile>
</activeProfiles>
```

Unlike `activeByDefault`, `activeProfiles` explicitly declares profiles that Maven should activate.

External profile properties are available to Maven builds, but the project must reference those properties to use them.

The same settings file also contains Nexus server credentials and mirror configuration. Credentials must remain outside source control and should be provided through a secure mechanism such as environment variables.

## 4. Resource Filtering

The project contains Maven property placeholders in:

`src/main/resources/application.properties`

```properties
application.environment=${application.environment}
application.api.url=${application.api.url}
application.logging.level=${application.logging.level}
```

Resource filtering is enabled in the POM:

```xml
<resources>
    <resource>
        <directory>src/main/resources</directory>
        <filtering>true</filtering>
    </resource>
</resources>
```

The Maven Resources Plugin is explicitly configured with UTF-8 encoding for both resources and properties files.

During the `process-resources` phase, Maven replaces the placeholders with the resolved property values and writes the filtered resource to:

```text
target/classes/application.properties
```

At runtime, `App.java` loads this file from the classpath and displays the resolved environment, API URL, and logging level.

## 5. Property Precedence

The laboratory demonstrates how command-line user properties can override values declared in environment profiles.

For example:

```bash
./mvnw -f 20-maven-profiles/maven-projects/environment-profiles/pom.xml \
  -DdeploymentTarget=production \
  -Dapplication.logging.level=DEBUG \
  clean process-resources
```

The production profile declares:

```properties
application.logging.level=WARN
```

However, the command-line override supplies:

```properties
application.logging.level=DEBUG
```

The resulting filtered resource contains:

```properties
application.environment=production
application.api.url=https://api.example.com
application.logging.level=DEBUG
```

This demonstrates that command-line user properties take precedence over the profile-defined value during resource filtering.

## 6. Effective POM vs. Filtered Resources

Two different artifacts are used to inspect Maven configuration:

| Artifact | What it represents |
|---|---|
| `effective-pom.xml` | The effective Maven project model, including inherited configuration and active profile declarations |
| `target/classes/application.properties` | The actual filtered resource generated during the build |

These artifacts are not interchangeable.

The effective POM helps inspect the resolved project model. The filtered resource demonstrates the final values interpolated into the application's configuration file.

A command-line property override may appear in the filtered resource without changing the corresponding property declaration displayed in the effective POM.

When generating the effective POM with `-f`, the output path is resolved relative to the project directory. Therefore, use:

```bash
-Doutput=target/effective-pom.xml
```

rather than prefixing the path with the project directory again.

## 7. Automated Verification with JUnit

The project includes `AppTest.java`, which loads the filtered `application.properties` from the test classpath.

The test validates three values:

- `application.environment`
- `application.api.url`
- `application.logging.level`

Expected values are supplied through Maven command-line properties:

```text
-Dexpected.environment
-Dexpected.api.url
-Dexpected.logging.level
```

The test uses JUnit 5 assertions and `assertAll` to report all configuration mismatches in a single execution.

This verifies the actual resource generated by Maven rather than merely checking the values declared in the POM.

A deliberately incorrect expected environment produces a test failure, demonstrating that the verification detects configuration errors.

## 8. GitLab CI Integration

The root `.gitlab-ci.yml` defines a parallel matrix for the three deployment environments:

| Matrix job | Deployment target | Expected logging level |
|---|---|---|
| 1 | development | DEBUG |
| 2 | staging | INFO |
| 3 | production | WARN |

Each job:

1. Uses Maven with Eclipse Temurin JDK 21.
2. Executes `clean verify`.
3. Activates the corresponding Maven profile.
4. Supplies the expected configuration values to JUnit.
5. Publishes the Surefire XML report as a JUnit test report.

This makes environment-specific resource verification part of the CI pipeline.

## Key Takeaways

- Maven profiles provide conditional build configuration.
- Profiles can be activated explicitly or automatically.
- JDK, operating system, architecture, and file conditions can trigger automatic activation.
- Profiles can be defined in the POM or externally in `settings.xml`.
- Resource filtering resolves Maven properties during the build.
- Command-line user properties can override profile-defined values during filtering.
- The effective POM and filtered resources provide different forms of verification evidence.
- Automated tests can validate the actual configuration packaged by Maven.
- GitLab CI matrices allow the same verification process to run independently across multiple environments.

## References

- [Apache Maven — Introduction to Build Profiles](https://maven.apache.org/guides/introduction/introduction-to-profiles.html)
- [Apache Maven — Settings Reference](https://maven.apache.org/settings.html)
- [Apache Maven Resources Plugin — Filtering](https://maven.apache.org/plugins/maven-resources-plugin/examples/filter.html)
- [Apache Maven Help Plugin](https://maven.apache.org/plugins/maven-help-plugin/)
- [Apache Maven Surefire Plugin](https://maven.apache.org/surefire/maven-surefire-plugin/)