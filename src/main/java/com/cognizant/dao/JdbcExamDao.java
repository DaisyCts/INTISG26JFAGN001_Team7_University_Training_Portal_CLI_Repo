package com.cognizant.dao;

import com.cognizant.model.Exam;
import com.cognizant.util.DbConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcExamDao implements ExamDao {

    @Override
    public Exam create(Exam e) {
        final String sql = "INSERT INTO exams (course_id, name, exam_date, max_marks) VALUES (?, ?, ?, ?)";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, e.getCourseId());
            ps.setString(2, e.getName());
            ps.setString(3, e.getExamDate());  // expects "YYYY-MM-DD"
            ps.setInt(4, e.getMaxMarks());

            int rows = ps.executeUpdate();
            if (rows != 1) {
                throw new RuntimeException("Insert failed, affected rows: " + rows);
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    e.setId(rs.getInt(1));
                }
            }
            return e;

        } catch (SQLIntegrityConstraintViolationException fk) {
            // likely invalid course_id (FK violation)
            throw new RuntimeException("Invalid course_id (no such course): " + e.getCourseId(), fk);
        } catch (SQLException ex) {
            throw new RuntimeException("Error inserting exam", ex);
        }
    }

    @Override
    public Exam findById(int id) {
        final String sql = "SELECT id, course_id, name, " +
                "DATE_FORMAT(exam_date, '%Y-%m-%d') AS exam_date, " +
                "max_marks, DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created_at " +
                "FROM exams WHERE id = ?";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Error fetching exam id=" + id, ex);
        }
    }

    @Override
    public List<Exam> findAll() {
        final String sql = "SELECT id, course_id, name, " +
                "DATE_FORMAT(exam_date, '%Y-%m-%d') AS exam_date, " +
                "max_marks, DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created_at " +
                "FROM exams ORDER BY id";

        List<Exam> list = new ArrayList<>();

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));
            return list;

        } catch (SQLException ex) {
            throw new RuntimeException("Error fetching all exams", ex);
        }
    }

    @Override
    public boolean update(Exam e) {
        if (e.getId() == 0) throw new IllegalArgumentException("Exam id must be set for update");

        final String sql = "UPDATE exams SET course_id = ?, name = ?, exam_date = ?, max_marks = ? WHERE id = ?";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, e.getCourseId());
            ps.setString(2, e.getName());
            ps.setString(3, e.getExamDate());  // "YYYY-MM-DD"
            ps.setInt(4, e.getMaxMarks());
            ps.setInt(5, e.getId());

            int rows = ps.executeUpdate();
            return rows == 1;

        } catch (SQLIntegrityConstraintViolationException fk) {
            // if the new courseId doesn't exist
            throw new RuntimeException("Invalid course_id (no such course): " + e.getCourseId(), fk);
        } catch (SQLException ex) {
            throw new RuntimeException("Error updating exam id=" + e.getId(), ex);
        }
    }

    @Override
    public boolean delete(int id) {
        final String sql = "DELETE FROM exams WHERE id = ?";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            return rows == 1;

        } catch (SQLException ex) {
            throw new RuntimeException("Error deleting exam id=" + id, ex);
        }
    }

    @Override
    public List<Exam> findByCourseId(int courseId) {
        final String sql = "SELECT id, course_id, name, " +
                "DATE_FORMAT(exam_date, '%Y-%m-%d') AS exam_date, " +
                "max_marks, DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created_at " +
                "FROM exams WHERE course_id = ? ORDER BY id";

        List<Exam> list = new ArrayList<>();

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, courseId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Error fetching exams for course_id=" + courseId, ex);
        }
    }

    // --- helper mapper ---
    private Exam mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int courseId = rs.getInt("course_id");
        String name = rs.getString("name");
        String examDate = rs.getString("exam_date");     // formatted as "YYYY-MM-DD"
        int maxMarks = rs.getInt("max_marks");
        String createdAt = rs.getString("created_at");   // formatted as "YYYY-MM-DD HH:MM:SS"
        return new Exam(id, courseId, name, examDate, maxMarks, createdAt);
    }
}
