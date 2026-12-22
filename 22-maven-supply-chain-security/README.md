# Lab 22 — Maven Software Supply Chain Security (SBOM, SCA & Reproducible Builds)

## Objective

Apply practical DevSecOps controls to an Apache Maven build to increase transparency, detect known dependency vulnerabilities, and verify artifact determinism.

This laboratory demonstrates how to:

- Enforce runtime environment requirements with `maven-enforcer-plugin`.
- Generate a CycloneDX Software Bill of Materials (SBOM) in JSON and XML formats with `cyclonedx-maven-plugin`.
- Run Software Composition Analysis (SCA) and vulnerability scanning with `dependency-check-maven` (OWASP Dependency-Check) using an environment-injected `NVD_API_KEY`.
- Enforce a CVSS severity threshold (`failBuildOnCVSS=7.0`) to reject builds with High or Critical vulnerabilities.
- Configure deterministic, reproducible JAR builds with `<project.build.outputTimestamp>` and verify identical SHA-256 digests across independent clean builds.

## Environment

| Component | Version |
|---|---|
| Java | Eclipse Temurin 21 (`[21,22)` enforced) |
| Maven | Maven Wrapper `3.10.0` (`>= 3.9` enforced) |
| CycloneDX Maven Plugin | 2.9.3 |
| OWASP Dependency-Check Maven Plugin | 13.1.0 |
| Maven Enforcer Plugin | 3.6.2 |
| Maven Compiler Plugin | 3.14.1 |
| Maven Surefire Plugin | 3.5.3 |
| JUnit Jupiter | 5.12.2 |

## Project Structure

```text
22-maven-supply-chain-security/
├── README.md
├── COMMANDS.md
└── maven-projects/
    └── supply-chain-project/
        ├── pom.xml
        └── src/
            ├── main/java/com/example/security/
            │   └── ArtifactDescriptor.java
            └── test/java/com/example/security/
                └── ArtifactDescriptorTest.java
```

## 1. Environment Governance & Unit Verification

- **Maven Enforcer (`3.6.2`)** verifies Java `[21,22)` and Maven `[3.9,)` before compilation.
- **JUnit 5 (`ArtifactDescriptorTest`)** validates immutable coordinate formatting and null-argument rejection (`4/4` passing tests).

## 2. Software Bill of Materials (SBOM) with CycloneDX

Bound to the `package` phase (`generate-bom` / `makeBom`), `cyclonedx-maven-plugin` (`2.9.3`) inventories project components—including test-scope dependencies (`<includeTestScope>true</includeTestScope>`)—and produces machine-readable SBOMs:

- `target/bom.json`
- `target/bom.xml`

An SBOM provides a standardized inventory of direct and transitive components so downstream security tools and auditors can trace what entered a packaged artifact.

## 3. Software Composition Analysis (SCA) with OWASP Dependency-Check

Bound to the `verify` phase (`dependency-vulnerability-check` / `check`), `dependency-check-maven` (`13.1.0`) inspects resolved dependencies against the National Vulnerability Database (NVD):

| Setting | Value | Purpose |
|---|---|---|
| `nvdApiKeyEnvironmentVariable` | `NVD_API_KEY` | Reads the NVD API key from the environment without storing secrets in `pom.xml` |
| `nvdApiDelay` | `6000` | Respects NVD API rate limits |
| `failBuildOnCVSS` | `7.0` | Fails the build on High or Critical vulnerabilities (`CVSS >= 7.0`) |
| `skipTestScope` | `false` | Includes test-scope dependencies in the security scan |
| `formats` | `HTML`, `JSON` | Generates human-readable and machine-readable reports |

**Verified local scan result:** 8 dependencies analyzed, **0 vulnerabilities detected**, `BUILD SUCCESS`.

## 4. Reproducible Builds

Maven supports reproducible archive creation by fixing internal entry timestamps via the standard property:

```xml
<project.build.outputTimestamp>2026-01-01T00:00:00Z</project.build.outputTimestamp>
```

### Experimental Verification

Two independent clean builds (`clean package`) executed with the same source code, dependencies, JDK (Temurin 21), and Maven Wrapper (`3.10.0`) produced bit-for-bit identical JAR archives:

| Build | Outcome | Artifact SHA-256 |
|---|---|---|
| Build 1 | `BUILD SUCCESS` | `83fb55ef5656a1f33bc40c807c232987e2bff346155999d066bf70e50bbdff40` |
| Build 2 | `BUILD SUCCESS` | `83fb55ef5656a1f33bc40c807c232987e2bff346155999d066bf70e50bbdff40` |

> **Scope note:** Matching digests confirm build reproducibility under the tested environment (same OS, CPU architecture, JDK, and Maven version). Guaranteeing cross-OS, cross-architecture, or cross-JDK reproducibility requires additional multi-environment verification.

## 5. Generated Security & Build Artifacts

| Generated File | Purpose |
|---|---|
| `target/supply-chain-project-1.0.0-SNAPSHOT.jar` | Deterministically packaged JAR artifact |
| `target/bom.json` | CycloneDX SBOM (JSON format) |
| `target/bom.xml` | CycloneDX SBOM (XML format) |
| `target/dependency-check-report.html` | Interactive OWASP Dependency-Check HTML report |
| `target/dependency-check-report.json` | Machine-readable OWASP Dependency-Check JSON report |

All generated artifacts remain inside `target/` and are excluded from version control by the root `.gitignore` (`**/target/`).

## 6. Verification Summary

| Capability | Status / Result |
|---|---|
| Maven Enforcer (`[21,22)`, `>= 3.9`) | PASS |
| JUnit 5 (`ArtifactDescriptorTest`) | PASS (`4/4` tests) |
| CycloneDX SBOM (`bom.json`, `bom.xml`) | PASS |
| OWASP Dependency-Check (`CVSS < 7.0`) | PASS (8 dependencies analyzed, 0 vulnerabilities) |
| Reproducible Builds (`SHA-256` verification) | PASS (identical digests across 2 clean builds) |

## Security & CI/CD Considerations

- Never commit `NVD_API_KEY` or local NVD databases to Git; inject `NVD_API_KEY` as a masked CI/CD secret.
- Keep `target/` untracked via `.gitignore` and publish SBOM/SCA reports as CI job artifacts.
- In CI, the `maven-supply-chain-security` job in [`.github/workflows/maven-ci.yml`](../.github/workflows/maven-ci.yml) caches the NVD database (`~/.m2/repository/org/owasp/dependency-check-data/`), injects `NVD_API_KEY` from GitHub Secrets, verifies two-build SHA-256 reproducibility, and publishes `lab-22-supply-chain-security-reports`.

## Key Takeaways

- Supply chain security combines visibility (CycloneDX SBOM), automated vulnerability detection (OWASP Dependency-Check), severity gates (`failBuildOnCVSS`), and build determinism (`project.build.outputTimestamp`).
- Passing credentials via environment variables (`NVD_API_KEY`) keeps POM files portable and secret-free.
- Reproducible builds make it possible to verify that a binary corresponds deterministically to its declared source and dependencies under controlled build conditions.

## References

- [Apache Maven — Configuring for Reproducible Builds](https://maven.apache.org/guides/mini/guide-reproducible-builds.html)
- [CycloneDX Maven Plugin](https://cyclonedx.github.io/cyclonedx-maven-plugin/)
- [OWASP Dependency-Check Maven Plugin](https://jeremylong.github.io/DependencyCheck/dependency-check-maven/)
- [Apache Maven Enforcer Plugin](https://maven.apache.org/enforcer/maven-enforcer-plugin/)
