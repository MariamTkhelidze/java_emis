package com.lms.model;

import com.lms.exception.InvalidDataException;
import java.util.ArrayList;
import java.util.List;

public class Student extends Person {

    private String studentId;
    private String phone;
    private final List<String> enrolledCourseIds = new ArrayList<>();

    public Student(String id, String firstName, String lastName, String email,
                   String studentId, String phone) throws InvalidDataException {
        super(id, firstName, lastName, email);
        setStudentId(studentId);
        setPhone(phone);
    }

    public String getStudentId() { return studentId; }

    public void setStudentId(String studentId) throws InvalidDataException {
        if (studentId == null || studentId.trim().isEmpty()) throw new InvalidDataException("Student ID is required.");
        this.studentId = studentId.trim();
    }

    public String getPhone() { return phone; }

    public void setPhone(String phone) throws InvalidDataException {
        if (phone == null || phone.trim().isEmpty()) throw new InvalidDataException("Phone is required.");
        this.phone = phone.trim();
    }

    public List<String> getEnrolledCourseIds() { return new ArrayList<>(enrolledCourseIds); }

    public void enrollCourse(String courseId) {
        if (!enrolledCourseIds.contains(courseId)) enrolledCourseIds.add(courseId);
    }

    public void unenrollCourse(String courseId) { enrolledCourseIds.remove(courseId); }

    @Override
    public String displayInfo() {
        return String.format("Student %s (%s) — %d course(s)", getFullName(), studentId, enrolledCourseIds.size());
    }

    public String toCsv() {
        return String.join("|", getId(), getFirstName(), getLastName(), getEmail(),
                studentId, phone, String.join(";", enrolledCourseIds));
    }

    public static Student fromCsv(String line) throws InvalidDataException {
        String[] p = line.split("\\|", -1);
        Student s = new Student(p[0], p[1], p[2], p[3], p[4], p[5]);
        if (p.length > 6 && !p[6].isEmpty()) {
            for (String cid : p[6].split(";")) s.enrollCourse(cid);
        }
        return s;
    }
}
