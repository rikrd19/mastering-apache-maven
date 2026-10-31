# Maven Dependencies

## Laboratory Objective

Understand how two independent Maven projects can share Java code through a dependency installed in the local Maven repository.

## Project Structure

```text
15-maven-dependencies/
├── library/
│   ├── pom.xml
│   └── src/main/java/com/renzo/library/GreetingService.java
└── consumer/
    ├── pom.xml
    └── src/main/java/com/renzo/consumer/Main.java
```

## 1. Build and Install the Library

The `library` project contains a Java class called `GreetingService`.

From the repository root, execute:

```bash
./mvnw -f 15-maven-dependencies/library/pom.xml clean install
```

This command:
- Cleans previous build output.
- Compiles the library.
- Packages it as a JAR.
- Installs the JAR and its POM into the local Maven repository.

## 2. Declare the Dependency

The `consumer` project uses the library through its Maven coordinates:

```xml
<dependency>
    <groupId>com.renzo.maven</groupId>
    <artifactId>greeting-library</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

Maven resolves this dependency from the local repository.

## 3. Build the Consumer

From the repository root:

```bash
./mvnw -f 15-maven-dependencies/consumer/pom.xml clean package
```

Maven resolves the library dependency, compiles the consumer and packages its JAR.

## 4. Run the Consumer

Execute the application using the compiled classes and the installed library JAR:

```bash
java -cp "15-maven-dependencies/consumer/target/classes:$HOME/.m2/repository/com/renzo/maven/greeting-library/1.0.0-SNAPSHOT/greeting-library-1.0.0-SNAPSHOT.jar" com.renzo.consumer.Main
```

Expected output:

```text
Hello, Renzo!
```

## Key Concepts

- **Independent Maven projects:** The library and consumer have separate POM files and build lifecycles.
- **Maven coordinates:** `groupId`, `artifactId` and `version` identify an artifact.
- **Local repository:** Maven stores locally installed artifacts under `~/.m2/repository`.
- **Dependency declaration:** The consumer declares the library in its POM.
- **install:** Makes the packaged artifact available to other local Maven projects.
- **package:** Generates the project's distributable artifact but does not install it in the local repository.

## Verification

The laboratory is successful when:

1. The library builds and installs successfully.
2. The consumer resolves the library dependency.
3. The consumer builds successfully.
4. The application runs and prints `Hello, Renzo!`.