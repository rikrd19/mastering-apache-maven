# Lab 21 — Maven Build Quality (Enforcer, Checkstyle, SpotBugs & JaCoCo)

## Objective

Enforce automated build quality gates inside the Apache Maven lifecycle using static rules and bytecode analysis so environment issues, code-style violations, and common Java defects fail the build early and deterministically.

This laboratory demonstrates how to:

- Enforce runtime environment and POM integrity rules with `maven-enforcer-plugin`.
- Validate Java source and test formatting against a custom `config/checkstyle.xml` with `maven-checkstyle-plugin`.
- Perform static bytecode defect analysis with `spotbugs-maven-plugin`.
- Trigger and remediate a real SpotBugs defect (`HE_EQUALS_USE_HASHCODE`) in `SpotBugsProbe.java`.
- Measure unit test coverage with `jacoco-maven-plugin`.
- Enforce minimum line and branch coverage thresholds (90%) through JaCoCo quality gates.
- Generate HTML and XML coverage reports.
- Demonstrate coverage gate failure and remediation by introducing an untested method.
- Generate and inspect XML/HTML quality reports under `target/` without versioning generated build artifacts.

## Environment

| Component | Version |
|---|---|
| Java | 21 (`[21,22)` enforced) |
| Maven | Maven Wrapper (`./mvnw`, `>= 3.9` enforced) |
| Maven Enforcer Plugin | 3.6.2 |
| Maven Checkstyle Plugin | 3.6.0 |
| Checkstyle Engine | 10.21.2 |
| SpotBugs Maven Plugin | 4.9.3.0 |
| JaCoCo Maven Plugin | 0.8.13 |
| Maven Compiler Plugin | 3.14.1 |
| Maven Surefire Plugin | 3.5.3 |
| JUnit Jupiter | 5.12.2 |

## Project Structure

```text
21-maven-build-quality/
├── README.md
├── COMMANDS.md
└── maven-projects/
    └── build-quality/
        ├── pom.xml
        ├── config/
        │   └── checkstyle.xml
        └── src/
            ├── main/java/com/example/quality/
            │   ├── App.java
            │   ├── Calculator.java
            │   └── SpotBugsProbe.java
            └── test/java/com/example/quality/
                └── CalculatorTest.java
```

## 1. Build Governance with Maven Enforcer Plugin

Bound to the `validate` phase (`enforce-build-rules`), `maven-enforcer-plugin` verifies prerequisites before compilation begins:

| Enforcer Rule | Configuration / Purpose |
|---|---|
| `requireMavenVersion` | `[3.9,)` — ensures Maven 3.9 or newer |
| `requireJavaVersion` | `[21,22)` — requires Java 21 to run the build |
| `dependencyConvergence` | Fails if transitive dependencies resolve to conflicting versions |
| `banDuplicatePomDependencyVersions` | Prevents duplicate dependency declarations in the POM |

## 2. Code Style Verification with Checkstyle

Bound to the `verify` phase (`validate-code-style`), `maven-checkstyle-plugin` runs Checkstyle engine `10.21.2` against both `src/main/java` and `src/test/java` (`includeTestSourceDirectory=true`) with `failsOnError=true`.

Rules enforced in `config/checkstyle.xml` (`severity=error`, `UTF-8`):

- `LineLength` (maximum 120 characters for `.java` files)
- `AvoidStarImport`
- `NeedBraces`
- `WhitespaceAround`
- `TypeName`, `MethodName`, and `ParameterName`

## 3. Bytecode Defect Analysis with SpotBugs

Bound to the `verify` phase (`analyze-bytecode`), `spotbugs-maven-plugin` analyzes compiled bytecode in `target/classes` with maximum sensitivity:

- `<effort>Max</effort>`
- `<threshold>Low</threshold>`
- `<failOnError>true</failOnError>`

## 4. Code Coverage and Quality Gates with JaCoCo

JaCoCo measures test coverage by instrumenting application bytecode during test execution (version `0.8.13`).

The plugin is configured with three executions:

| Execution | Phase | Goal | Purpose |
|---|---|---|---|
| `prepare-coverage-agent` | `initialize` | `prepare-agent` | Attaches the JaCoCo Java agent to test execution |
| `generate-coverage-report` | `verify` | `report` | Generates HTML and XML coverage reports |
| `enforce-coverage-rules` | `verify` | `check` | Enforces minimum coverage thresholds |

### Coverage Exclusions

The following classes are excluded from JaCoCo reporting and verification:

- `com/example/quality/App.class`: application entry point.
- `com/example/quality/SpotBugsProbe.class`: static analysis demonstration class.

These exclusions apply only to coverage measurement. Both classes are still compiled and remain subject to Checkstyle and SpotBugs analysis.

### Quality Gate Thresholds

| Counter | Minimum |
|---|---:|
| `LINE` | 90% |
| `BRANCH` | 90% |

The rules are applied at `BUNDLE` level.

### Coverage Demonstration

The `Calculator` class is the coverage target. Its JUnit 5 tests (`CalculatorTest`) cover:

