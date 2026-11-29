# Maven Artifact Repositories — Command Reference

This document contains the commands used to configure, operate, troubleshoot, and integrate a local Sonatype Nexus Repository instance with Maven and GitLab CI/CD.

Execute commands from the indicated working directory. Never commit credentials, local environment files, or generated build output.

---

## 1. Environment and Versions

### Check installed tools

```bash
java -version
mvn -version
docker version
docker compose version
gitlab-runner --version
```

### Select Java 21 on macOS

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"
```

Verify:

```bash
echo "$JAVA_HOME"
java -version
mvn -version
```

Maven runs using JDK 21 while the projects compile against Java 17.

---

## 2. Docker and Nexus

Run these commands from the laboratory directory:

```bash
cd 17-maven-artifact-repositories
```

### Prepare local environment configuration

For a new installation:

```bash
cp .env.example .env
```

Edit `.env` locally if necessary. Do not commit it.

### Start Nexus

```bash
docker compose up -d
```

### Check container status

```bash
docker compose ps
docker ps --filter name=maven-nexus
```

### View Nexus logs

```bash
docker compose logs -f nexus
```

Press `Ctrl+C` to stop following the logs.

### Stop Nexus

```bash
docker compose down
```

This preserves the `nexus-data` volume.

Do not use `docker compose down -v` unless you intentionally want to remove persistent Nexus data.

### Open Nexus

```text
http://localhost:8081/
```

---

## 3. Nexus Repository Configuration

Create and configure the following repositories in the Nexus administration interface:

| Repository | Type | Purpose |
|---|---|---|
| `maven-central` | Proxy | Maven Central dependency proxy |
| `maven-releases` | Hosted | Release artifact deployment |
| `maven-snapshots` | Hosted | Snapshot artifact deployment |
| `maven-public` | Group | Unified dependency resolution endpoint |

Configure the `maven-public` group to include:

1. `maven-central`
2. `maven-releases`
3. `maven-snapshots`

Create a deployment user named `maven-deployer` and assign only the permissions required for repository access and deployment.

The deployment user's password must be stored securely and must not be written into project files.

---

## 4. Maven Credentials and Settings

### Create the Maven configuration directory

```bash
mkdir -p ~/.m2
```

### Open Maven settings

```bash
nano ~/.m2/settings.xml
```

The configuration must contain:

- A server with ID `nexus-public`.
- A server with ID `nexus-releases`.
- A server with ID `nexus-snapshots`.
- The `maven-public` mirror with `mirrorOf` set to `*`.
- The `NEXUS_PASSWORD` environment variable reference for credentials.

The server IDs must match the corresponding repository IDs in the project POM.

### Load the deployment password into the current shell

For Zsh:

```bash
read -s "NEXUS_PASSWORD?Enter the Nexus deployment password: "
export NEXUS_PASSWORD
```

Verify that the variable exists without displaying its value:

```bash
test -n "$NEXUS_PASSWORD" \
  && echo "NEXUS_PASSWORD is available" \
  || echo "NEXUS_PASSWORD is missing"
```

The variable is available to Maven processes launched from this shell. It must be loaded again in a new terminal session unless configured through another secure environment mechanism.

### Check Maven configuration

```bash
mvn help:effective-settings
```

Do not publish or share output containing sensitive configuration.

---

## 5. Build and Test company-utils

Navigate to the library project:

```bash
cd 17-maven-artifact-repositories/maven-projects/company-utils
```

### Clean previous build output

```bash
mvn clean
```

### Compile the project

```bash
mvn compile
```

### Execute tests

```bash
mvn test
```

### Verify the complete build

```bash
mvn clean verify
```

### Package the library

```bash
mvn package
```

Expected artifact:

```text
target/company-utils-1.0.4-SNAPSHOT.jar
```

---

## 6. Publish Snapshot Artifacts

The `company-utils` POM must use a version ending in `-SNAPSHOT` and define the `snapshotRepository` destination.

Load `NEXUS_PASSWORD` into the current shell before deployment.

Publish:

```bash
mvn clean deploy
```

Nexus deployment endpoint:

```text
http://localhost:8081/repository/maven-snapshots/
```

A successful deployment uploads the artifact and its POM.

Snapshot deployments can produce timestamped versions in Nexus.

---

## 7. Publish Release Artifacts

A Release version must not contain the `-SNAPSHOT` suffix.

Update the project version in `company-utils/pom.xml`, for example:

```xml
<version>1.0.3</version>
```

Publish:

```bash
mvn clean deploy
```

Nexus deployment endpoint:

```text
http://localhost:8081/repository/maven-releases/
```

Verify the artifact in the Nexus Browse interface.

Published Release versions should be treated as immutable. Use a new version for subsequent releases.

---

## 8. Consume Internal Artifacts

Navigate to the consumer project:

```bash
cd 17-maven-artifact-repositories/maven-projects/company-consumer
```

The consumer POM declares the internal dependency:

```xml
<dependency>
    <groupId>com.company</groupId>
    <artifactId>company-utils</artifactId>
    <version>1.0.3</version>
