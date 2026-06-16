package com.lms.service;

import com.lms.exception.EnrollmentException;
import com.lms.exception.InvalidDataException;
import com.lms.model.Enrollment;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/** CONCURRENCY: parallel enrollment processing simulation. */
public class EnrollmentProcessor {

    private final EnrollmentService enrollmentService;

    public EnrollmentProcessor(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    public List<String> processBatch(List<EnrollmentRequest> requests) {
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<String>> futures = new ArrayList<>();
        for (EnrollmentRequest req : requests) {
            futures.add(pool.submit(() -> {
                try {
                    enrollmentService.enroll(req.enrollmentId(), req.studentId(), req.courseId());
                    return "Enrolled " + req.studentId() + " → " + req.courseId();
                } catch (EnrollmentException | InvalidDataException e) {
                    return "Skipped: " + e.getMessage();
                }
            }));
        }
        List<String> results = new ArrayList<>();
        for (Future<String> f : futures) {
            try { results.add(f.get()); }
            catch (Exception e) { results.add("Error: " + e.getMessage()); }
        }
        pool.shutdown();
        return results;
    }

    public record EnrollmentRequest(String enrollmentId, String studentId, String courseId) {}
}