- Addition, subtraction, and multiplication.
- Successful division and division by zero.
- Absolute value for negative numbers (`shouldReturnAbsoluteValueForNegativeNumber`).
- Absolute value for positive numbers (`shouldReturnAbsoluteValueForPositiveNumber`).

The laboratory demonstrates two scenarios:

1. **Coverage failure:** Removing the two `absolute()` tests results in 70% line coverage and 50% branch coverage. JaCoCo fails the build (`BUILD FAILURE`) because both metrics fall below the required 90%.
2. **Coverage remediation:** Restoring both tests yields 100% line and branch coverage (`7/7` JUnit tests), allowing all quality gates to pass (`BUILD SUCCESS`).

### Generated Coverage Reports

| File | Purpose |
|---|---|
| `target/jacoco.exec` | Binary execution coverage data |
| `target/site/jacoco/index.html` | Interactive HTML coverage report |
| `target/site/jacoco/jacoco.xml` | Machine-readable XML coverage report |

From the repository root:

```bash
PROJECT="21-maven-build-quality/maven-projects/build-quality"
./mvnw -B -f "$PROJECT/pom.xml" clean verify
open "$PROJECT/target/site/jacoco/index.html"
grep -E '<counter type="(INSTRUCTION|BRANCH|LINE|METHOD|CLASS)"' "$PROJECT/target/site/jacoco/jacoco.xml"
```

## 5. Defect Case Study: `HE_EQUALS_USE_HASHCODE`

`SpotBugsProbe.java` is retained as a documented demonstration class for static bytecode analysis:

1. **Defect detected:** Initially overriding `equals(Object)` without overriding `hashCode()` violated Java's `Object.equals`/`Object.hashCode` contract. Running `clean verify` caused SpotBugs to fail the build with **`HE_EQUALS_USE_HASHCODE`**.
2. **Remediation:** Adding a matching `hashCode()` implementation using `Objects.hash(name)` aligned `hashCode()` with `equals(Object)`.
3. **Verification:** Re-running `clean verify` completed with zero Enforcer errors, zero Checkstyle violations, zero SpotBugs defects, 100% JaCoCo line/branch coverage, 7/7 passing JUnit tests (`CalculatorTest`), and **`BUILD SUCCESS`**.

## 6. Generated Quality Reports

Running `verify` and report goals produces inspection artifacts inside `target/`:

| Generated File | Purpose |
|---|---|
| `target/spotbugsXml.xml` | Machine-readable SpotBugs analysis output (XML) |
| `target/site/spotbugs.html` | Visual HTML report of SpotBugs findings |
| `target/checkstyle-result.xml` | Checkstyle violations report (XML) |
| `target/checkstyle-cachefile` | Incremental analysis cache used by Checkstyle |
| `target/checkstyle-checker.xml` | Effective Checkstyle configuration used during execution |
| `target/jacoco.exec` | Binary JaCoCo execution coverage data |
| `target/site/jacoco/index.html` | Interactive JaCoCo HTML coverage report |
| `target/site/jacoco/jacoco.xml` | Machine-readable JaCoCo XML coverage report |

The primary evidence reports during inspection are `target/site/spotbugs.html`, `target/checkstyle-result.xml`, and `target/site/jacoco/index.html`. Because `target/` is generated by Maven and ignored by the root `.gitignore` (`**/target/`), these files must never be committed to Git.

In CI, the `maven-build-quality` job in [`.github/workflows/maven-ci.yml`](../.github/workflows/maven-ci.yml) runs `clean verify spotbugs:spotbugs` automatically on `ubuntu-latest` (Temurin JDK 21) and publishes these reports as the `lab-21-build-quality-reports` workflow artifact.

## Key Takeaways

- Enforcer validates the build environment and POM hygiene at the `validate` phase before wasting build time.
- Checkstyle enforces consistent formatting and naming conventions across main and test sources.
- SpotBugs inspects compiled bytecode to catch subtle contract and correctness bugs (such as `HE_EQUALS_USE_HASHCODE`) that compile cleanly and may slip past unit tests.
- JaCoCo turns line and branch coverage thresholds into enforceable quality gates that fail the build when untested code lowers coverage below agreed minimums.
- Quality reports belong in `target/` as ephemeral build evidence, not in version control.

## References

- [Apache Maven Enforcer Plugin](https://maven.apache.org/enforcer/maven-enforcer-plugin/)
- [Apache Maven Checkstyle Plugin](https://maven.apache.org/plugins/maven-checkstyle-plugin/)
- [Checkstyle Standard Checks](https://checkstyle.org/checks.html)
- [SpotBugs Maven Plugin](https://spotbugs.github.io/spotbugs-maven-plugin/)
- [SpotBugs Bug Description — `HE_EQUALS_USE_HASHCODE`](https://spotbugs.readthedocs.io/en/latest/bugDescriptions.html#he-class-defines-equals-and-uses-object-hashcode-he-equals-use-hashcode)
- [JaCoCo Maven Plugin](https://www.jacoco.org/jacoco/trunk/doc/maven.html)
