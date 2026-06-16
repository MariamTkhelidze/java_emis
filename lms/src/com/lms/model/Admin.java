package com.lms.model;

import com.lms.exception.InvalidDataException;

public class Admin extends Person {

    private String role;

    public Admin(String id, String firstName, String lastName, String email, String role)
            throws InvalidDataException {
        super(id, firstName, lastName, email);
        setRole(role);
    }

    public String getRole() { return role; }

    public void setRole(String role) throws InvalidDataException {
        if (role == null || role.trim().isEmpty()) throw new InvalidDataException("Role is required.");
        this.role = role.trim();
    }

    @Override
    public String displayInfo() {
        return String.format("Admin %s — %s", getFullName(), role);
    }
}
