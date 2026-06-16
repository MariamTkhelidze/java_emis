package com.lms.network;

import com.lms.exception.*;
import com.lms.model.Course;
import com.lms.model.Enrollment;
import com.lms.model.Grade;
import com.lms.model.Student;
import com.lms.service.LmsContext;
import com.lms.util.JsonUtil;
import com.lms.util.PortUtil;
import com.lms.util.ProjectPaths;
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

/** Serves LMS web UI + REST API (SEU EMIS style). */
public class LmsHttpServer {

    private static final String[] DAYS = {"ორშაბათი", "სამშაბათი", "ოთხშაბათი", "ხუთშაბათი", "პარასკევი"};
    private static final String[] TIMES = {"10:00", "12:00", "14:00", "16:00", "18:00"};

    private final LmsContext ctx;
    private HttpServer server;

    public LmsHttpServer(LmsContext ctx) { this.ctx = ctx; }

    public int startPreferring(int preferred) throws IOException {
        IOException last = null;
        for (int port = preferred; port < preferred + 20; port++) {
            try {
                start(port);
                if (port != preferred) {
                    System.out.println("[LMS Web] Port " + preferred + " busy — using " + port);
                }
                return port;
            } catch (IOException e) {
                stop();
                if (PortUtil.isAddressInUse(e)) { last = e; continue; }
                throw e;
            }
        }
        throw new IOException("No free port", last);
    }

    public void start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/", new ApiHandler());
        server.createContext("/", new StaticHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("[LMS Web] Open → http://localhost:" + port);
    }

    public void stop() {
        if (server != null) { server.stop(0); server = null; }
    }

    private void save() {
        try { ctx.saveAll(); } catch (Exception e) {
            System.err.println("[LMS] Save failed: " + e.getMessage());
        }
    }

