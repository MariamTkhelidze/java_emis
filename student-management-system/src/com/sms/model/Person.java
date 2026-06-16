package com.sms.model;

import com.sms.exception.InvalidDataException;

/**
 * Abstract base class demonstrating INHERITANCE and ENCAPSULATION.
 * Subclasses (Student, Lecturer, Admin) inherit common identity fields
 * and must implement displayInfo() — enabling POLYMORPHISM at runtime.
 */
public abstract class Person {

    private String id;
    private String firstName;
    private String lastName;
    private String email;

    protected Person(String id, String firstName, String lastName, String email)
            throws InvalidDataException {
        setId(id);
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) throws InvalidDataException {
        if (id == null || id.trim().isEmpty()) {
            throw new InvalidDataException("ID cannot be empty.");
        }
        this.id = id.trim();
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) throws InvalidDataException {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new InvalidDataException("First name cannot be empty.");
        }
        this.firstName = firstName.trim();
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) throws InvalidDataException {
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new InvalidDataException("Last name cannot be empty.");
        }
        this.lastName = lastName.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws InvalidDataException {
        if (email == null || !email.contains("@")) {
            throw new InvalidDataException("Email must contain '@'.");
        }
        this.email = email.trim();
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    /** POLYMORPHISM: each subclass provides its own implementation. */
    public abstract String displayInfo();

    @Override
    public String toString() {
        return String.format("[%s] %s <%s>", id, getFullName(), email);
    }
}
