package com.sms.ui;

import com.sms.exception.InvalidDataException;
import com.sms.exception.StudentNotFoundException;
import com.sms.model.Admin;
import com.sms.model.Lecturer;
import com.sms.model.Person;
import com.sms.model.Student;
import com.sms.service.EnrollmentProcessor;
import com.sms.service.StudentService;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Console-based menu UI — loops until the user chooses to exit.
 * Demonstrates POLYMORPHISM by displaying different Person subtypes.
 */
public class ConsoleMenu {

    private final StudentService studentService;
    private final Scanner scanner;

    public ConsoleMenu(StudentService studentService) {
        this.studentService = studentService;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> addStudent();
                    case "2" -> viewAllStudents();
                    case "3" -> updateStudent();
                    case "4" -> deleteStudent();
                    case "5" -> searchStudents();
                    case "6" -> demoPolymorphism();
                    case "7" -> demoConcurrentEnrollment();
                    case "9" -> openLms();
                    case "8" -> {
                        studentService.saveToPersistence();
                        System.out.println("Data saved. Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Invalid choice. Please enter 1-9.");
                }
            } catch (InvalidDataException e) {
                System.err.println("Data error: " + e.getMessage());
            } catch (StudentNotFoundException e) {
                System.err.println(e.getMessage());
            } catch (Exception e) {
                System.err.println("Unexpected error: " + e.getMessage());
            }
            if (running) {
                System.out.println();
            }
        }
    }

    private void printMenu() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║   Student Management System (SEU EMIS)   ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  1. Add Student                          ║");
        System.out.println("║  2. View All Students                    ║");
        System.out.println("║  3. Update Student                       ║");
        System.out.println("║  4. Delete Student                       ║");
        System.out.println("║  5. Search Students                      ║");
        System.out.println("║  6. Demo Polymorphism (Person hierarchy) ║");
        System.out.println("║  7. Demo Concurrent Enrollment           ║");
        System.out.println("║  8. Save & Exit                          ║");
        System.out.println("║  9. Open LMS → http://localhost:9090     ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.print("Enter choice: ");
    }

    private void addStudent() throws InvalidDataException {
        System.out.println("\n--- Add New Student ---");
        String id = prompt("Internal ID");
        String firstName = prompt("First Name");
        String lastName = prompt("Last Name");
        String email = prompt("Email");
        String studentId = prompt("Student ID (e.g. SEU2024001)");
        String program = prompt("Program (e.g. Computer Science)");
        int year = promptInt("Year (1-6)", 1, 6);
        double gpa = promptDouble("GPA (0.0-4.0)", 0.0, 4.0);

        Student student = new Student(id, firstName, lastName, email,
                studentId, program, year, gpa);
        studentService.create(student);
        System.out.println("Student added successfully!");
        System.out.println(student.displayInfo());
    }

    private void viewAllStudents() {
        List<Student> students = studentService.findAll();
        System.out.println("\n--- All Students (" + students.size() + ") ---");
        if (students.isEmpty()) {
            System.out.println("No students registered.");
            return;
        }
        int num = 1;
        for (Student s : students) {
            System.out.println(num++ + ". " + s.displayInfo());
        }
    }

    private void updateStudent() throws InvalidDataException, StudentNotFoundException {
        String studentId = prompt("Student ID to update");
        Student existing = studentService.read(studentId);
        System.out.println("Current: " + existing.displayInfo());
        System.out.println("(Press Enter to keep current value)");

        String program = promptOptional("Program", existing.getProgram());
        int year = promptIntOptional("Year (1-6)", existing.getYear(), 1, 6);
        double gpa = promptDoubleOptional("GPA (0.0-4.0)", existing.getGpa(), 0.0, 4.0);
        String email = promptOptional("Email", existing.getEmail());

        existing.setProgram(program);
        existing.setYear(year);
        existing.setGpa(gpa);
        existing.setEmail(email);
        studentService.update(existing);
        System.out.println("Student updated!");
        System.out.println(existing.displayInfo());
    }

    private void deleteStudent() throws StudentNotFoundException {
        String studentId = prompt("Student ID to delete");
        Student student = studentService.read(studentId);
        System.out.print("Delete " + student.getFullName() + "? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            studentService.delete(studentId);
            System.out.println("Student deleted.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void searchStudents() {
        String query = prompt("Search (name, ID, program, or email)");
        List<Student> results = studentService.search(query);
        System.out.println("\n--- Search Results (" + results.size() + ") ---");
        if (results.isEmpty()) {
            System.out.println("No matches found.");
            return;
        }
        for (Student s : results) {
            System.out.println("  " + s.displayInfo());
        }
    }

    /** POLYMORPHISM: Person references hold different subclass instances. */
    private void demoPolymorphism() throws InvalidDataException {
        List<Person> people = new ArrayList<>();
        people.add(new Student("P1", "Nino", "Beridze", "nino@seu.edu.ge",
                "SEU2024001", "Computer Science", 2, 3.75));
        people.add(new Lecturer("P2", "Giorgi", "Kvlividze", "giorgi@seu.edu.ge",
                "Informatics", 4));
        people.add(new Admin("P3", "Mariam", "Gvasalia", "mariam@seu.edu.ge",
                "Building A, Room 101", "Registrar"));

        System.out.println("\n--- Polymorphism Demo (Person hierarchy) ---");
        for (Person person : people) {
            System.out.println("  " + person.displayInfo());
        }
        System.out.println("(Each subclass overrides displayInfo() — runtime polymorphism)");
    }

    private void demoConcurrentEnrollment() throws InvalidDataException {
        System.out.println("\n--- Concurrent Enrollment Demo ---");
        List<Student> batch = List.of(
                new Student("E1", "Luka", "Tskhadadze", "luka@seu.edu.ge",
                        "SEU2024E01", "Business Administration", 1, 3.2),
                new Student("E2", "Ana", "Japaridze", "ana@seu.edu.ge",
                        "SEU2024E02", "Law", 1, 3.5),
                new Student("E3", "Davit", "Mchedlishvili", "davit@seu.edu.ge",
                        "SEU2024E03", "Economics", 1, 3.0)
        );
        EnrollmentProcessor processor = new EnrollmentProcessor(studentService);
        List<String> results = processor.processEnrollments(batch);
        results.forEach(r -> System.out.println("  " + r));
    }

    private void openLms() {
        String url = "http://localhost:9090";
        System.out.println("Opening LMS → " + url);
        try {
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().browse(new java.net.URI(url));
            } else {
                System.out.println("Open manually in browser: " + url);
            }
        } catch (Exception e) {
            System.out.println("Open manually in browser: " + url);
        }
    }

    private String prompt(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    private String promptOptional(String label, String current) {
        System.out.print(label + " [" + current + "]: ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? current : input;
    }

    private int promptInt(String label, int min, int max) {
        while (true) {
            try {
                System.out.print(label + ": ");
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value < min || value > max) {
                    System.out.println("Value must be between " + min + " and " + max);
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private int promptIntOptional(String label, int current, int min, int max) throws InvalidDataException {
        System.out.print(label + " [" + current + "]: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return current;
        }
        try {
            int value = Integer.parseInt(input);
            if (value < min || value > max) {
                throw new InvalidDataException("Year must be between " + min + " and " + max);
            }
            return value;
        } catch (NumberFormatException | InvalidDataException e) {
            throw new InvalidDataException("Invalid year: " + input);
        }
    }

    private double promptDouble(String label, double min, double max) {
        while (true) {
            try {
                System.out.print(label + ": ");
                double value = Double.parseDouble(scanner.nextLine().trim());
                if (value < min || value > max) {
                    System.out.println("Value must be between " + min + " and " + max);
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private double promptDoubleOptional(String label, double current, double min, double max)
            throws InvalidDataException {
        System.out.print(label + " [" + current + "]: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return current;
        }
        try {
            double value = Double.parseDouble(input);
            if (value < min || value > max) {
                throw new InvalidDataException("GPA must be between " + min + " and " + max);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new InvalidDataException("Invalid GPA: " + input);
        }
    }
}
