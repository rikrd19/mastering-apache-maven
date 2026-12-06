# Lab 19 — Commands Reference

All commands are executed from the repository root.

## 1. Inspect the Dependency Tree

Display the dependency graph, including dependencies omitted due to version conflicts.

```bash
./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml dependency:tree -Dverbose
```

## 2. Build the Initial Project

Compile, test, and package the application.

```bash
./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml clean verify
```

## 3. Execute the Application

Run the main class using the Maven Exec Plugin.

```bash
./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml compile exec:java -Dexec.mainClass="com.example.conflict.App"
```

Expected output:

```text
JSON: {"name":"Maven","version":19}
YAML: {"name":"Maven","version":19}
BUILD SUCCESS
```

## 4. Enforce Dependency Convergence

Execute the Maven Enforcer rule configured in the project.

```bash
./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml verify
```

The initial conflicting configuration must fail because Jackson dependencies are present with different versions across dependency paths.

## 5. Align Dependencies with the Jackson BOM

Import Jackson BOM version `2.15.3` in `dependencyManagement` and remove individual versions from the Jackson dependencies.

Run:

```bash
./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml verify
```

Expected result:

```text
Rule 0: org.apache.maven.enforcer.rules.dependency.DependencyConvergence passed
BUILD SUCCESS
```

## 6. Inspect the Aligned Dependency Tree

```bash
./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml dependency:tree
```

Expected result: Jackson modules are aligned to version `2.15.3`.

## 7. Inspect the Effect of an Exclusion

Temporarily exclude `org.yaml:snakeyaml` from `jackson-dataformat-yaml`.

```bash
./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml dependency:tree
```

Expected result: SnakeYAML is absent from the dependency tree.

## 8. Verify the Build with the Exclusion

```bash
./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml clean verify
```

Expected result: `BUILD SUCCESS`, because compilation and packaging do not require the missing class to be loaded.

## 9. Demonstrate the Runtime Failure

```bash
./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml compile exec:java -Dexec.mainClass="com.example.conflict.App"
```

Expected result:

- JSON processing succeeds.
- YAML processing fails with `NoClassDefFoundError`.
- SnakeYAML is required by Jackson YAML at runtime.

## 10. Restore the Required Transitive Dependency

Remove the temporary exclusion of `org.yaml:snakeyaml` from the POM.

Execute the application again:

```bash
./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml compile exec:java -Dexec.mainClass="com.example.conflict.App"
```

Expected result: JSON and YAML processing succeed, followed by `BUILD SUCCESS`.

## 11. Final Verification

```bash
./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml clean verify
```

```bash
./mvnw -f 19-maven-transitive-dependencies/maven-projects/dependency-conflict/pom.xml dependency:tree
```

Confirm that dependency convergence passes and SnakeYAML is present in the final dependency graph.
