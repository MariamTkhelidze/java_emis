package com.lms.service;

import com.lms.exception.InvalidDataException;
import com.lms.exception.StudentNotFoundException;
import com.lms.model.Student;
import com.lms.persistence.CsvDataRepository;
import com.lms.persistence.LmsData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** COLLECTIONS: ArrayList + HashMap for students. */
public class StudentService implements Manageable<Student> {

    private final List<Student> students = new ArrayList<>();
    private final Map<String, Student> index = new HashMap<>();
    private final CsvDataRepository repository;
    private final LmsData data;

    public StudentService(LmsData data, CsvDataRepository repository) {
        this.data = data;
        this.repository = repository;
        syncFromData();
    }

    public void syncFromData() {
        students.clear();
        index.clear();
        for (Student s : data.students) {
            students.add(s);
            index.put(s.getStudentId(), s);
        }
    }

    public void syncToData() {
        data.students.clear();
        data.students.addAll(students);
    }

    public void save() throws InvalidDataException {
        syncToData();
        repository.save(data);
    }

    @Override
    public Student create(Student student) throws InvalidDataException {
        if (index.containsKey(student.getStudentId()))
            throw new InvalidDataException("Student ID already exists: " + student.getStudentId());
        students.add(student);
        index.put(student.getStudentId(), student);
        return student;
    }

    @Override
    public Student read(String studentId) throws StudentNotFoundException {
        Student s = index.get(studentId);
        if (s == null) throw new StudentNotFoundException(studentId);
        return s;
    }

    @Override
    public Student update(Student updated) throws InvalidDataException, StudentNotFoundException {
        Student existing = read(updated.getStudentId());
        int i = students.indexOf(existing);
        students.set(i, updated);
        index.put(updated.getStudentId(), updated);
        return updated;
    }

    @Override
    public void delete(String studentId) throws StudentNotFoundException {
        Student s = read(studentId);
        students.remove(s);
        index.remove(studentId);
    }

    @Override
    public List<Student> findAll() { return new ArrayList<>(students); }

    public List<Student> search(String query) {
        String q = query.toLowerCase();
        return students.stream()
                .filter(s -> s.getFullName().toLowerCase().contains(q)
                        || s.getStudentId().toLowerCase().contains(q)
                        || s.getEmail().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public int count() { return students.size(); }
}
