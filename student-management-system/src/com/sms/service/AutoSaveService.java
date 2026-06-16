package com.sms.service;

import com.sms.exception.InvalidDataException;
import com.sms.model.Student;

/**
 * CONCURRENCY demo: background thread that periodically auto-saves student data.
 * Uses a daemon thread so it does not block JVM shutdown.
 */
public class AutoSaveService implements Runnable {

    private final StudentService studentService;
    private final long intervalMs;
    private volatile boolean running = true;

    public AutoSaveService(StudentService studentService, long intervalMs) {
        this.studentService = studentService;
        this.intervalMs = intervalMs;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(intervalMs);
                if (!running) {
                    break;
                }
                studentService.saveToPersistence();
                System.out.println("[AutoSave] Data saved at " + java.time.LocalTime.now());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (InvalidDataException e) {
                System.err.println("[AutoSave] Failed: " + e.getMessage());
            }
        }
    }

    public static Thread startBackground(StudentService service, long intervalMs) {
        Thread thread = new Thread(new AutoSaveService(service, intervalMs), "auto-save");
        thread.setDaemon(true);
        thread.start();
        return thread;
    }
}
