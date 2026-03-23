package com.cognizant.service;

import com.cognizant.model.Student;
import java.util.List;

public interface StudentService {
    Student add(Student s);
    Student get(int id);
    List<Student> list();
    boolean update(Student s);
    boolean delete(int id);
    Student getByEmail(String email);
    Student getByEnrollmentNo(String enrollmentNo);
}