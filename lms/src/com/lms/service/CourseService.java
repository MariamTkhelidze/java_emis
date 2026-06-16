package com.lms.service;

import com.lms.exception.CourseNotFoundException;
import com.lms.exception.InvalidDataException;
import com.lms.model.Course;
import com.lms.persistence.CsvDataRepository;
import com.lms.persistence.LmsData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CourseService implements Manageable<Course> {

    private final List<Course> courses = new ArrayList<>();
    private final Map<String, Course> index = new HashMap<>();
    private final CsvDataRepository repository;
    private final LmsData data;

    public CourseService(LmsData data, CsvDataRepository repository) {
        this.data = data;
        this.repository = repository;
        syncFromData();
    }

    public void syncFromData() {
        courses.clear();
        index.clear();
        for (Course c : data.courses) {
            courses.add(c);
            index.put(c.getCourseId(), c);
        }
    }

    public void syncToData() {
        data.courses.clear();
        data.courses.addAll(courses);
    }

    public void save() throws InvalidDataException {
        syncToData();
        repository.save(data);
    }

    @Override
    public Course create(Course course) throws InvalidDataException {
        if (index.containsKey(course.getCourseId()))
            throw new InvalidDataException("Course ID already exists: " + course.getCourseId());
        courses.add(course);
        index.put(course.getCourseId(), course);
        return course;
    }

    @Override
    public Course read(String courseId) throws CourseNotFoundException {
        Course c = index.get(courseId);
        if (c == null) throw new CourseNotFoundException(courseId);
        return c;
    }

    @Override
    public Course update(Course updated) throws InvalidDataException, CourseNotFoundException {
        Course existing = read(updated.getCourseId());
        int i = courses.indexOf(existing);
        courses.set(i, updated);
        index.put(updated.getCourseId(), updated);
        return updated;
    }

    @Override
    public void delete(String courseId) throws CourseNotFoundException {
        Course c = read(courseId);
        courses.remove(c);
        index.remove(courseId);
    }

    @Override
    public List<Course> findAll() { return new ArrayList<>(courses); }

    public List<Course> search(String query) {
        String q = query.toLowerCase();
        return courses.stream()
                .filter(c -> c.getTitle().toLowerCase().contains(q)
                        || c.getCode().toLowerCase().contains(q)
                        || c.getInstructorName().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public int count() { return courses.size(); }
}
