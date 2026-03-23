package com.cognizant.dao;

import com.cognizant.model.Exam;
import java.util.List;

public interface ExamDao {
    Exam create(Exam e);
    Exam findById(int id);
    List<Exam> findAll();
    boolean update(Exam e);
    boolean delete(int id);

    // Useful: list exams for a particular course
    List<Exam> findByCourseId(int courseId);
}