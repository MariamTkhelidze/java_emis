package com.lms.exception;

public class StudentNotFoundException extends Exception {
    public StudentNotFoundException(String id) { super("Student not found: " + id); }
}
