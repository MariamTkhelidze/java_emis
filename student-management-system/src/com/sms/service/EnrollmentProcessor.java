package com.sms.service;

import com.sms.exception.InvalidDataException;
import com.sms.model.Student;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * CONCURRENCY demo: simulates concurrent enrollment processing
 * using an ExecutorService with multiple worker threads.
 */
public class EnrollmentProcessor {

    private final StudentService studentService;

    public EnrollmentProcessor(StudentService studentService) {
        this.studentService = studentService;
    }

    public List<String> processEnrollments(List<Student> applicants) {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        List<Future<String>> futures = new ArrayList<>();

        for (Student applicant : applicants) {
            Callable<String> task = () -> {
                Thread.sleep(100);
                try {
                    studentService.create(applicant);
                    return "Enrolled: " + applicant.getFullName();
                } catch (InvalidDataException e) {
                    return "Skipped " + applicant.getFullName() + ": " + e.getMessage();
                }
            };
            futures.add(executor.submit(task));
        }

        List<String> results = new ArrayList<>();
        for (Future<String> future : futures) {
            try {
                results.add(future.get());
            } catch (Exception e) {
                results.add("Error: " + e.getMessage());
            }
        }
        executor.shutdown();
        return results;
    }
}
