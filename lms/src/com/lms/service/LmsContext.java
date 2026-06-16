package com.lms.service;

import com.lms.persistence.CsvDataRepository;
import com.lms.persistence.LmsData;

/** Facade wiring all LMS services together. */
public class LmsContext {

    public final LmsData data = new LmsData();
    public final CsvDataRepository repository;
    public final StudentService students;
    public final CourseService courses;
    public final EnrollmentService enrollments;
    public final GradeService grades;

    public LmsContext(CsvDataRepository repository) {
        this.repository = repository;
        this.students = new StudentService(data, repository);
        this.courses = new CourseService(data, repository);
        this.enrollments = new EnrollmentService(data, repository, students, courses);
        this.grades = new GradeService(data, repository);
    }

    public void load() throws Exception {
        repository.load(data);
        students.syncFromData();
        courses.syncFromData();
        enrollments.syncFromData();
        grades.syncFromData();
    }

    public void saveAll() throws Exception {
        students.syncToData();
        courses.syncToData();
        enrollments.syncToData();
        grades.syncToData();
        repository.save(data);
    }
}
