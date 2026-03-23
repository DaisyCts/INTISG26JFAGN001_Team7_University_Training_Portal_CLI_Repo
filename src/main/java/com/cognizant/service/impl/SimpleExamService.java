package com.cognizant.service.impl;

import com.cognizant.dao.ExamDao;
import com.cognizant.dao.JdbcExamDao;
import com.cognizant.model.Exam;
import com.cognizant.service.ExamService;

import java.util.List;

public class SimpleExamService implements ExamService {

    private final ExamDao dao;

    public SimpleExamService(ExamDao dao) {
        this.dao = dao;
    }

    public SimpleExamService() {
        this(new JdbcExamDao());
    }

    @Override
    public Exam add(Exam e) {
        return dao.create(e);
    }

    @Override
    public Exam get(int id) {
        return dao.findById(id);
    }

    @Override
    public List<Exam> list() {
        return dao.findAll();
    }

    @Override
    public boolean update(Exam e) {
        return dao.update(e);
    }

    @Override
    public boolean delete(int id) {
        return dao.delete(id);
    }

    @Override
    public List<Exam> listByCourseId(int courseId) {
        return dao.findByCourseId(courseId);
    }
}