# Mastering Apache Maven

[![Maven CI](https://github.com/rikrd19/mastering-apache-maven/actions/workflows/maven-ci.yml/badge.svg)](https://github.com/rikrd19/mastering-apache-maven/actions/workflows/maven-ci.yml)

> A hands-on Apache Maven engineering laboratory covering build lifecycles, dependency and plugin management, multi-module architectures, Java compatibility, private artifact repositories, build quality gates, software supply chain security, and CI/CD integration.

## Overview

This repository documents a practical, terminal-first journey through Apache Maven—from manual `javac` compilation to production-oriented Java builds integrated with Sonatype Nexus, GitLab CI/CD, and GitHub Actions.

Every laboratory emphasizes executable projects, command-line inspection (`effective-pom`, `dependency:tree`, JAR/manifest analysis), and reproducible verification rather than theory alone.

## Technology Stack

| Tool / Technology | Role in Repository |
|---|---|
| **Apache Maven & Maven Wrapper (`./mvnw`)** | Build automation, reactor builds, and reproducible Maven execution |
| **Java (JDK 8, 11, 17, 21)** | Multi-version compatibility, compilation targets, and Maven Toolchains |
| **Spring Boot 4.1.1** | Executable JAR repackaging, runtime profiles, and automated testing |
| **JUnit 5 (BOM-managed)** | Unit and endpoint verification with Surefire JUnit XML reports |
| **Enforcer, Checkstyle, SpotBugs & JaCoCo** | Automated environment governance, code style, static bytecode analysis, and coverage quality gates (90% line/branch) |
| **CycloneDX & OWASP Dependency-Check** | Software Bill of Materials (SBOM), SCA vulnerability scanning (`CVSS >= 7.0`), and reproducible JAR builds |
| **Sonatype Nexus Repository 3 (Docker Compose)** | Self-hosted Proxy, Hosted (Releases/Snapshots), and Group repositories |
| **GitLab CI/CD** | Automated `build`, `test`, and `deploy` pipelines with `.m2` caching and parallel environment matrices |
| **GitHub Actions** | Automated PR/push workflows for Lab 21 build quality gates and Lab 22 SBOM, OWASP SCA, and SHA-256 reproducibility |

## Laboratories & Repository Structure

| Module | Topic & Key Concepts | Documentation |
|---|---|---|
| `01-manual-build` | Manual compilation with `javac` as a baseline to understand what Maven automates | [Lab 01 README](01-manual-build/README.md) |
| `02-first-maven-project` | Quickstart archetype, standard directory layout, lifecycle phases, JUnit BOM, `pluginManagement`, `maven-shade-plugin`, and Maven profiles | [Lab 02 README](02-first-maven-project/README.md) |
| `13-multi-module` | Introductory multi-module aggregator (`core`, `app`) with centralized `dependencyManagement` | [Lab 13 README](13-multi-module/README.md) |
| `14-spring-boot` | Spring Boot executable JAR vs `.original`, `MANIFEST.MF` inspection, Maven vs Spring Boot profiles, and automated tests | [Lab 14 README](14-spring-boot/README.md) |
| `15-maven-dependencies` | Independent `library` and `consumer` projects communicating through `mvn install` and the local `~/.m2` repository | [Lab 15 README](15-maven-dependencies/README.md) |
| `16-maven-multi-module` | 3-module reactor (`common` → `service` → `application`), parent inheritance, selective builds (`-pl`, `-am`), BOMs, and `maven-enforcer-plugin` | [Lab 16 README](16-maven-multi-module/README.md) |
| `17-maven-artifact-repositories` | Self-hosted Nexus via Docker Compose, `settings.xml` credential management, Snapshot/Release publishing (`company-utils`), internal consumption (`company-consumer`), and GitLab CI/CD | [Lab 17 README](17-maven-artifact-repositories/README.md) · [Commands](17-maven-artifact-repositories/COMMANDS.md) |
| `18-java-compatibility-toolchains` | Independent Maven projects targeting Java 8, 11, 17, and 21; Maven Compiler Plugin, Maven Toolchains Plugin, JDK selection, and bytecode compatibility verification | [Lab 18 README](18-java-compatibility-toolchains/README.md) · [Commands](18-java-compatibility-toolchains/COMMANDS.md) |
| `19-maven-transitive-dependencies` | Transitive dependency resolution, nearest-definition mediation, `jackson-bom` alignment, `maven-enforcer-plugin` (`dependencyConvergence`), `<exclusions>`, and runtime `NoClassDefFoundError` analysis | [Lab 19 README](19-maven-transitive-dependencies/README.md) · [Commands](19-maven-transitive-dependencies/COMMANDS.md) |
| `20-maven-profiles` | Environment-specific Maven profiles (`development`, `staging`, `production`), automatic activation (JDK, OS, architecture, files), external `settings.xml` profiles, resource filtering, CLI property precedence, JUnit verification, and GitLab CI matrix | [Lab 20 README](20-maven-profiles/README.md) · [Commands](20-maven-profiles/COMMANDS.md) |
| `21-maven-build-quality` | Automated build quality gates: `maven-enforcer-plugin`, Checkstyle (`config/checkstyle.xml`), SpotBugs (`HE_EQUALS_USE_HASHCODE` detection & fix), and JaCoCo (`90%` line/branch coverage thresholds & HTML/XML reports) | [Lab 21 README](21-maven-build-quality/README.md) · [Commands](21-maven-build-quality/COMMANDS.md) |
| `22-maven-supply-chain-security` | DevSecOps supply chain controls: CycloneDX SBOM (`bom.json`/`bom.xml`), OWASP Dependency-Check (`NVD_API_KEY`, `failBuildOnCVSS=7.0`), Maven Enforcer, and reproducible JAR builds (`project.build.outputTimestamp` SHA-256 verification) | [Lab 22 README](22-maven-supply-chain-security/README.md) · [Commands](22-maven-supply-chain-security/COMMANDS.md) |

### Command Reference

- [COMMANDS.md](COMMANDS.md) — Root terminal reference covering Maven lifecycles, phases vs goals, dependency trees, POM inspection, reactor flags, BOMs, and plugin management.
- Each laboratory may also include its own `COMMANDS.md` with specific setup, execution, and verification commands.

## Quick Start

From the repository root, use the included Maven Wrapper (`./mvnw`) to run the main laboratories.

### Lab 14 — Spring Boot

```bash
./mvnw -f 14-spring-boot/pom.xml clean verify
```

### Lab 15 — Maven Dependencies

```bash
# Install the library into the local Maven repository
./mvnw -f 15-maven-dependencies/library/pom.xml clean install

# Package the independent consumer
./mvnw -f 15-maven-dependencies/consumer/pom.xml clean package
```

### Lab 16 — Maven Multi-Module

```bash
# Build the complete multi-module reactor
./mvnw -f 16-maven-multi-module/pom.xml clean verify

# Build one module and its upstream dependencies
./mvnw -f 16-maven-multi-module/pom.xml -pl application -am clean verify
```

### Lab 18 — Java Compatibility & Maven Toolchains

Before executing these builds, configure the four JDK installations and the Maven Toolchains file at `~/.m2/toolchains.xml`. See the [Lab 18 README](18-java-compatibility-toolchains/README.md) for the complete setup.

```bash
# Java 8
./mvnw -f 18-java-compatibility-toolchains/maven-projects/java-8/pom.xml clean verify

# Java 11
./mvnw -f 18-java-compatibility-toolchains/maven-projects/java-11/pom.xml clean verify

# Java 17
./mvnw -f 18-java-compatibility-toolchains/maven-projects/java-17/pom.xml clean verify

# Java 21
./mvnw -f 18-java-compatibility-toolchains/maven-projects/java-21/pom.xml clean verify
```

For Lab 17 (Nexus Repository and private artifact deployment), follow the Docker Compose and `~/.m2/settings.xml` setup guide in [17-maven-artifact-repositories/README.md](17-maven-artifact-repositories/README.md).

### Lab 19 — Transitive Dependencies, Exclusions & Convergence

```bash
# Verify dependency convergence and build
./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml clean verify

# Inspect the resolved dependency tree
./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml dependency:tree -Dverbose

# Execute the JSON/YAML sample application
./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml compile exec:java -Dexec.mainClass="com.example.conflict.App"
```

### Lab 20 — Maven Profiles, Resource Filtering & Verification

```bash
# Inspect active profiles (including automatic JDK, OS, architecture, and file-based activation)
./mvnw -f 20-maven-profiles/maven-projects/environment-profiles/pom.xml -DdeploymentTarget=production help:active-profiles

# Verify resource filtering and environment configuration with JUnit 5
./mvnw -B -f 20-maven-profiles/maven-projects/environment-profiles/pom.xml clean verify \
  -DdeploymentTarget=production \
  -Dexpected.environment=production \
  -Dexpected.api.url=https://api.example.com \
  -Dexpected.logging.level=WARN
```

### Lab 21 — Maven Build Quality (Enforcer, Checkstyle, SpotBugs & JaCoCo)

```bash
# Run Enforcer, JUnit 5 (7 tests), Checkstyle, SpotBugs, and JaCoCo 90% coverage gates (requires Java 21)
./mvnw -B -f 21-maven-build-quality/maven-projects/build-quality/pom.xml clean verify
```

### Lab 22 — Supply Chain Security (SBOM, OWASP SCA & Reproducible Builds)

```bash
# Generate CycloneDX SBOM (target/bom.json, target/bom.xml) and reproducible JAR
./mvnw -B -f 22-maven-supply-chain-security/maven-projects/supply-chain-project/pom.xml clean package

# Run full verification including OWASP Dependency-Check (requires NVD_API_KEY in environment)
./mvnw -B -f 22-maven-supply-chain-security/maven-projects/supply-chain-project/pom.xml clean verify
```

## CI/CD Pipelines

The repository demonstrates Maven CI/CD automation across two complementary platforms without duplicating responsibilities:

### GitLab CI/CD

The root [`.gitlab-ci.yml`](.gitlab-ci.yml) defines a three-stage pipeline (`build` → `test` → `deploy`) with local Maven repository caching (`.m2/repository/`).

| Job | Stage | Scope |
|---|---|---|
| `build_spring_boot` | `build` | Packages `14-spring-boot` using `./mvnw` in `maven:3.9-eclipse-temurin-21` |
| `test_spring_boot` | `test` | Runs unit and endpoint tests and publishes Surefire JUnit XML reports |
| `verify_company_utils` | `test` | Runs `mvn clean verify` for `company-utils` on the tagged macOS Nexus runner (`main` branch) |
| `verify_maven_profiles` | `test` | Parallel matrix (`development`, `staging`, `production`) verifying filtered resources with JUnit 5 and publishing Surefire XML reports |
| `deploy_company_utils` | `deploy` | Publishes Snapshot artifacts to Nexus via `mvn deploy` using masked CI credentials (`main` branch) |

### GitHub Actions

The workflow [`.github/workflows/maven-ci.yml`](.github/workflows/maven-ci.yml) runs on `push` (`main`, `ci/**`), `pull_request` (`main`), and `workflow_dispatch` on `ubuntu-latest` with Temurin JDK 21, read-only permissions (`contents: read`), Maven dependency caching, and 14-day artifact retention.

| Job | Lab | Scope & Published Artifacts |
|---|---|---|
| `maven-build-quality` | Lab 21 | Runs Enforcer, JUnit 5, Checkstyle, SpotBugs (`check` + HTML site), and JaCoCo 90% coverage gates; uploads `lab-21-build-quality-reports` (Surefire, Checkstyle XML, SpotBugs XML/HTML, JaCoCo site) |
| `maven-supply-chain-security` | Lab 22 | Runs two independent clean builds (`package` + `verify`) with CycloneDX SBOM, OWASP Dependency-Check (`NVD_API_KEY` secret + NVD DB cache), and SHA-256 reproducibility verification; uploads `lab-22-supply-chain-security-reports` |

**Scope note (Lab 18 — Toolchains):** Multi-JDK Toolchains builds are verified locally (`Java 8`, `11`, `17`, and `21`); integrating them into CI requires a runner provisioned with all four JDK installations and its own `~/.m2/toolchains.xml`.

## Skills Demonstrated

### Completed Curriculum

- [x] Standard Maven project layout, coordinates, and POM configuration
- [x] Maven Wrapper and reproducible Maven execution
- [x] Build lifecycles, phases, goals, and direct plugin execution
- [x] Dependency scopes, local repository installation (`~/.m2`), and BOM imports (`dependencyManagement`)
- [x] Plugin governance (`pluginManagement`, `maven-shade-plugin`, `maven-enforcer-plugin`)
- [x] Multi-module projects: parent inheritance, aggregation, and reactor builds (`-pl`, `-am`)
- [x] Spring Boot executable JAR packaging, manifest inspection, and build vs runtime profiles
- [x] Private artifact repositories with Sonatype Nexus (Proxy, Hosted, Group, Snapshots, and Releases)
- [x] GitLab CI/CD integration with dependency caching, JUnit reports, parallel matrix jobs, and artifact deployment
- [x] GitHub Actions CI integration with PR validation, Maven and NVD database caching, secret management (`NVD_API_KEY`), automated quality/security artifacts, and CI-verified SHA-256 build reproducibility
- [x] Multi-JDK compatibility using Maven Toolchains (Java 8, 11, 17, and 21)
- [x] Maven runtime vs compilation JDK separation and bytecode compatibility verification
- [x] Transitive dependency mediation, `<exclusions>`, BOM alignment, and `dependencyConvergence` enforcement
- [x] Maven profiles (explicit, automatic JDK/OS/arch/file activation, and external `settings.xml`), resource filtering, CLI property precedence, and GitLab CI matrix verification
- [x] Automated build quality gates: Maven Enforcer, Checkstyle, SpotBugs static bytecode analysis, and JaCoCo line/branch coverage thresholds (90%)
- [x] Software supply chain security: CycloneDX SBOM generation, OWASP Dependency-Check vulnerability scanning (`CVSS >= 7.0`), and reproducible JAR builds (`project.build.outputTimestamp`)

## Engineering Workflow

Each laboratory follows a consistent verification loop:

1. **Understand** the Maven mechanism and lifecycle rules.
2. **Predict** the expected build or resolution outcome.
3. **Execute** the command directly from the terminal.
4. **Inspect** build logs, effective POMs, dependency trees, and packaged artifacts.
5. **Investigate** edge cases and failure modes.
6. **Document** reproducible commands and architectural takeaways.

## License

This project is licensed under the [MIT License](LICENSE).
