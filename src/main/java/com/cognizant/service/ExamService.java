package com.cognizant.service;

import com.cognizant.model.Exam;
import java.util.List;

public interface ExamService {
    Exam add(Exam e);
    Exam get(int id);
    List<Exam> list();
    boolean update(Exam e);
    boolean delete(int id);
    List<Exam> listByCourseId(int courseId);
}