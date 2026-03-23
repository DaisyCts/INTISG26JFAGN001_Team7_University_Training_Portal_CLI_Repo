package com.cognizant.model;

public class Student {

    private int id;               // AUTO_INCREMENT (set after insert)
    private String firstName;
    private String lastName;
    private String email;
    private String enrollmentNo;  // unique
    private String createdAt;     // optional: "YYYY-MM-DD HH:MM:SS" as String

    public Student() {
    }

    // For creating a new student (id, createdAt will be set by DB/read-back)
    public Student(String firstName, String lastName, String email, String enrollmentNo) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.enrollmentNo = enrollmentNo;
    }

    // For reading from DB (full object with id and createdAt)
    public Student(int id, String firstName, String lastName, String email, String enrollmentNo, String createdAt) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.enrollmentNo = enrollmentNo;
        this.createdAt = createdAt;
    }

    // Getters & setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", enrollmentNo='" + enrollmentNo + '\'' +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }
}
