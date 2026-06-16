package com.lms.exception;

public class CourseNotFoundException extends Exception {
    public CourseNotFoundException(String id) { super("Course not found: " + id); }
}
