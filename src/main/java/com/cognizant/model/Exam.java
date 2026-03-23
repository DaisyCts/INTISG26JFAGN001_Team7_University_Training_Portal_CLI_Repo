package com.cognizant.model;

public class Exam {

    private int id;             // AUTO_INCREMENT
    private int courseId;       // FK to courses.id
    private String name;        // e.g., "Midterm", "Final"
    private String examDate;    // "YYYY-MM-DD"
    private int maxMarks;       // simple int (e.g., 100)
    private String createdAt;   // "YYYY-MM-DD HH:MM:SS" as String

    public Exam() {
    }

    // For creating a new exam
    public Exam(int courseId, String name, String examDate, int maxMarks) {
        this.courseId = courseId;
        this.name = name;
        this.examDate = examDate;
        this.maxMarks = maxMarks;
    }

    // For reading from DB
    public Exam(int id, int courseId, String name, String examDate, int maxMarks, String createdAt) {
        this.id = id;
        this.courseId = courseId;
        this.name = name;
        this.examDate = examDate;
        this.maxMarks = maxMarks;
        this.createdAt = createdAt;
    }

    // Getters & setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getExamDate() { return examDate; }
    public void setExamDate(String examDate) { this.examDate = examDate; }

    public int getMaxMarks() { return maxMarks; }
    public void setMaxMarks(int maxMarks) { this.maxMarks = maxMarks; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Exam{" +
                "id=" + id +
                ", courseId=" + courseId +
                ", name='" + name + '\'' +
                ", examDate='" + examDate + '\'' +
                ", maxMarks=" + maxMarks +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }
}