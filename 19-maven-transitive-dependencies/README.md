# Lab 19 — Transitive Dependencies, Exclusions & Dependency Convergence

## Objective

Understand how Maven resolves transitive dependencies, handles version conflicts, and maintains dependency consistency across a project.

This laboratory demonstrates how to:

- Inspect transitive dependencies using `maven-dependency-plugin`.
- Understand Maven's nearest-definition dependency mediation.
- Centralize dependency versions using `dependencyManagement`.
- Import a Bill of Materials (BOM).
- Enforce dependency convergence using Maven Enforcer Plugin.
- Exclude unwanted transitive dependencies.
- Identify runtime failures caused by incorrect exclusions.

## Environment

| Component | Version |
|---|---|
| Java | 21 |
| Maven | Maven Wrapper |
| Jackson BOM | 2.15.3 |
| Maven Enforcer Plugin | 3.6.2 |
| Maven Compiler Plugin | 3.14.1 |
| Maven Dependency Plugin | 3.11.0 |
| Maven Exec Plugin | 3.8.0 |

## Project Structure

```text
19-maven-transitive-dependencies/
├── README.md
├── COMMANDS.md
└── maven-projects/
    └── dependency-conflict/
        ├── pom.xml
        └── src/
            └── main/
                └── java/
                    └── com/
                        └── example/
                            └── conflict/
                                └── App.java
```

## 1. Transitive Dependencies

A transitive dependency is a library introduced indirectly through another dependency.

The project uses:

- `jackson-databind`
- `jackson-dataformat-yaml`

Both libraries introduce additional dependencies into the project.

Inspect the dependency graph:

```bash
./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml dependency:tree -Dverbose
```

## 2. Dependency Mediation

Maven uses the nearest-definition strategy when multiple versions of the same dependency are encountered.

The initial configuration introduces:

- Direct `jackson-databind` version `2.14.0`.
- `jackson-dataformat-yaml` version `2.15.3`, which introduces Jackson dependencies transitively.

Maven selects the direct dependency version in this example. The dependency tree reports the alternative transitive versions as omitted for conflict.

This demonstrates dependency mediation, but does not guarantee runtime compatibility.

## 3. Dependency Convergence

Maven Enforcer Plugin provides the `dependencyConvergence` rule to detect dependencies that resolve to different versions through separate dependency paths.

The project configures:

- Maven Enforcer Plugin `3.6.2`.
- Rule: `dependencyConvergence`.

The initial conflicting configuration fails the Enforcer check because `jackson-core` and `jackson-databind` appear through different paths with versions `2.14.0` and `2.15.3`.

## 4. Dependency Management and BOM

A Bill of Materials (BOM) centralizes dependency version management.

The project imports the Jackson BOM:

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>com.fasterxml.jackson</groupId>
            <artifactId>jackson-bom</artifactId>
            <version>2.15.3</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

Individual Jackson dependency versions are then managed by the BOM.

This aligns the Jackson modules to version `2.15.3` and allows the Enforcer convergence rule to pass.

Important distinction:

- `dependencies` declares libraries used by the project.
- `dependencyManagement` centralizes dependency configuration and versions.
- Importing a BOM does not automatically add dependencies to the project; each required library must still be declared under `<dependencies>`.

## 5. Dependency Exclusions

Maven allows excluding unwanted transitive dependencies using `<exclusions>` inside a `<dependency>` declaration:

```xml
<dependency>
    <groupId>com.fasterxml.jackson.dataformat</groupId>
    <artifactId>jackson-dataformat-yaml</artifactId>
    <exclusions>
        <exclusion>
            <groupId>org.yaml</groupId>
            <artifactId>snakeyaml</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```

Exclusions are useful to remove conflicting, deprecated, or redundant transitive libraries (for example, legacy logging bridges). Running `dependency:tree` confirms that `org.yaml:snakeyaml` is removed from the resolved dependency graph.

## 6. Compile-Time Success vs. Runtime Failure

Removing a required transitive dependency exposes an important distinction between compile-time and runtime resolution:

- `./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml clean verify` still finishes with `BUILD SUCCESS`, because `App.java` only imports Jackson types (`ObjectMapper`, `YAMLFactory`) and does not reference SnakeYAML directly at compile time.
- Executing the application (`compile exec:java`) succeeds for JSON parsing, then fails during YAML parsing with `NoClassDefFoundError`, because `jackson-dataformat-yaml` requires `org.yaml:snakeyaml` at runtime.

Restoring `snakeyaml` by removing the temporary `<exclusions>` block restores both JSON and YAML execution while keeping `dependencyConvergence` passing.

## Expected Results

After completing this laboratory, you should be able to:

- Inspect direct and transitive dependencies, including omitted conflicting versions, with `dependency:tree -Dverbose`.
- Explain Maven's nearest-definition mediation strategy and why mediation alone does not guarantee runtime compatibility.
- Enforce version consistency across dependency paths with `maven-enforcer-plugin` (`dependencyConvergence`).
- Align multi-artifact ecosystems cleanly using a BOM inside `<dependencyManagement>`.
- Apply `<exclusions>` safely and diagnose `NoClassDefFoundError` failures caused by excluding required runtime transitive dependencies.

## References

- [Apache Maven — Introduction to the Dependency Mechanism](https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html)
- [Apache Maven Dependency Plugin (`dependency:tree`)](https://maven.apache.org/plugins/maven-dependency-plugin/)
- [Apache Maven Enforcer Plugin (`dependencyConvergence`)](https://maven.apache.org/enforcer/enforcer-rules/dependencyConvergence.html)
- [FasterXML Jackson BOM](https://github.com/FasterXML/jackson-bom)
