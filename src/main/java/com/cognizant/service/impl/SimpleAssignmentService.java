package com.cognizant.service.impl;

import com.cognizant.dao.AssignmentDao;
import com.cognizant.dao.JdbcAssignmentDao;
import com.cognizant.model.Assignment;
import com.cognizant.service.AssignmentService;

import java.util.List;

public class SimpleAssignmentService implements AssignmentService {

    private final AssignmentDao dao;

    public SimpleAssignmentService(AssignmentDao dao) {
        this.dao = dao;
    }

    public SimpleAssignmentService() {
        this(new JdbcAssignmentDao());
    }

    @Override
    public Assignment add(Assignment a) {
        return dao.create(a);
    }

    @Override
    public Assignment get(int id) {
        return dao.findById(id);
    }

    @Override
    public List<Assignment> list() {
        return dao.findAll();
    }

    @Override
    public boolean update(Assignment a) {
        return dao.update(a);
    }

    @Override
    public boolean delete(int id) {
        return dao.delete(id);
    }

    @Override
    public List<Assignment> listByCourseId(int courseId) {
        return dao.findByCourseId(courseId);
    }
}