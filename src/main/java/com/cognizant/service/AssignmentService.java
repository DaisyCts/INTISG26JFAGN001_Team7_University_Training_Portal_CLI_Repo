package com.cognizant.service;

import com.cognizant.model.Assignment;
import java.util.List;

public interface AssignmentService {
    Assignment add(Assignment a);
    Assignment get(int id);
    List<Assignment> list();
    boolean update(Assignment a);
    boolean delete(int id);
    List<Assignment> listByCourseId(int courseId);
}