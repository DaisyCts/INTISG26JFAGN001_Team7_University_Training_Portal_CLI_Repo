package com.cognizant.service.impl;

import com.cognizant.dao.CourseDao;
import com.cognizant.dao.JdbcCourseDao;
import com.cognizant.model.Course;
import com.cognizant.service.CourseService;

import java.util.List;

public class SimpleCourseService implements CourseService {

    private final CourseDao dao;

    public SimpleCourseService(CourseDao dao) {
        this.dao = dao;
    }

    public SimpleCourseService() {
        this(new JdbcCourseDao());
    }

    @Override
    public Course add(Course c) {
        return dao.create(c);
    }

    @Override
    public Course get(int id) {
        return dao.findById(id);
    }

    @Override
    public List<Course> list() {
        return dao.findAll();
    }

    @Override
    public boolean update(Course c) {
        return dao.update(c);
    }

    @Override
    public boolean delete(int id) {
        return dao.delete(id);
    }

    @Override
    public Course getByCode(String code) {
        return dao.findByCode(code);
    }
}