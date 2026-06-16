package com.sms.model;

import com.sms.exception.InvalidDataException;

/** Admin subclass — completes the Person inheritance hierarchy. */
public class Admin extends Person {

    private String office;
    private String role;

    public Admin(String id, String firstName, String lastName, String email,
                 String office, String role) throws InvalidDataException {
        super(id, firstName, lastName, email);
        setOffice(office);
        setRole(role);
    }

    public String getOffice() {
        return office;
    }

    public void setOffice(String office) throws InvalidDataException {
        if (office == null || office.trim().isEmpty()) {
            throw new InvalidDataException("Office cannot be empty.");
        }
        this.office = office.trim();
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) throws InvalidDataException {
        if (role == null || role.trim().isEmpty()) {
            throw new InvalidDataException("Role cannot be empty.");
        }
        this.role = role.trim();
    }

    @Override
    public String displayInfo() {
        return String.format(
                "Admin: %s | Office: %s | Role: %s",
                getFullName(), office, role);
    }

    @Override
    public String toString() {
        return displayInfo();
    }
}