</dependency>
```

### Resolve dependencies and build

```bash
mvn -U clean package
```

### Inspect the dependency tree

```bash
mvn dependency:tree
```

### Inspect only company-utils

```bash
mvn dependency:tree -Dincludes=com.company:company-utils
```

The dependency tree should show `company-utils` and its transitive Apache Commons Lang dependency.

### Run the application

```bash
mvn exec:java -Dexec.mainClass="com.company.ConsumerApp"
```

If the Exec Maven Plugin is not configured or available, compile and execute using the project's classpath through Maven or the Java compiler.

---

## 9. GitLab Runner Setup on macOS

### Install GitLab Runner

```bash
brew install gitlab-runner
```

### Start the Homebrew service

```bash
brew services start gitlab-runner
```

### Check service status

```bash
brew services list
```

### Register a project runner

Use the registration command and token provided by the GitLab project Runner setup interface:

```bash
gitlab-runner register
```

Select:

- GitLab URL: `https://gitlab.com`
- Executor: `shell`
- Tags: `macos,maven,nexus`

Never write the registration token into project files or share it in terminal output.

### Verify runner registration

```bash
gitlab-runner verify
```

The runner should report that it is valid.

---

## 10. GitLab CI/CD Configuration

The root `.gitlab-ci.yml` defines the pipeline stages:

```yaml
stages:
  - build
  - test
  - deploy
```

The Maven jobs use the tags:

```yaml
tags:
  - macos
  - maven
  - nexus
```

The jobs require Java 21, Maven, the local Maven `settings.xml`, and access to Nexus on port `8081`.

### Configure the CI/CD password

In GitLab:

1. Open the project.
2. Navigate to Settings → CI/CD → Variables.
3. Create `NEXUS_PASSWORD`.
4. Set its value to the Nexus deployment user's password.
5. Set visibility to Masked.
6. Ensure the variable is available to the branch running the pipeline.

Never print the variable value in CI logs.

### Safe CI credential check

```bash
test -n "$NEXUS_PASSWORD" \
  && echo "Nexus credential is available" \
  || (echo "Nexus credential is missing"; exit 1)
```

### Safe Maven settings check

```bash
test -f "$HOME/.m2/settings.xml" \
  && echo "Maven settings.xml is available" \
  || (echo "Maven settings.xml is missing"; exit 1)
```

### Expected Maven CI commands

Verification:

```bash
mvn -B clean verify
```

Deployment:

```bash
mvn -B deploy
```

The GitLab pipeline must be executed to confirm that both jobs work and that the artifact is successfully published through CI/CD.

---

## 11. Troubleshooting

### Check whether Nexus is running

```bash
docker compose ps
```

### Inspect Nexus logs

```bash
docker compose logs --tail=100 nexus
```

### Check whether port 8081 is listening

```bash
lsof -i :8081
```

### Check Maven and Java versions

```bash
java -version
mvn -version
```

### Check the deployment credential without exposing it

```bash
test -n "$NEXUS_PASSWORD" \
  && echo "Credential available" \
  || echo "Credential missing"
```

### Force Maven to check remote repositories

```bash
mvn -U clean package
```

`-U` forces Maven to check for updated Snapshots and previously missing Releases. It does not download every dependency again unconditionally.

### Inspect resolved dependencies

```bash
mvn dependency:tree
```

---

## 12. Git Safety and Validation

Run these commands from the repository root.

### Check modified files

```bash
git status --short
```

### Check whitespace errors

```bash
git diff --check
```

### Confirm the local environment file is ignored

```bash
git check-ignore -v 17-maven-artifact-repositories/.env
```

### Review changes

```bash
git diff
```

### Review new laboratory files

```bash
find 17-maven-artifact-repositories -type f \
  -not -name '.env' \
  -not -path '*/target/*' \
  -print | sort
```

Do not use `git add .` blindly. Stage only the intended files and verify the staged changes before committing.

---

## 13. Useful References

- [Apache Maven](https://maven.apache.org/)
- [Maven Settings Reference](https://maven.apache.org/settings.html)
- [Maven Deploy Plugin](https://maven.apache.org/plugins/maven-deploy-plugin/)
- [Sonatype Nexus Repository](https://help.sonatype.com/en/sonatype-nexus-repository.html)
- [GitLab Runner](https://docs.gitlab.com/runner/)
- [GitLab CI/CD](https://docs.gitlab.com/ci/)
