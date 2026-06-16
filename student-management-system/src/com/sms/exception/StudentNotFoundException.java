package com.sms.exception;

/** Thrown when a student record cannot be found by ID. */
public class StudentNotFoundException extends Exception {

    public StudentNotFoundException(String studentId) {
        super("Student not found with ID: " + studentId);
    }
}
