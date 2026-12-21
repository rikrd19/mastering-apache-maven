# Lab 13 — Introductory Multi-Module Maven Project

## Objective

Introduce Apache Maven multi-module aggregation, parent POM inheritance, and inter-module dependencies using a minimal two-module project (`core` and `app`).

> **Progression note:** This lab provides the foundational two-module introduction (`com.renzo.maven:multi-module-demo`). For the full production-style three-module reactor with JUnit 5 BOM, `pluginManagement`, automated tests, and `maven-enforcer-plugin`, see [Lab 16 — Maven Multi-Module](../16-maven-multi-module/README.md).

## Project Structure

```text
13-multi-module/
├── README.md
├── pom.xml
├── core/
│   ├── pom.xml
│   └── src/main/java/com/renzo/maven/core/MessageService.java
└── app/
    ├── pom.xml
    └── src/main/java/com/renzo/maven/app/App.java
```

## Module Relationships

- **Root POM (`multi-module-demo`, `<packaging>pom</packaging>`):** aggregates `core` and `app`, sets Java 17 compilation (`maven.compiler.release=17`), and manages `commons-lang3:3.17.0` in `<dependencyManagement>`.
- **`core`:** exposes `MessageService` returning `"Hello from Core"`.
- **`app`:** depends on `core` and prints the message via `App.main`.

## Build & Run

From the repository root:

```bash
./mvnw -f 13-multi-module/pom.xml clean package
java -cp "13-multi-module/app/target/app-1.0.0-SNAPSHOT.jar:13-multi-module/core/target/core-1.0.0-SNAPSHOT.jar" com.renzo.maven.app.App
```

Expected output:

```text
Hello from Core
```

> For reactor build flags (`-pl`, `-am`, `-amd`, `-N`) and multi-module theory, see sections 14 and 20 of the root [COMMANDS.md](../COMMANDS.md).
