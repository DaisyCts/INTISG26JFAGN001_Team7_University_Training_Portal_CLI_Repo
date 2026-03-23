package com.cognizant;

import com.cognizant.model.Assignment;
import com.cognizant.model.Course;
import com.cognizant.model.Exam;
import com.cognizant.model.Student;
import com.cognizant.service.AssignmentService;
import com.cognizant.service.CourseService;
import com.cognizant.service.ExamService;
import com.cognizant.service.StudentService;
import com.cognizant.service.impl.SimpleAssignmentService;
import com.cognizant.service.impl.SimpleCourseService;
import com.cognizant.service.impl.SimpleExamService;
import com.cognizant.service.impl.SimpleStudentService;

import java.util.List;
import java.util.Scanner;

public class Main {

    // --- Services ---
    private final StudentService studentService = new SimpleStudentService();
    private final CourseService courseService = new SimpleCourseService();
    private final AssignmentService assignmentService = new SimpleAssignmentService();
    private final ExamService examService = new SimpleExamService();

    // --- Shared Scanner ---
    private final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        System.out.println("=== University Training Portal (CLI) ===");
        while (true) {
            printMainMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> runStudentMenu();
                    case "2" -> runCourseMenu();
                    case "3" -> runAssignmentMenu();
                    case "4" -> runExamMenu();
                    case "0" -> {
                        System.out.println("Bye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
    }

    // =========================
    // Main Menu
    // =========================
    private void printMainMenu() {
        System.out.println("\nMain Menu:");
        System.out.println("1) Student Service");
        System.out.println("2) Course Service");
        System.out.println("3) Assignment Service");
        System.out.println("4) Exam Service");
        System.out.println("0) Exit");
        System.out.print("Enter choice: ");
    }

    // =========================
    // Student Menu
    // =========================
    private void runStudentMenu() {
        while (true) {
            System.out.println("\nStudent Menu:");
            System.out.println("1) List");
            System.out.println("2) Add");
            System.out.println("3) Update");
            System.out.println("4) Delete");
            System.out.println("0) Back");
            System.out.print("Enter choice: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> studentList();
                    case "2" -> studentAdd();
                    case "3" -> studentUpdate();
                    case "4" -> studentDelete();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
    }

    private void studentList() {
        List<Student> all = studentService.list();
        if (all.isEmpty()) System.out.println("No students found.");
        else all.forEach(System.out::println);
    }

    private void studentAdd() {
        String first = readNonEmpty("First name: ");
        String last  = readNonEmpty("Last name: ");
        String email = readNonEmpty("Email: ");
        String enr   = readNonEmpty("Enrollment No: ");

        Student saved = studentService.add(new Student(first, last, email, enr));
        System.out.println("Created: " + saved);
    }

    private void studentUpdate() {
        int id = readInt("Enter student ID to update: ");
        Student s = studentService.get(id);
        if (s == null) { System.out.println("Not found."); return; }

        String first = readOptional("First name (" + s.getFirstName() + "): ");
        if (first != null) s.setFirstName(first);

        String last = readOptional("Last name (" + s.getLastName() + "): ");
        if (last != null) s.setLastName(last);

        String email = readOptional("Email (" + s.getEmail() + "): ");
        if (email != null) s.setEmail(email);

        String enr = readOptional("Enrollment No (" + s.getEnrollmentNo() + "): ");
        if (enr != null) s.setEnrollmentNo(enr);

        boolean ok = studentService.update(s);
        System.out.println(ok ? "Updated." : "No changes.");
    }

    private void studentDelete() {
        int id = readInt("Enter student ID to delete: ");
        boolean ok = studentService.delete(id);
        System.out.println(ok ? "Deleted." : "Not found.");
    }

    // =========================
    // Course Menu
    // =========================
    private void runCourseMenu() {
        while (true) {
            System.out.println("\nCourse Menu:");
            System.out.println("1) List");
            System.out.println("2) Add");
            System.out.println("3) Update");
            System.out.println("4) Delete");
            System.out.println("0) Back");
            System.out.print("Enter choice: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> courseList();
                    case "2" -> courseAdd();
                    case "3" -> courseUpdate();
                    case "4" -> courseDelete();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
    }

    private void courseList() {
        List<Course> all = courseService.list();
        if (all.isEmpty()) System.out.println("No courses found.");
        else all.forEach(System.out::println);
    }

    private void courseAdd() {
        String code  = readNonEmpty("Code (unique): ");
        String title = readNonEmpty("Title: ");
        System.out.print("Description (optional): ");
        String description = sc.nextLine().trim();
        int credits = readInt("Credits (e.g., 3/4): ");

        Course saved = courseService.add(new Course(code, title, description, credits));
        System.out.println("Created: " + saved);
    }

    private void courseUpdate() {
        int id = readInt("Enter course ID to update: ");
        Course c = courseService.get(id);
        if (c == null) { System.out.println("Not found."); return; }

        String code  = readOptional("Code (" + c.getCode() + "): ");
        if (code != null) c.setCode(code);

        String title = readOptional("Title (" + c.getTitle() + "): ");
        if (title != null) c.setTitle(title);

        String desc = readOptional("Description (" + c.getDescription() + "): ");
        if (desc != null) c.setDescription(desc);

        String creditsStr = readOptional("Credits (" + c.getCredits() + "): ");
        if (creditsStr != null) {
            try {
                c.setCredits(Integer.parseInt(creditsStr));
            } catch (NumberFormatException nfe) {
                System.out.println("Invalid number. Skipping credits update.");
            }
        }

        boolean ok = courseService.update(c);
        System.out.println(ok ? "Updated." : "No changes.");
    }

    private void courseDelete() {
        int id = readInt("Enter course ID to delete: ");
        boolean ok = courseService.delete(id);
        System.out.println(ok ? "Deleted." : "Not found.");
    }

    // =========================
    // Assignment Menu
    // =========================
    private void runAssignmentMenu() {
        while (true) {
            System.out.println("\nAssignment Menu:");
            System.out.println("1) List");
            System.out.println("2) Add");
            System.out.println("3) Update");
            System.out.println("4) Delete");
            System.out.println("0) Back");
            System.out.print("Enter choice: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> assignmentList();
                    case "2" -> assignmentAdd();
                    case "3" -> assignmentUpdate();
                    case "4" -> assignmentDelete();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
    }

    private void assignmentList() {
        List<Assignment> all = assignmentService.list();
        if (all.isEmpty()) System.out.println("No assignments found.");
        else all.forEach(System.out::println);
    }

    private void assignmentAdd() {
        int courseId = readInt("Course ID: ");
        String title  = readNonEmpty("Title: ");
        String due    = readNonEmpty("Due date (YYYY-MM-DD): ");
        int maxScore  = readInt("Max score (e.g., 100): ");

        Assignment saved = assignmentService.add(new Assignment(courseId, title, due, maxScore));
        System.out.println("Created: " + saved);
    }

    private void assignmentUpdate() {
        int id = readInt("Enter assignment ID to update: ");
        Assignment a = assignmentService.get(id);
        if (a == null) { System.out.println("Not found."); return; }

        String courseIdStr = readOptional("Course ID (" + a.getCourseId() + "): ");
        if (courseIdStr != null) {
            try { a.setCourseId(Integer.parseInt(courseIdStr)); }
            catch (NumberFormatException nfe) { System.out.println("Invalid number. Skipping courseId update."); }
        }

        String title = readOptional("Title (" + a.getTitle() + "): ");
        if (title != null) a.setTitle(title);

        String due = readOptional("Due date (" + a.getDueDate() + "): ");
        if (due != null) a.setDueDate(due);

        String maxScoreStr = readOptional("Max score (" + a.getMaxScore() + "): ");
        if (maxScoreStr != null) {
            try { a.setMaxScore(Integer.parseInt(maxScoreStr)); }
            catch (NumberFormatException nfe) { System.out.println("Invalid number. Skipping maxScore update."); }
        }

        boolean ok = assignmentService.update(a);
        System.out.println(ok ? "Updated." : "No changes.");
    }

    private void assignmentDelete() {
        int id = readInt("Enter assignment ID to delete: ");
        boolean ok = assignmentService.delete(id);
        System.out.println(ok ? "Deleted." : "Not found.");
    }

    // =========================
    // Exam Menu
    // =========================
    private void runExamMenu() {
        while (true) {
            System.out.println("\nExam Menu:");
            System.out.println("1) List");
            System.out.println("2) Add");
            System.out.println("3) Update");
            System.out.println("4) Delete");
            System.out.println("0) Back");
            System.out.print("Enter choice: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> examList();
                    case "2" -> examAdd();
                    case "3" -> examUpdate();
                    case "4" -> examDelete();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
    }

    private void examList() {
        List<Exam> all = examService.list();
        if (all.isEmpty()) System.out.println("No exams found.");
        else all.forEach(System.out::println);
    }

    private void examAdd() {
        int courseId = readInt("Course ID: ");
        String name   = readNonEmpty("Name (e.g., Midterm/Final): ");
        String date   = readNonEmpty("Exam date (YYYY-MM-DD): ");
        int maxMarks  = readInt("Max marks (e.g., 100): ");

        Exam saved = examService.add(new Exam(courseId, name, date, maxMarks));
        System.out.println("Created: " + saved);
    }

    private void examUpdate() {
        int id = readInt("Enter exam ID to update: ");
        Exam e = examService.get(id);
        if (e == null) { System.out.println("Not found."); return; }

        String courseIdStr = readOptional("Course ID (" + e.getCourseId() + "): ");
        if (courseIdStr != null) {
            try { e.setCourseId(Integer.parseInt(courseIdStr)); }
            catch (NumberFormatException nfe) { System.out.println("Invalid number. Skipping courseId update."); }
        }

        String name = readOptional("Name (" + e.getName() + "): ");
        if (name != null) e.setName(name);

        String date = readOptional("Exam date (" + e.getExamDate() + "): ");
        if (date != null) e.setExamDate(date);

        String maxMarksStr = readOptional("Max marks (" + e.getMaxMarks() + "): ");
        if (maxMarksStr != null) {
            try { e.setMaxMarks(Integer.parseInt(maxMarksStr)); }
            catch (NumberFormatException nfe) { System.out.println("Invalid number. Skipping maxMarks update."); }
        }

        boolean ok = examService.update(e);
        System.out.println(ok ? "Updated." : "No changes.");
    }

    private void examDelete() {
        int id = readInt("Enter exam ID to delete: ");
        boolean ok = examService.delete(id);
        System.out.println(ok ? "Deleted." : "Not found.");
    }

    // =========================
    // Input helpers (simple and safe)
    // =========================
    private int readInt(String prompt) {
        System.out.print(prompt);
        while (true) {
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    private String readNonEmpty(String prompt) {
        System.out.print(prompt);
        while (true) {
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.print("Value cannot be empty. Try again: ");
        }
    }

    /** For update flows: returns null if user pressed Enter (keep current). */
    private String readOptional(String promptWithCurrent) {
        System.out.print(promptWithCurrent);
        String s = sc.nextLine().trim();
        return s.isEmpty() ? null : s;
    }
}