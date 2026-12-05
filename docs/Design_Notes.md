# Design notes

## Why ArrayList instead of an array?

An array has a fixed length. Student, course, and enrollment counts change while
the program runs, so each service stores its records in an `ArrayList`. It grows
as records are added and works naturally with simple enhanced `for` loops.
Finding a record by ID uses a linear search, which is easy to understand and
appropriate for this small, in-memory application.

List methods return a new `ArrayList` so removing elements from a caller's list
does not remove stored records. These are shallow copies: the entity objects are
still shared and have validated setters. This is a fundamentals project, not
an immutable data model or a database.

## Where are static members used, and why?

`IdGenerator` has three private static counters and three public static methods.
Each entity type has an independent increasing ID sequence shared by all service
instances in the same JVM. No generator object needs to be created, so its
constructor is private. Counters intentionally are not thread-safe because
concurrency is outside the project scope.

`InputValidator` provides stateless static validation methods. `Main.main` is
static so the JVM can call it without first constructing a Main object.
Service collections are instance fields, not static: each service owns its data.

## Where is inheritance used, and what does it provide?

`Student extends Person`. Person holds shared identity and contact fields;
Student adds batch and active state. Student's constructor calls `super(...)`
to initialize the inherited part. Its `getDisplayName()` override calls
`super.getDisplayName()` and adds the batch, avoiding repeated name formatting.

`ConsoleMenu.printStudent` assigns a Student to a Person reference and calls
`getDisplayName()`. Java invokes the Student override at runtime. This is a
small example of polymorphism without adding an unnecessary Trainer class.

## Encapsulation and access

- Fields are private. Mutable properties have public validated setters/getters.
- IDs, enrollment relationships, and enrollment dates are final and getter-only
  to prevent breaking references or rewriting history after creation.
- `ConsoleMenu`, its constructor, and its `run` method have default
  (package-private) access; only the UI package needs them.
- Services and entities are public because other packages use them.
- Helper menu methods are private.

Both `Student` constructors and `StudentService.addStudent` are overloaded:
callers may include an email or omit it. Constructors without arguments are
unnecessary because entities require valid data at creation.

## Separation of concerns

- **Entities:** data, validated fields, display-name override, and enrollment
  lifecycle validation.
- **Services:** collection ownership, lookup, record creation, student updates,
  activation, and cross-entity enrollment rules.
- **UI:** menus, reading text, parsing whole numbers, displaying results and
  actionable error messages.
- **Utilities:** shared validation and process-local ID generation.
- **Exceptions:** missing records and invalid input/business operations.

Menu switches call small, named action methods such as `addCourse`,
`listStudents`, and `enrollStudent`. Read the chosen case first, then its action
method to follow the input, service call, and output in order. Display choices
use plain `if/else` rather than the compact ternary (`?:`) operator.
The student creation overload with email also accepts a blank email, so the UI
does not need a separate branch for an omitted email.

Student updates validate all replacement values before mutating the stored
object. An invalid email or blank batch therefore cannot leave a partial update.
Soft removal sets `active = false`; no list record is deleted.

## Enrollment decisions

Student and course IDs are checked before adding an enrollment. Both records
must be active. A student cannot hold duplicate active enrollments or repeat a
completed course, but can re-enroll after cancellation with a fresh ID and date.
Only `ACTIVE -> COMPLETED` and `ACTIVE -> CANCELLED` are allowed. A small enum
prevents misspelled status strings.

Deactivating a student or course blocks new enrollments but does not erase or
automatically cancel existing ones. Existing enrollments can still be completed
or cancelled. These choices preserve history and keep lifecycle behavior explicit.

## Error handling and console input

The console reads complete lines and calls `Integer.parseInt`, avoiding the
newline problems of mixing `Scanner.nextInt()` with `nextLine()`.
`NumberFormatException` covers non-numeric and out-of-range integers.
`EntityNotFoundException` identifies unknown IDs; `InvalidInputException`
identifies bad field values or invalid operations.

The menu catches only these expected errors, displays a clear message, and
returns to the main menu. Unexpected programming errors are not hidden.
End-of-input reports that input ended and exits cleanly without committing a
partially entered record. Empty collections display an explicit message.

## Core Java concepts to notice

- `int` IDs and `boolean` flags are primitives; Student, String, and ArrayList
  variables hold object references.
- Local variables exist inside methods; instance fields belong to an object;
  static counters belong to the class.
- `switch` selects actions; `if/else` validates decisions; enhanced `for` loops
  traverse lists; `do/while` keeps the menu running at least once.
- Assigning Student to Person is an implicit widening reference conversion.
  No narrowing numeric cast is needed: silently truncating an entered duration
  such as `2.5` would be incorrect, so the UI requires a whole number.

## Limitations

All data and counters reset when the JVM process exits. There is no database,
file storage, authentication, concurrent access, streams, or heavy framework.
The test runner uses only JDK classes and does not require JUnit.
