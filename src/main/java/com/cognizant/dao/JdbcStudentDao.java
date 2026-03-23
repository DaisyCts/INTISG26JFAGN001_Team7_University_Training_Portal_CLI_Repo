package com.cognizant.dao;

import com.cognizant.model.Student;
import com.cognizant.util.DbConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcStudentDao implements StudentDao {

    @Override
    public Student create(Student s) {
        final String sql = "INSERT INTO students (first_name, last_name, email, enrollment_no) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, s.getFirstName());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getEnrollmentNo());

            int rows = ps.executeUpdate();
            if (rows != 1) {
                throw new RuntimeException("Insert failed, affected rows: " + rows);
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    s.setId(rs.getInt(1));
                }
            }
            return findById(s.getId());

        } catch (SQLIntegrityConstraintViolationException dup) {
            // Likely UNIQUE violation on email or enrollment_no
            throw new RuntimeException("Duplicate key (email or enrollment_no): " + s.getEmail() + ", " + s.getEnrollmentNo(), dup);
        } catch (SQLException ex) {
            throw new RuntimeException("Error inserting student", ex);
        }
    }

    @Override
    public Student findById(int id) {
        final String sql = "SELECT id, first_name, last_name, email, enrollment_no, " +
                "DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created_at " +
                "FROM students WHERE id = ?";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
            return null;

        } catch (SQLException ex) {
            throw new RuntimeException("Error fetching student id=" + id, ex);
        }
    }

    @Override
    public List<Student> findAll() {
        final String sql = "SELECT id, first_name, last_name, email, enrollment_no, " +
                "DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created_at " +
                "FROM students ORDER BY id";

        List<Student> list = new ArrayList<>();

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;

        } catch (SQLException ex) {
            throw new RuntimeException("Error fetching all students", ex);
        }
    }

    @Override
    public boolean update(Student s) {
        if (s.getId() == 0) {
            throw new IllegalArgumentException("Student id must be set for update");
        }

        final String sql = "UPDATE students SET first_name = ?, last_name = ?, email = ?, enrollment_no = ? " +
                "WHERE id = ?";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getFirstName());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getEnrollmentNo());
            ps.setInt(5, s.getId());

            int rows = ps.executeUpdate();
            return rows == 1;

        } catch (SQLIntegrityConstraintViolationException dup) {
            throw new RuntimeException("Duplicate key (email or enrollment_no): " + s.getEmail() + ", " + s.getEnrollmentNo(), dup);
        } catch (SQLException ex) {
            throw new RuntimeException("Error updating student id=" + s.getId(), ex);
        }
    }

    @Override
    public boolean delete(int id) {
        final String sql = "DELETE FROM students WHERE id = ?";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            return rows == 1;

        } catch (SQLException ex) {
            throw new RuntimeException("Error deleting student id=" + id, ex);
        }
    }

    @Override
    public Student findByEmail(String email) {
        final String sql = "SELECT id, first_name, last_name, email, enrollment_no, " +
                "DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created_at " +
                "FROM students WHERE email = ?";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
            return null;

        } catch (SQLException ex) {
            throw new RuntimeException("Error fetching student by email=" + email, ex);
        }
    }

    @Override
    public Student findByEnrollmentNo(String enrollmentNo) {
        final String sql = "SELECT id, first_name, last_name, email, enrollment_no, " +
                "DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created_at " +
                "FROM students WHERE enrollment_no = ?";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, enrollmentNo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
            return null;

        } catch (SQLException ex) {
            throw new RuntimeException("Error fetching student by enrollment_no=" + enrollmentNo, ex);
        }
    }

    // --- helper mapper ---
    private Student mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String first = rs.getString("first_name");
        String last = rs.getString("last_name");
        String email = rs.getString("email");
        String enr = rs.getString("enrollment_no");
        String createdAt = rs.getString("created_at"); // already formatted as string
        return new Student(id, first, last, email, enr, createdAt);
    }
}
