package com.cognizant.dao;

import com.cognizant.model.Assignment;
import java.util.List;

public interface AssignmentDao {
    Assignment create(Assignment a);
    Assignment findById(int id);
    List<Assignment> findAll();
    boolean update(Assignment a);
    boolean delete(int id);

    // Useful: list assignments for a particular course
    List<Assignment> findByCourseId(int courseId);
}