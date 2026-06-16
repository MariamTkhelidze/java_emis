package com.sms;

import com.sms.exception.InvalidDataException;
import com.sms.network.StudentHttpServer;
import com.sms.persistence.CsvStudentRepository;
import com.sms.persistence.H2StudentRepository;
import com.sms.persistence.StudentRepository;
import com.sms.service.AutoSaveService;
import com.sms.service.StudentService;
import com.sms.ui.ConsoleMenu;
import com.sms.util.ProjectPaths;

import java.awt.Desktop;
import java.net.URI;
import java.nio.file.Path;

/**
 * Entry point for the Student Management System.
 * Wires together persistence, services, networking, and the console UI.
 */
public class Main {

    private static final Path DATA_DIR = ProjectPaths.resolveDataDir();
    private static final Path CSV_FILE = DATA_DIR.resolve("students.csv");
    private static final String H2_DB = DATA_DIR.resolve("sms_db").toString();
    private static final int HTTP_PORT = 8080;

    public static void main(String[] args) {
        boolean webOnly = hasFlag(args, "--web");
        boolean openBrowser = hasFlag(args, "--open");
        boolean consoleMode = hasFlag(args, "--console");

        System.out.println("Starting Student Management System (SMS — browser UI)...\n");

        StudentRepository repository = selectRepository(args);
        StudentService studentService = new StudentService(repository);

        try {
            studentService.loadFromPersistence();
            System.out.println("Loaded " + studentService.count() + " student(s) from storage.");
        } catch (InvalidDataException e) {
            System.err.println("Warning: Could not load data — " + e.getMessage());
        }

        AutoSaveService.startBackground(studentService, 60_000);

        StudentHttpServer httpServer = null;
        int httpPort = HTTP_PORT;
        try {
            httpServer = new StudentHttpServer(studentService);
            httpPort = httpServer.startPreferring(HTTP_PORT);
            System.out.println(">>> Browser UI: http://localhost:" + httpPort + "  (hard-refresh: Ctrl+Shift+R)");
            if (openBrowser || webOnly) {
                tryOpenBrowser("http://localhost:" + httpPort);
            }
        } catch (Exception e) {
            System.err.println("HTTP server not started: " + e.getMessage());
        }

        if (webOnly) {
            runWebOnly(httpServer, studentService);
        } else if (consoleMode) {
            ConsoleMenu menu = new ConsoleMenu(studentService);
            menu.run();
        } else {
            System.out.println();
            if (httpServer != null) {
                System.out.println("  Browser UI:  http://localhost:" + httpPort);
            }
            System.out.println("  Console menu is also available below.");
            System.out.println("  Tip: use --web to run browser-only, --open to auto-open browser.");
            System.out.println();
            ConsoleMenu menu = new ConsoleMenu(studentService);
            menu.run();
        }

        if (httpServer != null) {
            httpServer.stop();
        }
    }

    private static void runWebOnly(StudentHttpServer httpServer, StudentService studentService) {
        System.out.println("Running in web-only mode. Press Ctrl+C to stop.");
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (httpServer != null) httpServer.stop();
            try {
                studentService.saveToPersistence();
                System.out.println("Data saved. Goodbye!");
            } catch (InvalidDataException e) {
                System.err.println("Save failed: " + e.getMessage());
            }
        }));
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void tryOpenBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
            }
        } catch (Exception e) {
            System.out.println("Open manually: " + url);
        }
    }

    private static boolean hasFlag(String[] args, String flag) {
        for (String arg : args) {
            if (flag.equalsIgnoreCase(arg)) {
                return true;
            }
        }
        return false;
    }

    private static StudentRepository selectRepository(String[] args) {
        boolean useH2 = hasFlag(args, "--h2");
        if (useH2) {
            try {
                H2StudentRepository h2 = new H2StudentRepository(H2_DB);
                h2.initSchema();
                System.out.println("Using H2 database: " + H2_DB);
                return h2;
            } catch (InvalidDataException e) {
                System.err.println("H2 unavailable (" + e.getMessage() + "), falling back to CSV.");
            }
        }
        System.out.println("Using CSV file: " + CSV_FILE.toAbsolutePath());
        return new CsvStudentRepository(CSV_FILE);
    }
}
