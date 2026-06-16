package com.lms.persistence;

import com.lms.exception.InvalidDataException;
import com.lms.model.Course;
import com.lms.model.Enrollment;
import com.lms.model.Grade;
import com.lms.model.Student;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** FILE I/O: CSV persistence for all LMS entities. */
public class CsvDataRepository implements DataRepository {

    private final Path studentsFile;
    private final Path coursesFile;
    private final Path enrollmentsFile;
    private final Path gradesFile;

    public CsvDataRepository(Path dataDir) {
        this.studentsFile = dataDir.resolve("students.csv");
        this.coursesFile = dataDir.resolve("courses.csv");
        this.enrollmentsFile = dataDir.resolve("enrollments.csv");
        this.gradesFile = dataDir.resolve("grades.csv");
    }

    @Override
    public void load(LmsData data) throws InvalidDataException {
        data.students.clear();
        data.courses.clear();
        data.enrollments.clear();
        data.grades.clear();
        data.students.addAll(readStudents());
        data.courses.addAll(readCourses());
        data.enrollments.addAll(readEnrollments());
        data.grades.addAll(readGrades());
    }

    @Override
    public void save(LmsData data) throws InvalidDataException {
        try {
            Files.createDirectories(studentsFile.getParent());
            writeLines(studentsFile, "id|firstName|lastName|email|studentId|phone|courses",
                    data.students.stream().map(Student::toCsv).toList());
            writeLines(coursesFile, "courseId|code|title|instructor|credits|capacity|enrolled",
                    data.courses.stream().map(Course::toCsv).toList());
            writeLines(enrollmentsFile, "enrollmentId|studentId|courseId",
                    data.enrollments.stream().map(Enrollment::toCsv).toList());
            writeLines(gradesFile, "gradeId|studentId|courseId|assignment|score|maxScore",
                    data.grades.stream().map(Grade::toCsv).toList());
        } catch (IOException e) {
            throw new InvalidDataException("Failed to save data: " + e.getMessage(), e);
        }
    }

    private List<Student> readStudents() throws InvalidDataException {
        return readFile(studentsFile, Student::fromCsv);
    }

    private List<Course> readCourses() throws InvalidDataException {
        return readFile(coursesFile, Course::fromCsv);
    }

    private List<Enrollment> readEnrollments() throws InvalidDataException {
        return readFile(enrollmentsFile, Enrollment::fromCsv);
    }

    private List<Grade> readGrades() throws InvalidDataException {
        return readFile(gradesFile, Grade::fromCsv);
    }

    private <T> List<T> readFile(Path file, LineParser<T> parser) throws InvalidDataException {
        List<T> list = new ArrayList<>();
        if (!Files.exists(file)) return list;
        try (BufferedReader r = Files.newBufferedReader(file)) {
            String line;
            boolean skipHeader = true;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (skipHeader) { skipHeader = false; continue; }
                try {
                    list.add(parser.parse(line));
                } catch (Exception e) {
                    throw new InvalidDataException("Bad line in " + file.getFileName() + ": " + line, e);
                }
            }
        } catch (IOException e) {
            throw new InvalidDataException("Failed to read " + file, e);
        }
        return list;
    }

    private void writeLines(Path file, String header, List<String> lines) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(file)) {
            w.write(header);
            w.newLine();
            for (String line : lines) {
                w.write(line);
                w.newLine();
            }
        }
    }

    @FunctionalInterface
    private interface LineParser<T> {
        T parse(String line) throws InvalidDataException;
    }
}
