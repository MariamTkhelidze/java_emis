# LMS — Learning Management System

A Java Swing desktop application demonstrating core OOP paradigms with a modern, responsive GUI for managing students, courses, enrollments, and grades.

## Architecture

```
com.lms/
├── Main.java
├── model/           Person → Student, Instructor, Admin; Course, Enrollment, Grade
├── exception/       Custom checked exceptions
├── service/         CRUD services, enrollment logic, auto-save, concurrency
├── persistence/     CSV file I/O (optional H2 extension point)
├── network/         REST-like HttpServer API
├── util/            Project path resolution
└── ui/
    ├── LmsFrame.java       Main window (sidebar + CardLayout)
    ├── theme/UiTheme.java  Colors, fonts, styled components
    └── panels/             Dashboard, Students, Courses, Enrollments, Grades
```

### Inheritance hierarchy

```
Person (abstract)
 ├── Student
 ├── Instructor
 └── Admin
```

## UI Design

| Element | Value |
|---------|-------|
| Primary | `#2563EB` (blue) |
| Sidebar | `#1E293B` (dark slate) |
| Background | `#F1F5F9` |
| Cards | White with subtle border |
| Typography | Segoe UI, clear hierarchy |

- **Sidebar navigation** switches between Dashboard, Students, Courses, Enrollments, Grades
- **Responsive layout** using `BorderLayout`, `GridBagLayout`, `GridLayout`, `CardLayout` — no fixed-size-only layouts
- **JTable** lists with styled headers and row hover selection
- **Forms** use labeled dialogs with validation and error messages

## OOP Concepts

| Concept | Implementation |
|---------|----------------|
| Inheritance | `Person` → `Student`, `Instructor`, `Admin` |
| Encapsulation | Private fields + validated setters on all models |
| Polymorphism | `displayInfo()` overridden per `Person` subclass |
| Abstraction | `Manageable<T>` interface, `DataRepository` |
| Collections | `ArrayList` + `HashMap` in student/course/grade services |
| File I/O | `CsvDataRepository` — 4 CSV files in `data/` |
| Exceptions | `InvalidDataException`, `StudentNotFoundException`, `CourseNotFoundException`, `EnrollmentException` |
| Concurrency | `AutoSaveService` daemon thread; `EnrollmentProcessor` thread pool |
| Networking | `LmsHttpServer` on port 8081 (`/api/stats`, `/api/courses`) |
| GUI | Swing with custom modern theme (`UiTheme`) |

## Requirements

- Java 17+

## Compile & Run

```bash
cd lms
chmod +x run.sh
./run.sh
```

Manual:

```bash
mkdir -p out
find src -name "*.java" > out/sources.txt
javac -d out @out/sources.txt
java -cp out com.lms.Main
```

**IntelliJ:** Add `lms/src` as a source folder (or open `lms` as module). Set working directory to `lms`.

## HTTP API (bonus)

```bash
curl http://localhost:8081/api/stats
curl http://localhost:8081/api/courses
```

## Sample Data

Pre-loaded in `data/`: 5 students, 5 courses, 5 enrollments, 5 grades.
