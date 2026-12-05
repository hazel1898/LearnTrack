# LearnTrack

A beginner-friendly, console-based Student & Course Management System built
with Core Java. No database, external libraries, Maven, or Gradle is required.
Records live in `ArrayList` collections and are lost when the application exits.

## Requirements

- JDK 21 (verified with Eclipse Temurin OpenJDK 21.0.13).
- A terminal or a Java-capable IDE.

## Compile and run

Open PowerShell in this `LearnTrack` folder:

```powershell
New-Item -ItemType Directory -Force .\out | Out-Null
$sources = Get-ChildItem -Path .\src -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
javac -d .\out $sources
if ($LASTEXITCODE -eq 0) { java -cp .\out com.airtribe.learntrack.ui.Main }
```

In an IDE, open this folder, select JDK 21, and run
`com.airtribe.learntrack.ui.Main`.

## Features

| Menu | Operations |
| --- | --- |
| Students | Add, list, search by ID, update, deactivate |
| Courses | Add, list, activate, deactivate |
| Enrollments | Enroll, view for a student, complete, cancel |

Use the main menu to choose a section, then choose an operation. Each operation
returns to the main menu. `0` returns from a section or exits the main menu.
Create a student and a course before enrolling; use the IDs printed when they
are created. Blank email is allowed; names, batch, course name, and description
are required. Duration must be a positive whole number.

### Behavior and scope

- IDs are generated independently for students, courses, and enrollments.
  Counters are shared across service instances and reset when the JVM exits.
  Failed creation attempts may leave gaps; IDs are never reused in a process.
- Deactivating a student does not delete the record or enrollment history.
  `removeStudent` is deliberately a soft removal.
- Only active students and active courses can create new enrollments.
- Duplicate active enrollments and re-enrollment in a completed course are
  rejected. A cancelled enrollment permits a fresh enrollment.
- Only an active enrollment can become `COMPLETED` or `CANCELLED`. These are
  final states; there is no reopening.
- Deactivating a student or course leaves existing enrollments unchanged;
  admins may still complete or cancel those enrollments.
- No login, persistence, concurrency, streams, or heavy design patterns.

## Structure

```text
LearnTrack/
  src/com/airtribe/learntrack/
    entity/       Person, Student, Course, Enrollment, EnrollmentStatus
    service/      StudentService, CourseService, EnrollmentService
    ui/           Main, ConsoleMenu
    exception/    EntityNotFoundException, InvalidInputException
    util/         IdGenerator, InputValidator
  tests/com/airtribe/learntrack/
    LearnTrackTest.java
  docs/
    Setup_Instructions.md
    JVM_Basics.md
    Design_Notes.md
    examples/HelloWorld.java
```

## Class diagram

GitHub renders this Mermaid diagram directly.

```mermaid
classDiagram
    class Person {
        -int id
        -String firstName
        -String lastName
        -String email
        +getDisplayName() String
    }
    class Student {
        -String batch
        -boolean active
        +getDisplayName() String
    }
    class Course {
        -int id
        -String courseName
        -String description
        -int durationInWeeks
        -boolean active
    }
    class Enrollment {
        -int id
        -int studentId
        -int courseId
        -LocalDate enrollmentDate
        -EnrollmentStatus status
        +setStatus(EnrollmentStatus)
    }
    class EnrollmentStatus {
        <<enumeration>>
        ACTIVE
        COMPLETED
        CANCELLED
    }
    class StudentService {
        -ArrayList~Student~ students
        +addStudent() Student
        +findStudentById(int) Student
        +updateStudent() Student
        +removeStudent(int)
        +listStudents() ArrayList~Student~
    }
    class CourseService {
        -ArrayList~Course~ courses
        +addCourse() Course
        +findCourseById(int) Course
        +setCourseActive(int, boolean)
        +listCourses() ArrayList~Course~
    }
    class EnrollmentService {
        -ArrayList~Enrollment~ enrollments
        +enrollStudent(int, int) Enrollment
        +getEnrollmentsForStudent(int) ArrayList~Enrollment~
        +updateEnrollmentStatus(int, EnrollmentStatus)
    }
    Person <|-- Student
    Student "1" <-- "0..*" Enrollment : studentId
    Course "1" <-- "0..*" Enrollment : courseId
    Enrollment --> EnrollmentStatus
    StudentService "1" o-- "0..*" Student
    CourseService "1" o-- "0..*" Course
    EnrollmentService "1" o-- "0..*" Enrollment
    EnrollmentService --> StudentService
    EnrollmentService --> CourseService
    Main --> ConsoleMenu
    Main --> StudentService : creates
    Main --> CourseService : creates
    Main --> EnrollmentService : creates
    ConsoleMenu --> StudentService
    ConsoleMenu --> CourseService
    ConsoleMenu --> EnrollmentService
    StudentService ..> IdGenerator
    CourseService ..> IdGenerator
    EnrollmentService ..> IdGenerator
    Person ..> InputValidator
    Student ..> InputValidator
    Course ..> InputValidator
    Enrollment ..> InputValidator
    ConsoleMenu ..> EntityNotFoundException : handles
    ConsoleMenu ..> InvalidInputException : handles
```

Enrollment relationships are references by ID, not embedded Student/Course objects.
Accessor methods are omitted from the diagram for readability.

## Run regression tests

The test runner uses plain Java and throws `AssertionError` on failure; no
testing dependencies or `-ea` option are needed.

```powershell
New-Item -ItemType Directory -Force .\out | Out-Null
$sources = Get-ChildItem -Path .\src, .\tests -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
javac -d .\out $sources
if ($LASTEXITCODE -eq 0) { java -cp .\out com.airtribe.learntrack.LearnTrackTest }
```

Tests cover student updates, validation, soft removal, course activation,
enrollment rules and transitions, missing IDs, list isolation, console workflows,
invalid numeric input, and end-of-input handling.

## Learning notes

- [Setup and Hello World](docs/Setup_Instructions.md)
- [JDK, JRE, JVM, and bytecode](docs/JVM_Basics.md)
- [Design choices and concepts](docs/Design_Notes.md)

## GitHub submission

This folder is ready to be its own repository; it has not been published.

1. Create a **public** GitHub repository named `LearnTrack`. Keep actual student
   information out of source control; use fictional examples.
2. Push the initial README on `main`, then create an `implementation` branch.
3. Add the source, tests, and remaining documentation on that branch and push it.
4. Open a pull request from `implementation` into `main`. Review the changes and
   include the compile/run steps and test result in the PR description.
5. Submit both the public repository URL and the pull request URL.

Do not upload `out` or `.class` files; they are ignored.
