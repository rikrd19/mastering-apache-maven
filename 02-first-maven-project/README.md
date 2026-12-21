# Lab 02 — First Apache Maven Project

## Objective

Create, inspect, configure, and package a standard Maven project (`com.renzo.maven:hello-maven`) generated with the quickstart archetype, exploring Maven lifecycles, dependency management, plugins, shaded JAR packaging, and build profiles.

## Project Structure

```text
02-first-maven-project/
├── README.md
└── hello-maven/
    ├── .mvn/
    │   ├── jvm.config
    │   └── maven.config
    ├── pom.xml
    └── src/
        ├── main/java/com/renzo/maven/App.java
        └── test/java/com/renzo/maven/AppTest.java
```

## Key Concepts Demonstrated

- Standard Maven layout and coordinates (`com.renzo.maven:hello-maven:1.0.0-SNAPSHOT`, Java 17 target).
- Dependency declaration (`commons-lang3:3.17.0`) and BOM import (`junit-bom:5.11.0`) via `<dependencyManagement>`.
- Explicit plugin version locking in `<pluginManagement>`.
- Executable fat/uber JAR packaging with `maven-shade-plugin` (`3.6.0`) and `ManifestResourceTransformer`.
- Basic Maven build profiles (`dev` active by default, `prod`).

## Build & Run

From the repository root:

```bash
./mvnw -f 02-first-maven-project/hello-maven/pom.xml clean package
java -jar 02-first-maven-project/hello-maven/target/hello-maven-1.0.0-SNAPSHOT.jar
```

Expected output:

```text
true
```

> Investigation artifacts (`effective-pom.xml`, `dependency-reduced-pom.xml`, `tree.txt`, `target/`) are ignored by the root `.gitignore`. For detailed lifecycle and POM inspection commands, see sections 4–13 of the root [COMMANDS.md](../COMMANDS.md).
