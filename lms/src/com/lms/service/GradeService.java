package com.lms.service;

import com.lms.exception.InvalidDataException;
import com.lms.model.Grade;
import com.lms.persistence.CsvDataRepository;
import com.lms.persistence.LmsData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GradeService implements Manageable<Grade> {

    private final List<Grade> grades = new ArrayList<>();
    private final Map<String, Grade> index = new HashMap<>();
    private final LmsData data;
    private final CsvDataRepository repository;

    public GradeService(LmsData data, CsvDataRepository repository) {
        this.data = data;
        this.repository = repository;
        syncFromData();
    }

    public void syncFromData() {
        grades.clear();
        index.clear();
        for (Grade g : data.grades) {
            grades.add(g);
            index.put(g.getGradeId(), g);
        }
    }

    public void syncToData() {
        data.grades.clear();
        data.grades.addAll(grades);
    }

    public void save() throws InvalidDataException {
        syncToData();
        repository.save(data);
    }

    @Override
    public Grade create(Grade grade) throws InvalidDataException {
        if (index.containsKey(grade.getGradeId()))
            throw new InvalidDataException("Grade ID exists: " + grade.getGradeId());
        grades.add(grade);
        index.put(grade.getGradeId(), grade);
        return grade;
    }

    @Override
    public Grade read(String gradeId) throws InvalidDataException {
        Grade g = index.get(gradeId);
        if (g == null) throw new InvalidDataException("Grade not found: " + gradeId);
        return g;
    }

    @Override
    public Grade update(Grade updated) throws InvalidDataException {
        Grade existing = read(updated.getGradeId());
        grades.set(grades.indexOf(existing), updated);
        index.put(updated.getGradeId(), updated);
        return updated;
    }

    @Override
    public void delete(String gradeId) throws InvalidDataException {
        Grade g = read(gradeId);
        grades.remove(g);
        index.remove(gradeId);
    }

    @Override
    public List<Grade> findAll() { return new ArrayList<>(grades); }

    public double averageForStudent(String studentId) {
        List<Grade> studentGrades = grades.stream()
                .filter(g -> g.getStudentId().equals(studentId))
                .collect(Collectors.toList());
        if (studentGrades.isEmpty()) return 0;
        return studentGrades.stream().mapToDouble(Grade::getPercentage).average().orElse(0);
    }

    public double gpaForStudent(String studentId) {
        double avg = averageForStudent(studentId);
        return Math.round((avg / 100.0 * 4.0) * 100.0) / 100.0;
    }

    public int count() { return grades.size(); }
}
