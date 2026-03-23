package com.cognizant.dao;

import com.cognizant.model.Course;
import com.cognizant.util.DbConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcCourseDao implements CourseDao {

    @Override
    public Course create(Course c) {
        final String sql = "INSERT INTO courses (code, title, description, credits) VALUES (?, ?, ?, ?)";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getCode());
            ps.setString(2, c.getTitle());
            ps.setString(3, c.getDescription());
            ps.setInt(4, c.getCredits());

            int rows = ps.executeUpdate();
            if (rows != 1) {
                throw new RuntimeException("Insert failed, affected rows: " + rows);
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    c.setId(rs.getInt(1));
                }
            }
            return c;

        } catch (SQLIntegrityConstraintViolationException dup) {
            // UNIQUE on code
            throw new RuntimeException("Course code already exists: " + c.getCode(), dup);
        } catch (SQLException ex) {
            throw new RuntimeException("Error inserting course", ex);
        }
    }

    @Override
    public Course findById(int id) {
        final String sql = "SELECT id, code, title, description, credits, " +
                "DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created_at " +
                "FROM courses WHERE id = ?";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Error fetching course id=" + id, ex);
        }
    }

    @Override
    public List<Course> findAll() {
        final String sql = "SELECT id, code, title, description, credits, " +
                "DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created_at " +
                "FROM courses ORDER BY id";

        List<Course> list = new ArrayList<>();

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));
            return list;

        } catch (SQLException ex) {
            throw new RuntimeException("Error fetching all courses", ex);
        }
    }

    @Override
    public boolean update(Course c) {
        if (c.getId() == 0) throw new IllegalArgumentException("Course id must be set for update");

        final String sql = "UPDATE courses SET code = ?, title = ?, description = ?, credits = ? WHERE id = ?";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getCode());
            ps.setString(2, c.getTitle());
            ps.setString(3, c.getDescription());
            ps.setInt(4, c.getCredits());
            ps.setInt(5, c.getId());

            int rows = ps.executeUpdate();
            return rows == 1;

        } catch (SQLIntegrityConstraintViolationException dup) {
            throw new RuntimeException("Course code already exists: " + c.getCode(), dup);
        } catch (SQLException ex) {
            throw new RuntimeException("Error updating course id=" + c.getId(), ex);
        }
    }

    @Override
    public boolean delete(int id) {
        final String sql = "DELETE FROM courses WHERE id = ?";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            return rows == 1;

        } catch (SQLException ex) {
            throw new RuntimeException("Error deleting course id=" + id, ex);
        }
    }

    @Override
    public Course findByCode(String code) {
        final String sql = "SELECT id, code, title, description, credits, " +
                "DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created_at " +
                "FROM courses WHERE code = ?";

        try (Connection conn = DbConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Error fetching course by code=" + code, ex);
        }
    }

    private Course mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String code = rs.getString("code");
        String title = rs.getString("title");
        String desc = rs.getString("description");
        int credits = rs.getInt("credits");
        String createdAt = rs.getString("created_at");
        return new Course(id, code, title, desc, credits, createdAt);
    }
}
