package com.lms.service;

import com.lms.exception.CourseNotFoundException;
import com.lms.exception.EnrollmentException;
import com.lms.exception.InvalidDataException;
import com.lms.exception.StudentNotFoundException;
import com.lms.model.Enrollment;
import com.lms.persistence.CsvDataRepository;
import com.lms.persistence.LmsData;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class EnrollmentService {

    private final List<Enrollment> enrollments = new ArrayList<>();
    private final LmsData data;
    private final CsvDataRepository repository;
    private final StudentService studentService;
    private final CourseService courseService;

    public EnrollmentService(LmsData data, CsvDataRepository repository,
                             StudentService studentService, CourseService courseService) {
        this.data = data;
        this.repository = repository;
        this.studentService = studentService;
        this.courseService = courseService;
        syncFromData();
    }

    public void syncFromData() {
        enrollments.clear();
        enrollments.addAll(data.enrollments);
    }

    public void syncToData() {
        data.enrollments.clear();
        data.enrollments.addAll(enrollments);
    }

    public void save() throws InvalidDataException {
        syncToData();
        repository.save(data);
    }

    public Enrollment enroll(String enrollmentId, String studentId, String courseId)
            throws EnrollmentException, InvalidDataException {
        try {
            var student = studentService.read(studentId);
            var course = courseService.read(courseId);
            if (!course.hasSpace())
                throw new EnrollmentException("Course " + course.getCode() + " is full.");
            boolean exists = enrollments.stream()
                    .anyMatch(e -> e.getStudentId().equals(studentId) && e.getCourseId().equals(courseId));
            if (exists) throw new EnrollmentException("Student already enrolled in this course.");
            Enrollment e = new Enrollment(enrollmentId, studentId, courseId);
            enrollments.add(e);
            student.enrollCourse(courseId);
            course.setEnrolledCount(course.getEnrolledCount() + 1);
            return e;
        } catch (StudentNotFoundException e) {
            throw new EnrollmentException(e.getMessage());
        } catch (CourseNotFoundException e) {
            throw new EnrollmentException(e.getMessage());
        }
    }

    public void unenroll(String enrollmentId) throws EnrollmentException, InvalidDataException {
        Enrollment e = enrollments.stream()
                .filter(x -> x.getEnrollmentId().equals(enrollmentId))
                .findFirst()
                .orElseThrow(() -> new EnrollmentException("Enrollment not found: " + enrollmentId));
        try {
            var student = studentService.read(e.getStudentId());
            var course = courseService.read(e.getCourseId());
            student.unenrollCourse(e.getCourseId());
            course.setEnrolledCount(Math.max(0, course.getEnrolledCount() - 1));
            enrollments.remove(e);
        } catch (StudentNotFoundException | CourseNotFoundException ex) {
            throw new EnrollmentException(ex.getMessage());
        }
    }

    public List<Enrollment> findAll() { return new ArrayList<>(enrollments); }

    public int count() { return enrollments.size(); }
}
