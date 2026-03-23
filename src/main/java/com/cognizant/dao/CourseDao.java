package com.cognizant.dao;

import com.cognizant.model.Course;
import java.util.List;

public interface CourseDao {
    Course create(Course c);
    Course findById(int id);
    List<Course> findAll();
    boolean update(Course c);
    boolean delete(int id);

    // Course code (e.g., CS101) is unique
    Course findByCode(String code);
}