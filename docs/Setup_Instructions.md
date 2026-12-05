# Setup instructions

## 1. Install a JDK

This project was compiled and tested using **Eclipse Temurin OpenJDK 21.0.13
(LTS)** on Windows. Install a JDK, not just a runtime. Set `JAVA_HOME` to its
installation folder and add `%JAVA_HOME%\bin` to your user `Path` if the installer
does not do that automatically. Reopen the terminal after changing environment
variables.

Check the installation:

```powershell
java -version
javac -version
```

The development environment reported:

```text
openjdk version "21.0.13" 2026-10-20 LTS
OpenJDK Runtime Environment Temurin-21.0.13+9
javac 21.0.13
```

`javac` is the compiler; `java` launches the application.
If either command is not recognized, check the JDK installation and `Path`.
Do not commit machine-specific installation paths.

```

From the project root in PowerShell:

```powershell
New-Item -ItemType Directory -Force .\out | Out-Null
javac -d .\out .\docs\examples\HelloWorld.java
if ($LASTEXITCODE -eq 0) { java -cp .\out HelloWorld }
```

Output:

```text
Hello, LearnTrack!
```

This is a brief text explanation in place of a screenshot: the compiler creates
`out\HelloWorld.class` containing bytecode; the `java` command starts the JVM,
loads the compiled class, calls `main`, and prints the greeting.

## 3. Run LearnTrack

Follow the [README compile/run and test commands](../README.md).
The `-d` option places compiled classes in `out`, preserving package folders.
The `-cp` option tells Java where to find those compiled classes.
Run the fully qualified class name (`com.airtribe.learntrack.ui.Main`), not
the source filename.

For an IDE, open the LearnTrack folder, select JDK 21, mark `src` as a source
folder if needed, and run `Main.main`.
