package com.lms.model;

import com.lms.exception.InvalidDataException;

public class Instructor extends Person {

    private String department;

    public Instructor(String id, String firstName, String lastName, String email, String department)
            throws InvalidDataException {
        super(id, firstName, lastName, email);
        setDepartment(department);
    }

    public String getDepartment() { return department; }

    public void setDepartment(String department) throws InvalidDataException {
        if (department == null || department.trim().isEmpty()) throw new InvalidDataException("Department is required.");
        this.department = department.trim();
    }

    @Override
    public String displayInfo() {
        return String.format("Instructor %s — %s", getFullName(), department);
    }
}
