package com.sms.service;

import com.sms.exception.InvalidDataException;
import com.sms.exception.StudentNotFoundException;
import com.sms.model.Student;

import java.util.List;

/**
 * INTERFACE defining shared CRUD behavior (contract for persistence layers).
 * StudentService implements this interface — demonstrating abstraction.
 */
public interface Manageable {

    Student create(Student student) throws InvalidDataException;

    Student read(String studentId) throws StudentNotFoundException;

    Student update(Student student) throws InvalidDataException, StudentNotFoundException;

    void delete(String studentId) throws StudentNotFoundException;

    List<Student> findAll();

    List<Student> search(String query);
}
