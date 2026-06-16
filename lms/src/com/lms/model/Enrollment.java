package com.lms.model;

import com.lms.exception.InvalidDataException;

public class Enrollment {

    private String enrollmentId;
    private String studentId;
    private String courseId;

    public Enrollment(String enrollmentId, String studentId, String courseId) throws InvalidDataException {
        setEnrollmentId(enrollmentId);
        setStudentId(studentId);
        setCourseId(courseId);
    }

    public String getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(String enrollmentId) throws InvalidDataException {
        if (enrollmentId == null || enrollmentId.trim().isEmpty()) throw new InvalidDataException("Enrollment ID is required.");
        this.enrollmentId = enrollmentId.trim();
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) throws InvalidDataException {
        if (studentId == null || studentId.trim().isEmpty()) throw new InvalidDataException("Student ID is required.");
        this.studentId = studentId.trim();
    }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) throws InvalidDataException {
        if (courseId == null || courseId.trim().isEmpty()) throw new InvalidDataException("Course ID is required.");
        this.courseId = courseId.trim();
    }

    public String toCsv() { return String.join("|", enrollmentId, studentId, courseId); }

    public static Enrollment fromCsv(String line) throws InvalidDataException {
        String[] p = line.split("\\|", -1);
        return new Enrollment(p[0], p[1], p[2]);
    }
}
