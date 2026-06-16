package com.lms.persistence;

import com.lms.model.Course;
import com.lms.model.Enrollment;
import com.lms.model.Grade;
import com.lms.model.Student;

import java.util.ArrayList;
import java.util.List;

/** Container for all in-memory LMS entities passed to persistence layer. */
public class LmsData {

    public final List<Student> students = new ArrayList<>();
    public final List<Course> courses = new ArrayList<>();
    public final List<Enrollment> enrollments = new ArrayList<>();
    public final List<Grade> grades = new ArrayList<>();
}
