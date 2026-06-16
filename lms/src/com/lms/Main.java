package com.lms;

import com.lms.network.LmsHttpServer;
import com.lms.persistence.CsvDataRepository;
import com.lms.service.AutoSaveService;
import com.lms.service.LmsContext;

import java.awt.Desktop;
import java.net.URI;

/**
 * LMS entry point — web UI (SEU EMIS style) + optional Swing (--swing).
 */
public class Main {

    private static final int HTTP_PORT = 9090;

    public static void main(String[] args) {
        boolean swing = hasFlag(args, "--swing");
        boolean openBrowser = hasFlag(args, "--open") || !swing;

        try {
            var dataDir = com.lms.util.ProjectPaths.resolveDataDir();
            var repository = new CsvDataRepository(dataDir);
            var ctx = new LmsContext(repository);
            ctx.load();
            System.out.println("LMS loaded: " + ctx.students.count() + " students, "
                    + ctx.courses.count() + " courses.");

            AutoSaveService.start(() -> {
                try { ctx.saveAll(); } catch (Exception e) {
                    System.err.println("[AutoSave] " + e.getMessage());
                }
            }, 60_000);

            LmsHttpServer httpServer = new LmsHttpServer(ctx);
            int port = httpServer.startPreferring(HTTP_PORT);
            System.out.println(">>> LMS Website: http://localhost:" + port);

            if (openBrowser) {
                tryOpenBrowser("http://localhost:" + port);
            }

            if (swing) {
                javax.swing.SwingUtilities.invokeLater(() -> {
                    new com.lms.ui.LmsFrame(ctx).setVisible(true);
                });
            } else {
                System.out.println("Web-only mode. Ctrl+C to stop.");
                Runtime.getRuntime().addShutdownHook(new Thread(httpServer::stop));
                Thread.currentThread().join();
            }
        } catch (Exception e) {
            System.err.println("LMS failed: " + e.getMessage());
            e.printStackTrace();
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
        for (String a : args) if (flag.equalsIgnoreCase(a)) return true;
        return false;
    }
}
