package com.sms.util;

import com.sms.exception.InvalidDataException;
import com.sms.model.Student;

/**
 * Minimal JSON helpers — no external libraries required.
 */
public final class JsonUtil {
          
    private JsonUtil() {}

    public static String studentToJson(Student s) {
        return String.format(
                "{\"id\":\"%s\",\"studentId\":\"%s\",\"firstName\":\"%s\","
                        + "\"lastName\":\"%s\",\"name\":\"%s\",\"email\":\"%s\","
                        + "\"program\":\"%s\",\"year\":%d,\"gpa\":%.2f}",
                escape(s.getId()), escape(s.getStudentId()),
                escape(s.getFirstName()), escape(s.getLastName()),
                escape(s.getFullName()), escape(s.getEmail()),
                escape(s.getProgram()), s.getYear(), s.getGpa());
    }

    public static String studentsArray(java.util.List<Student> students) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < students.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(studentToJson(students.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    public static String error(String message) {
        return "{\"error\":\"" + escape(message) + "\"}";
    }

    public static Student parseStudent(String json) throws InvalidDataException {
        return new Student(
                extractString(json, "id"),
                extractString(json, "firstName"),
                extractString(json, "lastName"),
                extractString(json, "email"),
                extractString(json, "studentId"),
                extractString(json, "program"),
                (int) extractNumber(json, "year"),
                extractNumber(json, "gpa"));
    }

    public static String extractString(String json, String key) throws InvalidDataException {
        String pattern = "\"" + key + "\"";
        int idx = json.indexOf(pattern);
        if (idx < 0) {
            throw new InvalidDataException("Missing field: " + key);
        }
        int colon = json.indexOf(':', idx);
        int start = json.indexOf('"', colon + 1);
        if (start < 0) {
            throw new InvalidDataException("Invalid JSON for field: " + key);
        }
        int end = start + 1;
        while (end < json.length()) {
            if (json.charAt(end) == '"' && json.charAt(end - 1) != '\\') {
                break;
            }
            end++;
        }
        return unescape(json.substring(start + 1, end));
    }

    public static double extractNumber(String json, String key) throws InvalidDataException {
        String pattern = "\"" + key + "\"";
        int idx = json.indexOf(pattern);
        if (idx < 0) {
            throw new InvalidDataException("Missing field: " + key);
        }
        int colon = json.indexOf(':', idx);
        int end = colon + 1;
        while (end < json.length() && Character.isWhitespace(json.charAt(end))) {
            end++;
        }
        int start = end;
        while (end < json.length() && (Character.isDigit(json.charAt(end))
                || json.charAt(end) == '.' || json.charAt(end) == '-')) {
            end++;
        }
        try {
            return Double.parseDouble(json.substring(start, end));
        } catch (NumberFormatException e) {
            throw new InvalidDataException("Invalid number for field: " + key);
        }
    }

    private static String escape(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private static String unescape(String s) {
        return s.replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r");
    }
}
