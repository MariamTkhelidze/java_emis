package com.lms.service;

import com.lms.exception.InvalidDataException;
import java.util.List;

/**
 * INTERFACE: shared CRUD contract — implemented by entity services.
 */
public interface Manageable<T> {

    T create(T item) throws InvalidDataException;

    T read(String id) throws Exception;

    T update(T item) throws Exception;

    void delete(String id) throws Exception;

    List<T> findAll();
}
