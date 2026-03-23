package com.cognizant.model;

public class Course {

    private int id;            // AUTO_INCREMENT
    private String code;       // unique, e.g., "CS101"
    private String title;
    private String description;
    private int credits;       // simple int (e.g., 3 or 4)
    private String createdAt;  // "YYYY-MM-DD HH:MM:SS" as String

    public Course() {
    }

    // For creating a new course
    public Course(String code, String title, String description, int credits) {
        this.code = code;
        this.title = title;
        this.description = description;
        this.credits = credits;
    }

    // For reading from DB
    public Course(int id, String code, String title, String description, int credits, String createdAt) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.description = description;
        this.credits = credits;
        this.createdAt = createdAt;
    }

    // Getters & setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Course{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", credits=" + credits +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }
}