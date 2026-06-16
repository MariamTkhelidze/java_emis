package com.sms.model;

import com.sms.exception.InvalidDataException;

/** Lecturer subclass — demonstrates the same inheritance hierarchy as Student. */
public class Lecturer extends Person {

    private String department;
    private int coursesTaught;

    public Lecturer(String id, String firstName, String lastName, String email,
                    String department, int coursesTaught) throws InvalidDataException {
        super(id, firstName, lastName, email);
        setDepartment(department);
        setCoursesTaught(coursesTaught);
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) throws InvalidDataException {
        if (department == null || department.trim().isEmpty()) {
            throw new InvalidDataException("Department cannot be empty.");
        }
        this.department = department.trim();
    }

    public int getCoursesTaught() {
        return coursesTaught;
    }

    public void setCoursesTaught(int coursesTaught) throws InvalidDataException {
        if (coursesTaught < 0) {
            throw new InvalidDataException("Courses taught cannot be negative.");
        }
        this.coursesTaught = coursesTaught;
    }

    @Override
    public String displayInfo() {
        return String.format(
                "Lecturer: %s | Department: %s | Courses: %d",
                getFullName(), department, coursesTaught);
    }

    @Override
    public String toString() {
        return displayInfo();
    }
}
