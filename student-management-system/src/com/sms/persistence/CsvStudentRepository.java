package com.sms.persistence;

import com.sms.exception.InvalidDataException;
import com.sms.model.Student;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * FILE I/O persistence using CSV format.
 * Demonstrates reading/writing data between application runs.
 */
public class CsvStudentRepository implements StudentRepository {

    private final Path filePath;

    public CsvStudentRepository(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public List<Student> loadAll() throws InvalidDataException {
        List<Student> students = new ArrayList<>();
        if (!Files.exists(filePath)) {
            return students;
        }
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            boolean headerSkipped = false;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (!headerSkipped) {
                    headerSkipped = true;
                    if (line.toLowerCase().startsWith("id,")) {
                        continue;
                    }
                }
                try {
                    students.add(Student.fromCsvLine(line));
                } catch (InvalidDataException e) {
                    throw new InvalidDataException("Failed to parse line: " + line, e);
                } catch (NumberFormatException e) {
                    throw new InvalidDataException("Invalid number in line: " + line, e);
                }
            }
        } catch (IOException e) {
            throw new InvalidDataException("Failed to read file: " + filePath, e);
        }
        return students;
    }

    @Override
    public void saveAll(List<Student> students) throws InvalidDataException {
        try {
            Files.createDirectories(filePath.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
                writer.write("id,firstName,lastName,email,studentId,program,year,gpa");
                writer.newLine();
                for (Student student : students) {
                    writer.write(student.toCsvLine());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new InvalidDataException("Failed to write file: " + filePath, e);
        }
    }
}
