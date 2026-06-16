package com.lms.persistence;

import com.lms.exception.InvalidDataException;
import com.lms.model.Course;
import com.lms.model.Enrollment;
import com.lms.model.Grade;
import com.lms.model.Student;

import java.util.List;

public interface DataRepository {
    void load(LmsData data) throws InvalidDataException;
    void save(LmsData data) throws InvalidDataException;
}
