# Lab 01 — Manual Java Build Baseline

## Objective

Compile and run a standalone Java class manually using `javac` and `java` to establish a baseline before introducing Apache Maven's standardized directory layout, build lifecycle, and dependency management.

## Project Structure

```text
01-manual-build/
├── README.md
└── src/main/java/
    └── HelloMaven.java
```

## Build & Run

From the repository root:

```bash
javac 01-manual-build/src/main/java/HelloMaven.java
java -cp 01-manual-build/src/main/java HelloMaven
```

Expected output:

```text
Hello Maven!
```

> Compiled `.class` files are excluded from Git by the root `.gitignore` (`*.class`). For full terminal and JDK setup notes, see the root [COMMANDS.md](../COMMANDS.md).
