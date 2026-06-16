package com.sms.persistence;

import com.sms.exception.InvalidDataException;
import com.sms.model.Student;

import java.util.List;

/**
 * Abstraction for data persistence — allows swapping CSV and H2 implementations.
 */
public interface StudentRepository {

    List<Student> loadAll() throws InvalidDataException;

    void saveAll(List<Student> students) throws InvalidDataException;
}
