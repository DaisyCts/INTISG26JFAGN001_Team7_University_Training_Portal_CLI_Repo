package com.cognizant.service;

import com.cognizant.model.Course;
import java.util.List;

public interface CourseService {
    Course add(Course c);
    Course get(int id);
    List<Course> list();
    boolean update(Course c);
    boolean delete(int id);
    Course getByCode(String code);
}