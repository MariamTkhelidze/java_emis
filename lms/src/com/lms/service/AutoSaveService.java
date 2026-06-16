package com.lms.service;

import com.lms.exception.InvalidDataException;

/** CONCURRENCY: daemon thread auto-saves all LMS data periodically. */
public class AutoSaveService implements Runnable {

    private final Runnable saveAction;
    private final long intervalMs;
    private volatile boolean running = true;

    public AutoSaveService(Runnable saveAction, long intervalMs) {
        this.saveAction = saveAction;
        this.intervalMs = intervalMs;
    }

    public void stop() { running = false; }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(intervalMs);
                if (!running) break;
                saveAction.run();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public static Thread start(Runnable saveAction, long intervalMs) {
        Thread t = new Thread(new AutoSaveService(saveAction, intervalMs), "lms-autosave");
        t.setDaemon(true);
        t.start();
        return t;
    }
}
