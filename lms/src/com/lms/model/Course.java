package com.lms.model;

import com.lms.exception.InvalidDataException;

public class Course {

    private String courseId;
    private String code;
    private String title;
    private String instructorName;
    private int credits;
    private int capacity;
    private int enrolledCount;

    public Course(String courseId, String code, String title, String instructorName,
                  int credits, int capacity, int enrolledCount) throws InvalidDataException {
        setCourseId(courseId);
        setCode(code);
        setTitle(title);
        setInstructorName(instructorName);
        setCredits(credits);
        setCapacity(capacity);
        this.enrolledCount = Math.max(0, enrolledCount);
    }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) throws InvalidDataException {
        if (courseId == null || courseId.trim().isEmpty()) throw new InvalidDataException("Course ID is required.");
        this.courseId = courseId.trim();
    }

    public String getCode() { return code; }
    public void setCode(String code) throws InvalidDataException {
        if (code == null || code.trim().isEmpty()) throw new InvalidDataException("Course code is required.");
        this.code = code.trim();
    }

    public String getTitle() { return title; }
    public void setTitle(String title) throws InvalidDataException {
        if (title == null || title.trim().isEmpty()) throw new InvalidDataException("Title is required.");
        this.title = title.trim();
    }

    public String getInstructorName() { return instructorName; }
    public void setInstructorName(String instructorName) throws InvalidDataException {
        if (instructorName == null || instructorName.trim().isEmpty()) throw new InvalidDataException("Instructor is required.");
        this.instructorName = instructorName.trim();
    }

    public int getCredits() { return credits; }
    public void setCredits(int credits) throws InvalidDataException {
        if (credits < 1 || credits > 12) throw new InvalidDataException("Credits must be 1–12.");
        this.credits = credits;
    }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) throws InvalidDataException {
        if (capacity < 1) throw new InvalidDataException("Capacity must be at least 1.");
        this.capacity = capacity;
    }

    public int getEnrolledCount() { return enrolledCount; }
    public void setEnrolledCount(int enrolledCount) { this.enrolledCount = Math.max(0, enrolledCount); }

    public boolean hasSpace() { return enrolledCount < capacity; }

    public String toCsv() {
        return String.join("|", courseId, code, title, instructorName,
                String.valueOf(credits), String.valueOf(capacity), String.valueOf(enrolledCount));
    }

    public static Course fromCsv(String line) throws InvalidDataException {
        String[] p = line.split("\\|", -1);
        return new Course(p[0], p[1], p[2], p[3],
                Integer.parseInt(p[4]), Integer.parseInt(p[5]), Integer.parseInt(p[6]));
    }
}
