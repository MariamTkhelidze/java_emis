# Student Management System

A console-based Java application inspired by [SEU EMIS](https://emis.seu.edu.ge) that demonstrates core OOP paradigms, file persistence, optional database integration, custom exceptions, multithreading, and a simple HTTP API.

## Architecture Overview

```
com.sms/
├── Main.java                    # Application entry point
├── model/                       # Domain entities (inheritance hierarchy)
│   ├── Person.java              # Abstract base class
│   ├── Student.java             # Subclass
│   ├── Lecturer.java            # Subclass
│   └── Admin.java               # Subclass
├── exception/                   # Custom exceptions
│   ├── InvalidDataException.java
│   └── StudentNotFoundException.java
├── service/                     # Business logic
│   ├── Manageable.java          # CRUD interface
│   ├── StudentService.java      # In-memory management + collections
│   ├── AutoSaveService.java     # Background auto-save thread
│   └── EnrollmentProcessor.java # Concurrent enrollment demo
├── persistence/                 # Data access layer
│   ├── StudentRepository.java   # Persistence abstraction
│   ├── CsvStudentRepository.java
│   └── H2StudentRepository.java # Optional JDBC (H2)
├── ui/
│   └── ConsoleMenu.java         # Interactive console menu
└── network/
    └── StudentHttpServer.java   # REST-like HTTP endpoints
```

### Class Diagram (Inheritance)

```
        Person (abstract)
       /    |      \
  Student  Lecturer  Admin
```

## OOP Concepts Demonstrated

| Concept | Where | How |
|---------|-------|-----|
| **Inheritance** | `model/` | `Student`, `Lecturer`, `Admin` extend abstract `Person` |
| **Encapsulation** | `Person`, `Student` | Private fields with validated getters/setters |
| **Polymorphism** | `Person.displayInfo()`, menu option 6 | Subclass overrides; `Person` refs call correct method at runtime |
| **Abstraction** | `Manageable`, `StudentRepository`, `Person` | Interfaces/abstract classes define contracts |
| **Collections** | `StudentService` | `ArrayList<Student>` for ordered storage, `HashMap` for O(1) lookup by ID |

## Persistence

- **CSV (default):** Data stored in `data/students.csv`. Loaded on startup, saved on exit and by auto-save thread.
- **H2 Database (optional):** Pass `--h2` flag. Requires `lib/h2.jar` ([download H2](https://h2database.com/html/download.html)).

## Concurrency

- **AutoSaveService:** Daemon thread saves data every 60 seconds in the background.
- **EnrollmentProcessor:** Uses `ExecutorService` with 3 threads to simulate parallel enrollment.

## Web UI (Browser)

A simple local web interface is served at **http://localhost:8080**:

```bash
./run.sh              # opens browser automatically (web-only mode)
./run.sh --console    # web UI + console menu together
java -cp out com.sms.Main --web --open   # manual launch
```

Features: view all students, search, add, edit, delete — all from the browser.

## Networking (REST API)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/students` | List all students |
| GET | `/api/students?q=name` | Search |
| GET | `/api/students/{id}` | Get one student |
| POST | `/api/students` | Create student (JSON body) |
| PUT | `/api/students/{id}` | Update student |
| DELETE | `/api/students/{id}` | Delete student |

## Requirements

- Java 17 or later (uses text blocks in `H2StudentRepository`)

## Compile & Run

### Quick start

```bash
cd student-management-system
chmod +x run.sh
./run.sh
```

**IntelliJ / IDE:** Set the working directory to `student-management-system` (or the project root — both work after the path fix). Rebuild the project, then run `Main` with `--web --open`.

### Manual compile

```bash
cd student-management-system
mkdir -p out
find src -name "*.java" > out/sources.txt
javac -d out @out/sources.txt
java -cp out com.sms.Main
```

### With H2 database

1. Download `h2.jar` and place it in `lib/h2.jar`
2. Run: `./run.sh --h2`

## Menu Options

1. **Add Student** — Create a new record (validates all fields)
2. **View All Students** — List every student
3. **Update Student** — Modify program, year, GPA, email
4. **Delete Student** — Remove by student ID
5. **Search** — Find by name, ID, program, or email
6. **Demo Polymorphism** — Display Student, Lecturer, Admin via `Person` references
7. **Demo Concurrent Enrollment** — Process batch enrollments with thread pool
8. **Save & Exit** — Persist data and quit

## Sample Data

Five sample students are pre-loaded in `data/students.csv` (SEU-style programs and Georgian names).

## Design Decisions

- **Repository pattern** separates persistence from business logic, allowing CSV/H2 swap without changing `StudentService`.
- **Manageable interface** formalizes CRUD contract — any storage backend can implement the same operations.
- **HashMap index** alongside ArrayList gives fast lookup while preserving insertion order for display.
- **Daemon auto-save thread** demonstrates concurrency without blocking shutdown.
- **HttpServer** (built into JDK) avoids external web framework dependencies for the networking demo.

## Error Handling

- `InvalidDataException` — validation failures (empty fields, bad GPA/year, parse errors)
- `StudentNotFoundException` — lookup by ID fails
- File I/O and JDBC wrapped in try-catch with meaningful messages
- Console menu catches exceptions and prints user-friendly errors without crashing
