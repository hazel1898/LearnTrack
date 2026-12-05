# JVM basics

## JDK vs JRE vs JVM

- **JDK (Java Development Kit):** tools for developing Java applications,
  including the `javac` compiler and the components needed to run Java code.
- **JRE (Java Runtime Environment):** the JVM plus the libraries and runtime
  components needed to run Java programs. It does not include development tools
  such as `javac`. Modern JDK distributions commonly include the runtime rather
  than requiring a separately installed JRE.
- **JVM (Java Virtual Machine):** the engine that loads and executes compiled
  Java bytecode. It also manages memory and garbage collection.

Think of the JDK as the full workshop, the JRE as the equipment needed to run the
finished product, and the JVM as the engine doing the work.

## What is bytecode?

`javac` compiles a `.java` source file into `.class` bytecode. Bytecode is an
intermediate instruction format, not a particular processor's native machine
code. The JVM executes it, using interpretation and just-in-time compilation
where appropriate.

```text
HelloWorld.java -> javac -> HelloWorld.class -> JVM -> program output
```

## Write once, run anywhere

Java source can be compiled once into bytecode and run on different operating
systems with compatible JVMs. The JVM implementation is specific to its
platform, so the same compiled LearnTrack classes can run on Windows, Linux,
or macOS without rewriting the Java code.

Compatibility still matters: bytecode compiled for Java 21 needs a runtime that
supports that class-file version, and programs that depend on platform-specific
files or native libraries may need adjustments. LearnTrack uses standard Java
APIs and no native dependencies.
