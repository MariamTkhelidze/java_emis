package com.lms.model;

import com.lms.exception.InvalidDataException;

public class Grade {

    private String gradeId;
    private String studentId;
    private String courseId;
    private String assignmentName;
    private double score;
    private double maxScore;

    public Grade(String gradeId, String studentId, String courseId,
                 String assignmentName, double score, double maxScore) throws InvalidDataException {
        setGradeId(gradeId);
        setStudentId(studentId);
        setCourseId(courseId);
        setAssignmentName(assignmentName);
        setScore(score);
        setMaxScore(maxScore);
    }

    public String getGradeId() { return gradeId; }
    public void setGradeId(String gradeId) throws InvalidDataException {
        if (gradeId == null || gradeId.trim().isEmpty()) throw new InvalidDataException("Grade ID is required.");
        this.gradeId = gradeId.trim();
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

    public String getAssignmentName() { return assignmentName; }
    public void setAssignmentName(String assignmentName) throws InvalidDataException {
        if (assignmentName == null || assignmentName.trim().isEmpty()) throw new InvalidDataException("Assignment name is required.");
        this.assignmentName = assignmentName.trim();
    }

    public double getScore() { return score; }
    public void setScore(double score) throws InvalidDataException {
        if (score < 0) throw new InvalidDataException("Score cannot be negative.");
        this.score = score;
    }

    public double getMaxScore() { return maxScore; }
    public void setMaxScore(double maxScore) throws InvalidDataException {
        if (maxScore <= 0) throw new InvalidDataException("Max score must be positive.");
        this.maxScore = maxScore;
    }

    public double getPercentage() { return (score / maxScore) * 100.0; }

    public String toCsv() {
        return String.join("|", gradeId, studentId, courseId, assignmentName,
                String.valueOf(score), String.valueOf(maxScore));
    }

    public static Grade fromCsv(String line) throws InvalidDataException {
        String[] p = line.split("\\|", -1);
        return new Grade(p[0], p[1], p[2], p[3],
                Double.parseDouble(p[4]), Double.parseDouble(p[5]));
    }
}