    private class ApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            try {
                String method = ex.getRequestMethod();
                String path = ex.getRequestURI().getPath();
                if (path.startsWith("/api/dashboard") && "GET".equals(method)) {
                    dashboard(ex);
                } else if (path.startsWith("/api/students")) {
                    students(ex, method, path);
                } else if (path.startsWith("/api/courses")) {
                    courses(ex, method, path);
                } else if (path.startsWith("/api/enrollments")) {
                    enrollments(ex, method, path);
                } else if (path.startsWith("/api/grades")) {
                    grades(ex, method, path);
                } else {
                    json(ex, 404, JsonUtil.error("Not found"));
                }
            } catch (InvalidDataException e) {
                json(ex, 400, JsonUtil.error(e.getMessage()));
            } catch (StudentNotFoundException | CourseNotFoundException e) {
                json(ex, 404, JsonUtil.error(e.getMessage()));
            } catch (EnrollmentException e) {
                json(ex, 400, JsonUtil.error(e.getMessage()));
            } catch (Exception e) {
                json(ex, 500, JsonUtil.error(e.getMessage()));
            }
        }

        private void dashboard(HttpExchange ex) throws IOException {
            StringBuilder sched = new StringBuilder("[");
            List<Course> courses = ctx.courses.findAll();
            for (int i = 0; i < courses.size(); i++) {
                Course c = courses.get(i);
                if (i > 0) sched.append(",");
                sched.append(String.format(
                        "{\"time\":\"%s\",\"day\":\"%s\",\"title\":\"%s\",\"instructor\":\"%s\","
                                + "\"type\":\"ლექცია/სემინარი\",\"room\":\"%s\",\"hours\":%d,\"code\":\"%s\"}",
                        TIMES[i % TIMES.length], DAYS[i % DAYS.length],
                        esc(c.getTitle()), esc(c.getInstructorName()),
                        i % 2 == 0 ? "ონლაინ/ელექტრონული" : "2-0" + (i + 1),
                        c.getCredits(), esc(c.getCode())));
            }
            sched.append("]");
            String body = String.format(
                    "{\"students\":%d,\"courses\":%d,\"enrollments\":%d,\"grades\":%d,"
                            + "\"balance\":0,\"debt\":-868.30,"
                            + "\"orders\":[{\"id\":845,\"text\":\"შეჩერებული სტატუსი (ფინანსური დავალიანების გამო)\"}],"
                            + "\"notifications\":[{\"id\":1,\"text\":\"აკადემიური კალენდარი განახლდა\"},"
                            + "{\"id\":2,\"text\":\"LMS სისტემა მუშაობს ნორმალურ რეჟიმში\"}],"
                            + "\"schedule\":%s}",
                    ctx.students.count(), ctx.courses.count(),
                    ctx.enrollments.count(), ctx.grades.count(), sched);
            json(ex, 200, body);
        }

        private void students(HttpExchange ex, String method, String path) throws Exception {
            String id = tailId(path, "/api/students/");
            if ("GET".equals(method) && id == null) {
                String q = query(ex, "q");
                List<Student> list = q == null ? ctx.students.findAll() : ctx.students.search(q);
                json(ex, 200, JsonUtil.array(list, JsonUtil::student));
            } else if ("GET".equals(method)) {
                json(ex, 200, JsonUtil.student(ctx.students.read(id)));
            } else if ("POST".equals(method)) {
                Student s = JsonUtil.parseStudent(body(ex));
                ctx.students.create(s); save();
                json(ex, 201, JsonUtil.student(s));
            } else if ("PUT".equals(method) && id != null) {
                Student s = JsonUtil.parseStudent(body(ex));
                ctx.students.update(s); save();
                json(ex, 200, JsonUtil.student(s));
            } else if ("DELETE".equals(method) && id != null) {
                ctx.students.delete(id); save();
                json(ex, 200, JsonUtil.ok());
            } else json(ex, 405, JsonUtil.error("Method not allowed"));
        }

        private void courses(HttpExchange ex, String method, String path) throws Exception {
            String id = tailId(path, "/api/courses/");
            if ("GET".equals(method) && id == null) {
                String q = query(ex, "q");
                List<Course> list = q == null ? ctx.courses.findAll() : ctx.courses.search(q);
                json(ex, 200, JsonUtil.array(list, JsonUtil::course));
            } else if ("GET".equals(method)) {
                json(ex, 200, JsonUtil.course(ctx.courses.read(id)));
            } else if ("POST".equals(method)) {
                Course c = JsonUtil.parseCourse(body(ex));
                ctx.courses.create(c); save();
                json(ex, 201, JsonUtil.course(c));
            } else if ("PUT".equals(method) && id != null) {
                Course c = JsonUtil.parseCourse(body(ex));
                ctx.courses.update(c); save();
                json(ex, 200, JsonUtil.course(c));
            } else if ("DELETE".equals(method) && id != null) {
                ctx.courses.delete(id); save();
                json(ex, 200, JsonUtil.ok());
            } else json(ex, 405, JsonUtil.error("Method not allowed"));
        }

        private void enrollments(HttpExchange ex, String method, String path) throws Exception {
            String id = tailId(path, "/api/enrollments/");
            if ("GET".equals(method) && id == null) {
                json(ex, 200, JsonUtil.array(ctx.enrollments.findAll(), JsonUtil::enrollment));
            } else if ("POST".equals(method)) {
                String json = body(ex);
                String eid = JsonUtil.str(json, "enrollmentId");
                String sid = JsonUtil.str(json, "studentId");
                String cid = JsonUtil.str(json, "courseId");
                Enrollment e = ctx.enrollments.enroll(eid, sid, cid); save();
                json(ex, 201, JsonUtil.enrollment(e));
            } else if ("DELETE".equals(method) && id != null) {
                ctx.enrollments.unenroll(id); save();
                json(ex, 200, JsonUtil.ok());
            } else json(ex, 405, JsonUtil.error("Method not allowed"));
        }

        private void grades(HttpExchange ex, String method, String path) throws Exception {
            String id = tailId(path, "/api/grades/");
            if ("GET".equals(method) && id == null) {
                String sid = query(ex, "studentId");
                if (sid != null) {
                    double avg = ctx.grades.averageForStudent(sid);
                    double gpa = ctx.grades.gpaForStudent(sid);
                    json(ex, 200, String.format("{\"average\":%.1f,\"gpa\":%.2f}", avg, gpa));
                    return;
                }
                json(ex, 200, JsonUtil.array(ctx.grades.findAll(), JsonUtil::grade));
            } else if ("POST".equals(method)) {
                Grade g = JsonUtil.parseGrade(body(ex));
                ctx.grades.create(g); save();
                json(ex, 201, JsonUtil.grade(g));
            } else if ("DELETE".equals(method) && id != null) {
                ctx.grades.delete(id); save();
                json(ex, 200, JsonUtil.ok());
            } else json(ex, 405, JsonUtil.error("Method not allowed"));
        }
    }

    private class StaticHandler implements HttpHandler {
        private final Map<String, String> types = Map.of(
                ".html", "text/html; charset=utf-8",
                ".css", "text/css; charset=utf-8",
                ".js", "application/javascript; charset=utf-8");

        @Override
        public void handle(HttpExchange ex) throws IOException {
            if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
                text(ex, 405, "Method Not Allowed"); return;
            }
            String p = ex.getRequestURI().getPath();
            String file = p.equals("/") ? "index.html" : p.substring(1);
            if (file.contains("..")) { text(ex, 403, "Forbidden"); return; }
            try {
                byte[] bytes = ProjectPaths.loadWebFile(file);
                String ext = file.contains(".") ? file.substring(file.lastIndexOf('.')) : "";
                ex.getResponseHeaders().set("Content-Type", types.getOrDefault(ext, "application/octet-stream"));
                ex.getResponseHeaders().set("Cache-Control", "no-cache");
                ex.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
            } catch (IOException e) {
                text(ex, 404, "Not found");
            }
        }
    }

    private static String tailId(String path, String prefix) {
        return path.startsWith(prefix) && path.length() > prefix.length()
                ? path.substring(prefix.length()) : null;
    }

    private static String query(HttpExchange ex, String key) {
        String q = ex.getRequestURI().getQuery();
        if (q == null) return null;
        for (String part : q.split("&")) {
            if (part.startsWith(key + "=")) {
                return java.net.URLDecoder.decode(part.substring(key.length() + 1), StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    private static String body(HttpExchange ex) throws IOException {
        try (InputStream in = ex.getRequestBody()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private void json(HttpExchange ex, int code, String body) throws IOException {
        byte[] b = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(code, b.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(b); }
    }

    private void text(HttpExchange ex, int code, String body) throws IOException {
        byte[] b = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/plain");
        ex.sendResponseHeaders(code, b.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(b); }
    }
}
