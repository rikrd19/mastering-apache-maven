# Maven Artifact Repositories

## Overview

This laboratory demonstrates how to manage Maven artifacts using a self-hosted Sonatype Nexus Repository instance.

It covers the complete artifact management workflow: configuring remote repositories, publishing Release and Snapshot artifacts, consuming published dependencies, managing deployment credentials, and integrating Maven with GitLab CI/CD.

## Learning Objectives

- Understand Maven local and remote repositories.
- Distinguish between Proxy, Hosted, and Group repositories.
- Configure Sonatype Nexus as a centralized artifact repository.
- Publish Release and Snapshot artifacts.
- Consume internal Maven dependencies from Nexus.
- Configure Maven servers, mirrors, and credentials using `settings.xml`.
- Apply repository permissions for deployment and consumption.
- Integrate Maven verification and artifact deployment into GitLab CI/CD.

## Technology Stack

| Technology | Version / Configuration |
|---|---|
| Apache Maven | 3.9.16 |
| JDK used to run Maven | 21 |
| Java compilation target | 17 |
| Sonatype Nexus Repository | 3.98.2 |
| Docker Desktop | 4.99.0 |
| Docker Compose | 5.7.0 |
| GitLab CI/CD | Shell executor on macOS |

## Architecture

The laboratory uses three Nexus repositories:

| Repository | Type | Purpose |
|---|---|---|
| `maven-central` | Proxy | Caches dependencies from Maven Central |
| `maven-releases` | Hosted | Stores stable Release artifacts |
| `maven-snapshots` | Hosted | Stores development Snapshot artifacts |
| `maven-public` | Group | Provides a unified endpoint for dependency consumption |

Maven uses `maven-public` as its remote mirror for dependency resolution. Artifact deployment uses the dedicated Release and Snapshot endpoints.

## Repository Structure

```text
17-maven-artifact-repositories/
├── .env.example
├── .gitignore
├── COMMANDS.md
├── README.md
├── compose.yaml
└── maven-projects/
    ├── company-utils/
    │   ├── .mvn/
    │   │   ├── jvm.config
    │   │   └── maven.config
    │   ├── pom.xml
    │   └── src/
    │       ├── main/java/com/company/
    │       │   └── StringUtils.java
    │       └── test/java/com/company/
    │           └── StringUtilsTest.java
    └── company-consumer/
        ├── pom.xml
        └── src/main/java/com/company/
            └── ConsumerApp.java
```

The local `.env` file is intentionally excluded from version control.

## 1. Start Nexus Repository

The Nexus instance runs locally using Docker Compose.

Configuration is stored in:

- `compose.yaml`
- `.env.example`
- `.env` (local configuration, not committed)

Start Nexus:

```bash
cd 17-maven-artifact-repositories
docker compose up -d
```

Nexus Web Interface:

`http://localhost:8081/`

Persistent data is stored in the Docker volume `nexus-data`.

Stopping the container with `docker compose down` preserves the volume. Do not use `docker compose down -v` unless you intentionally want to delete the persistent repository data.

## 2. Configure Maven Credentials and Repositories

Maven configuration is maintained in:

`~/.m2/settings.xml`

The configuration defines:

- Server credentials for Nexus deployment.
- A mirror pointing to the `maven-public` group.
- Server IDs matching the deployment repository IDs in the project POM.

The password is supplied through the `NEXUS_PASSWORD` environment variable:

```xml
<servers>
    <server>
        <id>nexus-public</id>
        <username>maven-deployer</username>
        <password>${env.NEXUS_PASSWORD}</password>
    </server>
    <server>
        <id>nexus-releases</id>
        <username>maven-deployer</username>
        <password>${env.NEXUS_PASSWORD}</password>
    </server>
    <server>
        <id>nexus-snapshots</id>
        <username>maven-deployer</username>
        <password>${env.NEXUS_PASSWORD}</password>
    </server>
</servers>
```

The mirror uses:

`http://localhost:8081/repository/maven-public/`

Credentials must never be committed to the Git repository.

## 3. Publish Internal Artifacts

The `company-utils` project produces an internal Java library.

Its POM defines the deployment destinations:

- Releases: `maven-releases`
- Snapshots: `maven-snapshots`

The project uses `1.0.4-SNAPSHOT` as its current development version.

Publish a Snapshot:

```bash
cd maven-projects/company-utils
mvn clean deploy
```

To publish a Release, configure a non-SNAPSHOT version in the POM and execute:

```bash
mvn clean deploy
```

A successful deployment uploads the generated POM and JAR to the corresponding hosted repository.

Versions already published as Releases should be treated as immutable.

## 4. Consume Internal Artifacts

The `company-consumer` project consumes `company-utils` as a Maven dependency.

Its current dependency version is `1.0.3`, a published Release.

```xml
<dependency>
    <groupId>com.company</groupId>
    <artifactId>company-utils</artifactId>
    <version>1.0.3</version>
</dependency>
```

Build the consumer:

```bash
mvn -U clean package
```

Inspect resolved dependencies:

```bash
mvn dependency:tree
```

Inspect only the internal library:

```bash
mvn dependency:tree -Dincludes=com.company:company-utils
```

The dependency tree also demonstrates the transitive dependency on Apache Commons Lang.

## 5. GitLab CI/CD Integration

The repository includes a GitLab pipeline with three stages:

1. `build`
2. `test`
3. `deploy`

The existing Spring Boot build and test jobs are preserved.

Additional jobs are configured for `company-utils`:

| Job | Stage | Purpose |
|---|---|---|
| `verify_company_utils` | test | Executes Maven clean verify |
| `deploy_company_utils` | deploy | Publishes the Snapshot artifact to Nexus |

The Maven/Nexus jobs use a tagged macOS Shell executor with JDK 21 and access to the local Nexus instance.

The GitLab project must provide the masked CI/CD variable `NEXUS_PASSWORD`. Its value must match the deployment user's password.

The runner must have access to:

- Java 21
- Apache Maven
- `~/.m2/settings.xml`
- Nexus at `http://localhost:8081`

The pipeline configuration is defined in the repository root `.gitlab-ci.yml`.

**Validation status:** the jobs have been configured. Their execution and successful artifact publication through GitLab CI/CD must be confirmed by a pipeline run.

## Security Considerations

- Do not commit `.env`.
- Do not commit Maven `settings.xml`.
- Do not store passwords or runner tokens in project files.
- Use GitLab CI/CD variables for deployment credentials.
- Apply least-privilege Nexus permissions to deployment users.
- Keep Release and Snapshot deployment permissions separate.
- Preserve Nexus data using its Docker volume.

## Expected Results

At the end of this laboratory, you should be able to:

- Run a local Nexus Repository instance.
- Configure Maven to resolve dependencies through a Nexus Group repository.
- Publish Snapshot and Release artifacts.
- Consume internal artifacts from another Maven project.
- Inspect direct and transitive dependencies.
- Configure secure deployment credentials.
- Integrate Maven verification and deployment into GitLab CI/CD.

## References

- [Apache Maven](https://maven.apache.org/)
- [Maven Settings Reference](https://maven.apache.org/settings.html)
- [Maven Deploy Plugin](https://maven.apache.org/plugins/maven-deploy-plugin/)
- [Sonatype Nexus Repository](https://help.sonatype.com/en/sonatype-nexus-repository.html)
- [GitLab CI/CD](https://docs.gitlab.com/ci/)
