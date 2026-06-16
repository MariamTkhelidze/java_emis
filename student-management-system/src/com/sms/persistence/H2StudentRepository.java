package com.sms.persistence;

import com.sms.exception.InvalidDataException;
import com.sms.model.Student;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Optional JDBC persistence using embedded H2 database.
 * Provides add/edit/delete/search at the database level.
 * Requires H2 JAR on classpath (see README).
 */
public class H2StudentRepository implements StudentRepository {

    private final String jdbcUrl;

    public H2StudentRepository(String dbPath) {
        this.jdbcUrl = "jdbc:h2:" + dbPath + ";AUTO_SERVER=TRUE";
    }

    public void initSchema() throws InvalidDataException {
        String ddl = """
                CREATE TABLE IF NOT EXISTS students (
                    id VARCHAR(50) PRIMARY KEY,
                    first_name VARCHAR(100) NOT NULL,
                    last_name VARCHAR(100) NOT NULL,
                    email VARCHAR(150) NOT NULL,
                    student_id VARCHAR(50) UNIQUE NOT NULL,
                    program VARCHAR(100) NOT NULL,
                    year INT NOT NULL,
                    gpa DOUBLE NOT NULL
                )
                """;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
        } catch (SQLException e) {
            throw new InvalidDataException("Failed to initialize H2 schema: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Student> loadAll() throws InvalidDataException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY last_name, first_name";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                students.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new InvalidDataException("Failed to load students from H2: " + e.getMessage(), e);
        }
        return students;
    }

    @Override
    public void saveAll(List<Student> students) throws InvalidDataException {
        String deleteAll = "DELETE FROM students";
        String insert = """
                INSERT INTO students (id, first_name, last_name, email, student_id, program, year, gpa)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(deleteAll);
            }
            try (PreparedStatement ps = conn.prepareStatement(insert)) {
                for (Student s : students) {
                    ps.setString(1, s.getId());
                    ps.setString(2, s.getFirstName());
                    ps.setString(3, s.getLastName());
                    ps.setString(4, s.getEmail());
                    ps.setString(5, s.getStudentId());
                    ps.setString(6, s.getProgram());
                    ps.setInt(7, s.getYear());
                    ps.setDouble(8, s.getGpa());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();
        } catch (SQLException e) {
            throw new InvalidDataException("Failed to save students to H2: " + e.getMessage(), e);
        }
    }

    public List<Student> searchByProgram(String program) throws InvalidDataException {
        List<Student> results = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE LOWER(program) LIKE ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + program.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new InvalidDataException("Database search failed: " + e.getMessage(), e);
        }
        return results;
    }

    private Student mapRow(ResultSet rs) throws SQLException, InvalidDataException {
        return new Student(
                rs.getString("id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("student_id"),
                rs.getString("program"),
                rs.getInt("year"),
                rs.getDouble("gpa"));
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, "sa", "");
    }
}
