package com.sms.service;

import com.sms.exception.InvalidDataException;
import com.sms.exception.StudentNotFoundException;
import com.sms.model.Student;
import com.sms.persistence.StudentRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Core business logic implementing Manageable interface.
 * Uses COLLECTIONS (ArrayList + HashMap) for in-memory storage and fast lookup.
 */
public class StudentService implements Manageable {

    private final List<Student> students = new ArrayList<>();
    private final Map<String, Student> studentIndex = new HashMap<>();
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public void loadFromPersistence() throws InvalidDataException {
        students.clear();
        studentIndex.clear();
        for (Student student : repository.loadAll()) {
            students.add(student);
            studentIndex.put(student.getStudentId(), student);
        }
    }

    public void saveToPersistence() throws InvalidDataException {
        repository.saveAll(students);
    }

    @Override
    public Student create(Student student) throws InvalidDataException {
        if (studentIndex.containsKey(student.getStudentId())) {
            throw new InvalidDataException(
                    "Student ID already exists: " + student.getStudentId());
        }
        students.add(student);
        studentIndex.put(student.getStudentId(), student);
        return student;
    }

    @Override
    public Student read(String studentId) throws StudentNotFoundException {
        Student student = studentIndex.get(studentId);
        if (student == null) {
            throw new StudentNotFoundException(studentId);
        }
        return student;
    }

    @Override
    public Student update(Student updated) throws InvalidDataException, StudentNotFoundException {
        Student existing = read(updated.getStudentId());
        int index = students.indexOf(existing);
        students.set(index, updated);
        studentIndex.put(updated.getStudentId(), updated);
        return updated;
    }

    @Override
    public void delete(String studentId) throws StudentNotFoundException {
        Student student = read(studentId);
        students.remove(student);
        studentIndex.remove(studentId);
    }

    @Override
    public List<Student> findAll() {
        return new ArrayList<>(students);
    }

    @Override
    public List<Student> search(String query) {
        String lower = query.toLowerCase();
        return students.stream()
                .filter(s -> s.getFullName().toLowerCase().contains(lower)
                        || s.getStudentId().toLowerCase().contains(lower)
                        || s.getProgram().toLowerCase().contains(lower)
                        || s.getEmail().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public int count() {
        return students.size();
    }
}
