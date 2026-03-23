package com.cognizant.model;

public class Assignment {

    private int id;              // AUTO_INCREMENT
    private int courseId;        // FK to courses.id
    private String title;
    private String dueDate;      // store as "YYYY-MM-DD" String for simplicity
    private int maxScore;        // simple int (e.g., 100)
    private String createdAt;    // "YYYY-MM-DD HH:MM:SS" as String

    public Assignment() {
    }

    // For creating a new assignment
    public Assignment(int courseId, String title, String dueDate, int maxScore) {
        this.courseId = courseId;
        this.title = title;
        this.dueDate = dueDate;
        this.maxScore = maxScore;
    }

    // For reading from DB
    public Assignment(int id, int courseId, String title, String dueDate, int maxScore, String createdAt) {
        this.id = id;
        this.courseId = courseId;
        this.title = title;
        this.dueDate = dueDate;
        this.maxScore = maxScore;
        this.createdAt = createdAt;
    }

    // Getters & setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public int getMaxScore() { return maxScore; }
    public void setMaxScore(int maxScore) { this.maxScore = maxScore; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Assignment{" +
                "id=" + id +
                ", courseId=" + courseId +
                ", title='" + title + '\'' +
                ", dueDate='" + dueDate + '\'' +
                ", maxScore=" + maxScore +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }
}