
# Maven Multi-Module Project

This laboratory demonstrates how to organize, configure and build multiple related Maven projects through a parent POM and the Maven reactor.

## Learning Objectives

- Understand parent POMs and inheritance.
- Understand aggregation and module relationships.
- Configure dependencies between modules.
- Build multiple modules in dependency order.
- Centralize dependency versions using a BOM.
- Configure plugins through pluginManagement.
- Activate plugin configuration through build/plugins.
- Enforce Maven version requirements with the Maven Enforcer Plugin.
- Execute and verify tests in a multi-module project.

## Project Structure

```text
16-maven-multi-module/
├── pom.xml
├── common/
│   ├── pom.xml
│   └── src/main/java/
├── service/
│   ├── pom.xml
│   └── src/main/java/
└── application/
    ├── pom.xml
    ├── src/main/java/
    └── src/test/java/
```

## Module Responsibilities

| Module | Responsibility |
|---|---|
| `common` | Provides the greeting formatting functionality. |
| `service` | Uses `common` to implement the greeting service. |
| `application` | Runs the application and contains the integration-level test for the service. |

## Module Dependency Graph

```text
application
    |
    v
service
    |
    v
common
```

The `application` module depends on `service`, and `service` depends on `common`.

Maven uses these dependencies to determine the reactor build order.

## Parent POM

The root `pom.xml` uses:

```xml
<packaging>pom</packaging>
```

It declares the modules:

```xml
<modules>
    <module>common</module>
    <module>service</module>
    <module>application</module>
</modules>
```

The root POM acts as the aggregator and parent for the child modules.

It also centralizes shared configuration, including Java compilation settings and dependency management.

## Parent Inheritance

Each child module declares its parent:

```xml
<parent>
    <groupId>com.renzo.maven</groupId>
    <artifactId>mastering-maven-multimodule</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</parent>
```

This allows child modules to inherit configuration and properties from the parent POM.

The child modules inherit the parent groupId and version unless they explicitly override them.

## Dependency Relationships

The `service` module declares a dependency on `common`.

The `application` module declares a dependency on `service`.

The dependencies use the project version:

```xml
<version>${project.version}</version>
```

This keeps the module versions aligned with the parent project version.

## Build the Complete Reactor

From the repository root:

```bash
./mvnw -f 16-maven-multi-module/pom.xml clean verify
```

Maven builds the modules in reactor dependency order.

Expected reactor order:

```text
mastering-maven-multimodule
common
service
application
```

Expected final result:

```text
BUILD SUCCESS
```

## Build a Selected Module and Its Dependencies

```bash
./mvnw -f 16-maven-multi-module/pom.xml -pl application -am clean verify
```

- `-pl application` selects the application module.
- `-am` also includes the reactor modules required by application.

This is useful when working on one module without manually building its dependencies first.

## Dependency Management with a BOM

The parent POM imports the JUnit BOM through `dependencyManagement`.

This centralizes the JUnit dependency versions for child modules.

The application module can therefore declare JUnit without specifying its version:

```xml
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>
```

The BOM manages the version but does not automatically add JUnit to every module.

## Tests

The `application` module contains a test that verifies the greeting service returns the expected result.

Run the full verification:

```bash
./mvnw -f 16-maven-multi-module/pom.xml clean verify
```

The application test should complete successfully.

## Plugin Management

The parent POM uses `pluginManagement` to centralize plugin versions and configuration.

The laboratory configures:

- Maven Compiler Plugin
- Maven Surefire Plugin
- Maven Enforcer Plugin

A plugin declared only inside `pluginManagement` is not automatically activated by that declaration.

The Enforcer Plugin is also declared under `build/plugins`, which activates the configured execution.

## Maven Enforcer

The Enforcer Plugin checks that the Maven version is 3.9 or newer.

The rule is bound to the `validate` phase.

Expected output includes:

```text
Rule 0: org.apache.maven.enforcer.rules.version.RequireMavenVersion passed
```

The parent configuration is inherited by the child modules.

## Important Concepts

| Concept | Purpose |
|---|---|
| Aggregation | Defines which modules belong to the reactor build. |
| Inheritance | Shares configuration from a parent POM. |
| Dependency | Establishes a relationship between artifacts. |
| Reactor | Builds related Maven projects in the correct order. |
| BOM | Centralizes dependency versions. |
| pluginManagement | Centralizes plugin versions and configuration. |
| plugins | Declares plugins used by the project. |
| Enforcer | Applies build rules such as Maven version requirements. |

## Laboratory Result

This laboratory demonstrates a complete multi-module Maven build with three application modules, shared parent configuration, dependency management, plugin management, automated tests and build validation.
