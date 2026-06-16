package com.lms.util;

import com.lms.exception.InvalidDataException;
import com.lms.model.Course;
import com.lms.model.Enrollment;
import com.lms.model.Grade;
import com.lms.model.Student;

import java.util.List;

public final class JsonUtil {

    private JsonUtil() {}

    public static String error(String msg) {
        return "{\"error\":\"" + esc(msg) + "\"}";
    }

    public static String ok() { return "{\"ok\":true}"; }

    public static String student(Student s) {
        return String.format(
                "{\"id\":\"%s\",\"studentId\":\"%s\",\"firstName\":\"%s\",\"lastName\":\"%s\","
                        + "\"name\":\"%s\",\"email\":\"%s\",\"phone\":\"%s\",\"courses\":%d}",
                esc(s.getId()), esc(s.getStudentId()), esc(s.getFirstName()), esc(s.getLastName()),
                esc(s.getFullName()), esc(s.getEmail()), esc(s.getPhone()),
                s.getEnrolledCourseIds().size());
    }

    public static String course(Course c) {
        return String.format(
                "{\"courseId\":\"%s\",\"code\":\"%s\",\"title\":\"%s\",\"instructor\":\"%s\","
                        + "\"credits\":%d,\"capacity\":%d,\"enrolled\":%d}",
                esc(c.getCourseId()), esc(c.getCode()), esc(c.getTitle()), esc(c.getInstructorName()),
                c.getCredits(), c.getCapacity(), c.getEnrolledCount());
    }

    public static String enrollment(Enrollment e) {
        return String.format("{\"enrollmentId\":\"%s\",\"studentId\":\"%s\",\"courseId\":\"%s\"}",
                esc(e.getEnrollmentId()), esc(e.getStudentId()), esc(e.getCourseId()));
    }

    public static String grade(Grade g) {
        return String.format(
                "{\"gradeId\":\"%s\",\"studentId\":\"%s\",\"courseId\":\"%s\",\"assignment\":\"%s\","
                        + "\"score\":%.1f,\"maxScore\":%.1f,\"percent\":%.1f}",
                esc(g.getGradeId()), esc(g.getStudentId()), esc(g.getCourseId()),
                esc(g.getAssignmentName()), g.getScore(), g.getMaxScore(), g.getPercentage());
    }

    public static <T> String array(List<T> items, java.util.function.Function<T, String> mapper) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(mapper.apply(items.get(i)));
        }
        return sb.append("]").toString();
    }

    public static Student parseStudent(String json) throws InvalidDataException {
        return new Student(
                str(json, "id"), str(json, "firstName"), str(json, "lastName"),
                str(json, "email"), str(json, "studentId"), str(json, "phone"));
    }

    public static Course parseCourse(String json) throws InvalidDataException {
        int enrolled = json.contains("\"enrolled\"") ? (int) num(json, "enrolled") : 0;
        return new Course(
                str(json, "courseId"), str(json, "code"), str(json, "title"),
                str(json, "instructor"), (int) num(json, "credits"),
                (int) num(json, "capacity"), enrolled);
    }

    public static Grade parseGrade(String json) throws InvalidDataException {
        return new Grade(
                str(json, "gradeId"), str(json, "studentId"), str(json, "courseId"),
                str(json, "assignment"), num(json, "score"), num(json, "maxScore"));
    }

    public static String str(String json, String key) throws InvalidDataException {
        String p = "\"" + key + "\"";
        int i = json.indexOf(p);
        if (i < 0) throw new InvalidDataException("Missing: " + key);
        int start = json.indexOf('"', json.indexOf(':', i) + 1) + 1;
        int end = start;
        while (end < json.length() && !(json.charAt(end) == '"' && json.charAt(end - 1) != '\\')) end++;
        return json.substring(start, end);
    }

    public static double num(String json, String key) throws InvalidDataException {
        String p = "\"" + key + "\"";
        int i = json.indexOf(p);
        if (i < 0) throw new InvalidDataException("Missing: " + key);
        int c = json.indexOf(':', i) + 1;
        while (c < json.length() && !Character.isDigit(json.charAt(c)) && json.charAt(c) != '-') c++;
        int e = c;
        while (e < json.length() && (Character.isDigit(json.charAt(e)) || json.charAt(e) == '.' || json.charAt(e) == '-')) e++;
        return Double.parseDouble(json.substring(c, e));
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
