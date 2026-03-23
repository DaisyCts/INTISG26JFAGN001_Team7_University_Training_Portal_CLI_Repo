package com.cognizant.dao;

import com.cognizant.model.Assignment;
import com.cognizant.util.DbConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcAssignmentDao implements AssignmentDao {

    @Override
    public Assignment create(Assignment a) {
        final String sql = "INSERT INTO assignments (course_id, title, due_date, max_score) VALUES (?, ?, ?, ?)";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, a.getCourseId());
            ps.setString(2, a.getTitle());
            ps.setString(3, a.getDueDate()); // expects "YYYY-MM-DD"
            ps.setInt(4, a.getMaxScore());

            int rows = ps.executeUpdate();
            if (rows != 1) {
                throw new RuntimeException("Insert failed, affected rows: " + rows);
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    a.setId(rs.getInt(1));
                }
            }
            return a;

        } catch (SQLIntegrityConstraintViolationException fk) {
            // likely invalid course_id (FK violation)
            throw new RuntimeException("Invalid course_id (no such course): " + a.getCourseId(), fk);
        } catch (SQLException ex) {
            throw new RuntimeException("Error inserting assignment", ex);
        }
    }

    @Override
    public Assignment findById(int id) {
        final String sql = "SELECT id, course_id, title, " +
                "DATE_FORMAT(due_date, '%Y-%m-%d') AS due_date, " +
                "max_score, DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created_at " +
                "FROM assignments WHERE id = ?";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Error fetching assignment id=" + id, ex);
        }
    }

    @Override
    public List<Assignment> findAll() {
        final String sql = "SELECT id, course_id, title, " +
                "DATE_FORMAT(due_date, '%Y-%m-%d') AS due_date, " +
                "max_score, DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created_at " +
                "FROM assignments ORDER BY id";

        List<Assignment> list = new ArrayList<>();

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));
            return list;

        } catch (SQLException ex) {
            throw new RuntimeException("Error fetching all assignments", ex);
        }
    }

    @Override
    public boolean update(Assignment a) {
        if (a.getId() == 0) throw new IllegalArgumentException("Assignment id must be set for update");

        final String sql = "UPDATE assignments SET course_id = ?, title = ?, due_date = ?, max_score = ? " +
                "WHERE id = ?";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, a.getCourseId());
            ps.setString(2, a.getTitle());
            ps.setString(3, a.getDueDate());
            ps.setInt(4, a.getMaxScore());
            ps.setInt(5, a.getId());

            int rows = ps.executeUpdate();
            return rows == 1;

        } catch (SQLIntegrityConstraintViolationException fk) {
            throw new RuntimeException("Invalid course_id (no such course): " + a.getCourseId(), fk);
        } catch (SQLException ex) {
            throw new RuntimeException("Error updating assignment id=" + a.getId(), ex);
        }
    }

    @Override
    public boolean delete(int id) {
        final String sql = "DELETE FROM assignments WHERE id = ?";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            return rows == 1;

        } catch (SQLException ex) {
            throw new RuntimeException("Error deleting assignment id=" + id, ex);
        }
    }

    @Override
    public List<Assignment> findByCourseId(int courseId) {
        final String sql = "SELECT id, course_id, title, " +
                "DATE_FORMAT(due_date, '%Y-%m-%d') AS due_date, " +
                "max_score, DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created_at " +
                "FROM assignments WHERE course_id = ? ORDER BY id";

        List<Assignment> list = new ArrayList<>();

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, courseId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Error fetching assignments for course_id=" + courseId, ex);
        }
    }

    private Assignment mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int courseId = rs.getInt("course_id");
        String title = rs.getString("title");
        String dueDate = rs.getString("due_date");
        int maxScore = rs.getInt("max_score");
        String createdAt = rs.getString("created_at");
        return new Assignment(id, courseId, title, dueDate, maxScore, createdAt);
    }
}
