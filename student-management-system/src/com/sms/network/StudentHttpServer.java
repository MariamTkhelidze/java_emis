package com.sms.network;

import com.sms.exception.InvalidDataException;
import com.sms.exception.StudentNotFoundException;
import com.sms.model.Student;
import com.sms.service.StudentService;
import com.sms.util.JsonUtil;
import com.sms.util.PortUtil;
import com.sms.util.ProjectPaths;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * HTTP server serving a browser UI and REST API.
 *
 * Web UI:  GET /
 * API:     GET/POST    /api/students
 *          GET/PUT/DEL /api/students/{id}
 */
public class StudentHttpServer {

    private final StudentService studentService;
    private HttpServer server;
    private int boundPort = -1;

    public StudentHttpServer(StudentService studentService) {
        this.studentService = studentService;
    }

    /** Tries preferredPort, then the next ports until one is free. Returns the port used. */
    public int startPreferring(int preferredPort) throws IOException {
        IOException lastError = null;
        for (int port = preferredPort; port < preferredPort + 20; port++) {
            try {
                start(port);
                if (port != preferredPort) {
                    System.out.println("[Web UI]  Port " + preferredPort + " was busy — using " + port + " instead.");
                }
                return port;
            } catch (IOException e) {
                stop();
                if (PortUtil.isAddressInUse(e)) {
                    lastError = e;
                    continue;
                }
                throw e;
            }
        }
        throw new IOException("No free port between " + preferredPort + " and " + (preferredPort + 19), lastError);
    }

    public int getPort() {
        return boundPort;
    }

    public void start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/students", new ApiHandler());
        server.createContext("/", new StaticHandler());
        server.setExecutor(null);
        server.start();
        boundPort = port;
        System.out.println("[Web UI]  Open in browser → http://localhost:" + port);
        if (!ProjectPaths.webAvailable()) {
            System.err.println("[Web UI]  Warning: web files not found — check web/ folder.");
        }
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
            boundPort = -1;
        }
    }

    private void saveAfterMutation() {
        try {
            studentService.saveToPersistence();
        } catch (InvalidDataException e) {
            System.err.println("[Web] Save failed: " + e.getMessage());
        }
    }

    private class ApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String method = exchange.getRequestMethod();
                String path = exchange.getRequestURI().getPath();
                String id = extractId(path);

                switch (method) {
                    case "GET" -> handleGet(exchange, id);
                    case "POST" -> handlePost(exchange);
                    case "PUT" -> handlePut(exchange, id);
                    case "DELETE" -> handleDelete(exchange, id);
                    default -> sendJson(exchange, 405, JsonUtil.error("Method not allowed"));
                }
            } catch (InvalidDataException e) {
                sendJson(exchange, 400, JsonUtil.error(e.getMessage()));
            } catch (StudentNotFoundException e) {
                sendJson(exchange, 404, JsonUtil.error(e.getMessage()));
            } catch (Exception e) {
                sendJson(exchange, 500, JsonUtil.error(e.getMessage()));
            }
        }

        private void handleGet(HttpExchange exchange, String id) throws IOException,
                StudentNotFoundException {
            if (id != null) {
                Student student = studentService.read(id);
                sendJson(exchange, 200, JsonUtil.studentToJson(student));
                return;
            }
            String query = exchange.getRequestURI().getQuery();
            List<Student> results;
            if (query != null && query.startsWith("q=")) {
                String q = java.net.URLDecoder.decode(query.substring(2), StandardCharsets.UTF_8);
                results = studentService.search(q);
            } else {
                results = studentService.findAll();
            }
            sendJson(exchange, 200, JsonUtil.studentsArray(results));
        }

        private void handlePost(HttpExchange exchange) throws IOException, InvalidDataException {
            String body = readBody(exchange);
            Student student = JsonUtil.parseStudent(body);
            studentService.create(student);
            saveAfterMutation();
            sendJson(exchange, 201, JsonUtil.studentToJson(student));
        }

        private void handlePut(HttpExchange exchange, String id) throws IOException,
                InvalidDataException, StudentNotFoundException {
            if (id == null) {
                sendJson(exchange, 400, JsonUtil.error("Student ID required"));
                return;
            }
            String body = readBody(exchange);
            Student student = JsonUtil.parseStudent(body);
            if (!id.equals(student.getStudentId())) {
                throw new InvalidDataException("URL ID does not match body studentId");
            }
            studentService.update(student);
            saveAfterMutation();
            sendJson(exchange, 200, JsonUtil.studentToJson(student));
        }

        private void handleDelete(HttpExchange exchange, String id) throws IOException,
                StudentNotFoundException {
            if (id == null) {
                sendJson(exchange, 400, JsonUtil.error("Student ID required"));
                return;
            }
            studentService.delete(id);
            saveAfterMutation();
            sendJson(exchange, 200, "{\"ok\":true}");
        }

        private String extractId(String path) {
            String prefix = "/api/students/";
            if (path.startsWith(prefix) && path.length() > prefix.length()) {
                return path.substring(prefix.length());
            }
            return null;
        }
    }

    private class StaticHandler implements HttpHandler {
        private final Map<String, String> mimeTypes = Map.of(
                ".html", "text/html; charset=utf-8",
                ".css", "text/css; charset=utf-8",
                ".js", "application/javascript; charset=utf-8");

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendText(exchange, 405, "Method Not Allowed", "text/plain");
                return;
            }
            String reqPath = exchange.getRequestURI().getPath();
            String fileName = reqPath.equals("/") ? "index.html" : reqPath.substring(1);
            if (fileName.contains("..")) {
                sendText(exchange, 403, "Forbidden", "text/plain");
                return;
            }
            try {
                byte[] bytes = ProjectPaths.loadWebFile(fileName);
                String ext = fileName.contains(".")
                        ? fileName.substring(fileName.lastIndexOf('.')) : "";
                String contentType = mimeTypes.getOrDefault(ext, "application/octet-stream");
                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.getResponseHeaders().set("Cache-Control", "no-cache, no-store, must-revalidate");
                exchange.getResponseHeaders().set("Pragma", "no-cache");
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            } catch (IOException e) {
                sendText(exchange, 404, "Not Found: " + fileName, "text/plain");
            }
        }
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void sendJson(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendText(HttpExchange exchange, int status, String body, String contentType)
            throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
