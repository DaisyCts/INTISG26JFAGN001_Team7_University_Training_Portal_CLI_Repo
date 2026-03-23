package com.cognizant.dao;

import com.cognizant.model.Student;
import java.util.List;

public interface StudentDao {
    // CREATE: returns saved student with generated id
    Student create(Student s);

    // READ: by primary key; null if not found
    Student findById(int id);

    // READ: all students
    List<Student> findAll();

    // UPDATE: true if exactly one row changed
    boolean update(Student s);

    // DELETE: true if exactly one row deleted
    boolean delete(int id);

    // Extra handy finder: email is unique
    Student findByEmail(String email);

    // Extra handy finder: enrollment number is unique
    Student findByEnrollmentNo(String enrollmentNo);
}