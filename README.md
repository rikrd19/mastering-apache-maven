# Mastering Apache Maven

> A hands-on Apache Maven engineering laboratory covering build lifecycles, dependency and plugin management, multi-module architectures, private artifact repositories, and CI/CD integration.

## Overview

This repository documents a practical, terminal-first journey through Apache Maven—from manual `javac` compilation to production-oriented Java builds integrated with Sonatype Nexus and GitLab CI/CD.

Every laboratory emphasizes executable projects, command-line inspection (`effective-pom`, `dependency:tree`, JAR/manifest analysis), and reproducible verification rather than theory alone.

## Technology Stack

| Tool / Technology | Role in Repository |
|---|---|
| **Apache Maven & Maven Wrapper (`./mvnw`)** | Build automation, reactor builds, wrapper (`3.10.0`) & Maven `3.9.x` |
| **Java (JDK 21 / Targets 17 & 21)** | Primary modern reference JDK and compilation target configuration |
| **Spring Boot 4.1.1** | Executable JAR repackaging, runtime profiles, and automated testing |
| **JUnit 5 (BOM-managed)** | Unit and endpoint verification with Surefire JUnit XML reports |
| **Sonatype Nexus Repository 3 (Docker Compose)** | Self-hosted Proxy, Hosted (Releases/Snapshots), and Group repositories |
| **GitLab CI/CD** | Automated `build`, `test`, and `deploy` pipelines with `.m2` caching |

## Laboratories & Repository Structure

| Module | Topic & Key Concepts | Documentation |
|---|---|---|
| `01-manual-build` | Manual compilation with `javac` as a baseline to understand what Maven automates | [HelloMaven.java](01-manual-build/src/main/java/HelloMaven.java) |
| `02-first-maven-project` | Quickstart archetype, standard directory layout, lifecycle phases, JUnit BOM, `pluginManagement`, `maven-shade-plugin`, and Maven profiles | [pom.xml](02-first-maven-project/hello-maven/pom.xml) |
| `13-multi-module` | Introductory multi-module aggregator (`core`, `app`) with centralized `dependencyManagement` | [pom.xml](13-multi-module/pom.xml) |
| `14-spring-boot` | Spring Boot executable JAR vs `.original`, `MANIFEST.MF` inspection, Maven vs Spring Boot profiles, and automated tests | [Lab 14 README](14-spring-boot/README.md) |
| `15-maven-dependencies` | Independent `library` and `consumer` projects communicating through `mvn install` and the local `~/.m2` repository | [Lab 15 README](15-maven-dependencies/README.md) |
| `16-maven-multi-module` | 3-module reactor (`common` -> `service` -> `application`), parent inheritance, selective builds (`-pl`, `-am`), BOMs, and `maven-enforcer-plugin` | [Lab 16 README](16-maven-multi-module/README.md) |
| `17-maven-artifact-repositories` | Self-hosted Nexus via Docker Compose, `settings.xml` credential management, Snapshot/Release publishing (`company-utils`), internal consumption (`company-consumer`), and GitLab CI/CD | [Lab 17 README](17-maven-artifact-repositories/README.md) · [Commands](17-maven-artifact-repositories/COMMANDS.md) |

### Command Reference

- [COMMANDS.md](COMMANDS.md) — 24-section terminal reference covering lifecycles, phases vs goals, dependency trees, POM inspection, reactor flags, BOMs, and plugin management.

## Quick Start

From the repository root, use the included Maven Wrapper (`./mvnw`) to run the main laboratories:

```bash
# Lab 14 — Build and test the Spring Boot application
./mvnw -f 14-spring-boot/pom.xml clean verify

# Lab 15 — Install local library and package the independent consumer
./mvnw -f 15-maven-dependencies/library/pom.xml clean install
./mvnw -f 15-maven-dependencies/consumer/pom.xml clean package

# Lab 16 — Build the full multi-module reactor (with Enforcer + JUnit checks)
./mvnw -f 16-maven-multi-module/pom.xml clean verify

# Lab 16 — Selective build for a single module and its upstream dependencies
./mvnw -f 16-maven-multi-module/pom.xml -pl application -am clean verify
```

For Lab 17 (Nexus Repository + private artifact deployment), follow the Docker Compose and `~/.m2/settings.xml` setup guide in [17-maven-artifact-repositories/README.md](17-maven-artifact-repositories/README.md).

## CI/CD Pipeline

The root [`.gitlab-ci.yml`](.gitlab-ci.yml) defines a three-stage pipeline (`build` -> `test` -> `deploy`) with local Maven repository caching (`.m2/repository/`):

| Job | Stage | Scope |
|---|---|---|
| `build_spring_boot` | `build` | Packages `14-spring-boot` using `./mvnw` in `maven:3.9-eclipse-temurin-21` |
| `test_spring_boot` | `test` | Runs unit/endpoint tests and publishes Surefire JUnit XML reports |
| `verify_company_utils` | `test` | Runs `mvn clean verify` for `company-utils` on the tagged macOS Nexus runner (`main` branch) |
| `deploy_company_utils` | `deploy` | Publishes Snapshot artifacts to Nexus via `mvn deploy` using masked CI credentials (`main` branch) |

## Skills Demonstrated & Roadmap

### Implemented
- [x] Standard Maven project layout, coordinates, and POM configuration
- [x] Maven Wrapper (`./mvnw`) and JDK compilation target configuration
- [x] Build lifecycles, phases, goals, and direct plugin execution
- [x] Dependency scopes, local repository installation (`~/.m2`), and BOM imports (`dependencyManagement`)
- [x] Plugin governance (`pluginManagement`, `maven-shade-plugin`, `maven-enforcer-plugin`)
- [x] Multi-module projects: parent inheritance, aggregation, and reactor builds (`-pl`, `-am`)
- [x] Spring Boot executable JAR packaging, manifest inspection, and build vs runtime profiles
- [x] Private artifact repositories with Sonatype Nexus (Proxy, Hosted, Group, Snapshots & Releases)
- [x] GitLab CI/CD integration with dependency caching, JUnit reports, and artifact deployment

### Planned Roadmap
- [ ] Transitive dependency conflicts, `<exclusions>`, and dependency convergence rules
- [ ] Multi-JDK LTS compatibility laboratory (Java 8, 11, 17, and 21)
- [ ] Build quality, DevSecOps checks (SBOM / vulnerability scanning), and reproducible builds

## Engineering Workflow

Each laboratory follows a consistent verification loop:

1. **Understand** the Maven mechanism and lifecycle rules.
2. **Predict** the expected build or resolution outcome.
3. **Execute** the command directly from the terminal.
4. **Inspect** build logs, effective POMs, dependency trees, and packaged artifacts.
5. **Investigate** edge cases and failure modes.
6. **Document** reproducible commands and architectural takeaways.
