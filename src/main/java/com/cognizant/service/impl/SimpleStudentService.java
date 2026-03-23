package com.cognizant.service.impl;

import com.cognizant.dao.JdbcStudentDao;
import com.cognizant.dao.StudentDao;
import com.cognizant.model.Student;
import com.cognizant.service.StudentService;

import java.util.List;

public class SimpleStudentService implements StudentService {

    private final StudentDao dao;

    // Preferred: pass a DAO (for testability / flexibility)
    public SimpleStudentService(StudentDao dao) {
        this.dao = dao;
    }

    // Convenience: no-arg constructor wires Jdbc DAO directly
    public SimpleStudentService() {
        this(new JdbcStudentDao());
    }

    @Override
    public Student add(Student s) {
        return dao.create(s);
    }

    @Override
    public Student get(int id) {
        return dao.findById(id);
    }

    @Override
    public List<Student> list() {
        return dao.findAll();
    }

    @Override
    public boolean update(Student s) {
        return dao.update(s);
    }

    @Override
    public boolean delete(int id) {
        return dao.delete(id);
    }

    @Override
    public Student getByEmail(String email) {
        return dao.findByEmail(email);
    }

    @Override
    public Student getByEnrollmentNo(String enrollmentNo) {
        return dao.findByEnrollmentNo(enrollmentNo);
    }
}