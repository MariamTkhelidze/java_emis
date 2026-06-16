package com.sms.model;

import com.sms.exception.InvalidDataException;

/**
 * Student subclass — extends Person inheritance hierarchy.
 * Overrides displayInfo() and toString() for POLYMORPHISM.
 */
public class Student extends Person {

    private String studentId;
    private String program;
    private int year;
    private double gpa;

    public Student(String id, String firstName, String lastName, String email,
                   String studentId, String program, int year, double gpa)
            throws InvalidDataException {
        super(id, firstName, lastName, email);
        setStudentId(studentId);
        setProgram(program);
        setYear(year);
        setGpa(gpa);
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) throws InvalidDataException {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new InvalidDataException("Student ID cannot be empty.");
        }
        this.studentId = studentId.trim();
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) throws InvalidDataException {
        if (program == null || program.trim().isEmpty()) {
            throw new InvalidDataException("Program cannot be empty.");
        }
        this.program = program.trim();
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) throws InvalidDataException {
        if (year < 1 || year > 6) {
            throw new InvalidDataException("Year must be between 1 and 6.");
        }
        this.year = year;
    }

    public double getGpa() {
        return gpa;
    }

    public void setGpa(double gpa) throws InvalidDataException {
        if (gpa < 0.0 || gpa > 4.0) {
            throw new InvalidDataException("GPA must be between 0.0 and 4.0.");
        }
        this.gpa = gpa;
    }

    @Override
    public String displayInfo() {
        return String.format(
                "Student: %s | ID: %s | Program: %s | Year: %d | GPA: %.2f",
                getFullName(), studentId, program, year, gpa);
    }

    @Override
    public String toString() {
        return displayInfo();
    }

    /** CSV format: id,firstName,lastName,email,studentId,program,year,gpa */
    public String toCsvLine() {
        return String.join(",",
                getId(), getFirstName(), getLastName(), getEmail(),
                studentId, program, String.valueOf(year), String.valueOf(gpa));
    }

    public static Student fromCsvLine(String line) throws InvalidDataException {
        String[] parts = line.split(",", -1);
        if (parts.length < 8) {
            throw new InvalidDataException("Invalid CSV line: " + line);
        }
        return new Student(
                parts[0], parts[1], parts[2], parts[3],
                parts[4], parts[5],
                Integer.parseInt(parts[6].trim()),
                Double.parseDouble(parts[7].trim()));
    }
}
