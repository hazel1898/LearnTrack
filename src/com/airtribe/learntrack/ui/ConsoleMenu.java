package com.airtribe.learntrack.ui;

import java.util.ArrayList;
import java.util.Scanner;

import com.airtribe.learntrack.entity.Course;
import com.airtribe.learntrack.entity.Enrollment;
import com.airtribe.learntrack.entity.EnrollmentStatus;
import com.airtribe.learntrack.entity.Person;
import com.airtribe.learntrack.entity.Student;
import com.airtribe.learntrack.exception.EntityNotFoundException;
import com.airtribe.learntrack.exception.InvalidInputException;
import com.airtribe.learntrack.service.CourseService;
import com.airtribe.learntrack.service.EnrollmentService;
import com.airtribe.learntrack.service.StudentService;

final class ConsoleMenu {
    private final Scanner scanner;
    private final StudentService students;
    private final CourseService courses;
    private final EnrollmentService enrollments;
    private boolean running = true;

    ConsoleMenu(Scanner scanner, StudentService students, CourseService courses,
            EnrollmentService enrollments) {
        this.scanner = scanner;
        this.students = students;
        this.courses = courses;
        this.enrollments = enrollments;
    }

    void run() {
        System.out.println("Welcome to LearnTrack!");
        do {
            System.out.println("\n1. Student management\n2. Course management"
                    + "\n3. Enrollment management\n0. Exit");
            try {
                switch (readInt("Choose an option: ")) {
                    case 1:
                        studentMenu();
                        break;
                    case 2:
                        courseMenu();
                        break;
                    case 3:
                        enrollmentMenu();
                        break;
                    case 0:
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid option. Choose 0 to 3.");
                }
            } catch (NumberFormatException exception) {
                System.out.println("Invalid number. Enter a whole number within the integer range.");
            } catch (EntityNotFoundException | InvalidInputException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        } while (running);
        System.out.println("Goodbye! All data was in memory only.");
    }

    private void studentMenu() {
        System.out.println("\nStudents: 1. Add  2. View all  3. Search by ID"
                + "  4. Update  5. Deactivate  0. Back");
        switch (readInt("Choose an option: ")) {
            case 1:
                saveStudent(false);
                break;
            case 2:
                listStudents();
                break;
            case 3:
                printStudent(students.findStudentById(readInt("Student ID: ")));
                break;
            case 4:
                saveStudent(true);
                break;
            case 5:
                students.removeStudent(readInt("Student ID: "));
                System.out.println("Student deactivated. Enrollment history is preserved.");
                break;
            case 0:
                break;
            default:
                System.out.println("Invalid student menu option.");
        }
    }

    private void saveStudent(boolean updating) {
        int id = 0;
        if (updating) {
            id = readInt("Student ID: ");
            students.findStudentById(id);
        }
        String firstName = readLine("First name: ");
        String lastName = readLine("Last name: ");
        String email = readLine("Email (optional): ");
        String batch = readLine("Batch: ");
        Student student;
        if (updating) {
            student = students.updateStudent(id, firstName, lastName, email, batch);
        } else {
            student = students.addStudent(firstName, lastName, email, batch);
        }
        System.out.println("Student saved with ID " + student.getId() + ".");
    }

    private void printStudent(Student student) {
        Person person = student;
        String email = student.getEmail();
        if (email.isEmpty()) {
            email = "(not provided)";
        }

        System.out.println("ID: " + student.getId() + " | " + person.getDisplayName()
                + " | Email: " + email + " | " + getActiveLabel(student.isActive()));
    }

    private void listStudents() {
        ArrayList<Student> allStudents = students.listStudents();
        if (allStudents.isEmpty()) {
            System.out.println("No students found.");
        }
        for (Student student : allStudents) {
            printStudent(student);
        }
    }

    private String getActiveLabel(boolean active) {
        if (active) {
            return "ACTIVE";
        }
        return "INACTIVE";
    }

    private void courseMenu() {
        System.out.println("\nCourses: 1. Add  2. View all  3. Activate  4. Deactivate  0. Back");
        int option = readInt("Choose an option: ");
        switch (option) {
            case 1:
                addCourse();
                break;
            case 2:
                listCourses();
                break;
            case 3:
                setCourseActive(true);
                break;
            case 4:
                setCourseActive(false);
                break;
            case 0:
                break;
            default:
                System.out.println("Invalid course menu option.");
        }
    }

    private void addCourse() {
        String name = readLine("Course name: ");
        String description = readLine("Description: ");
        int weeks = readInt("Duration in weeks: ");
        Course course = courses.addCourse(name, description, weeks);
        System.out.println("Course created with ID " + course.getId() + ".");
    }

    private void listCourses() {
        ArrayList<Course> allCourses = courses.listCourses();
        if (allCourses.isEmpty()) {
            System.out.println("No courses found.");
        }
        for (Course course : allCourses) {
            System.out.println("ID: " + course.getId() + " | " + course.getCourseName()
                    + " | " + course.getDescription() + " | " + course.getDurationInWeeks()
                    + " weeks | " + getActiveLabel(course.isActive()));
        }
    }

    private void setCourseActive(boolean active) {
        int courseId = readInt("Course ID: ");
        courses.setCourseActive(courseId, active);
        if (active) {
            System.out.println("Course activated.");
        } else {
            System.out.println("Course deactivated.");
        }
    }

    private void enrollmentMenu() {
        System.out.println("\nEnrollments: 1. Enroll  2. View for student"
                + "  3. Complete  4. Cancel  0. Back");
        int option = readInt("Choose an option: ");
        switch (option) {
            case 1:
                enrollStudent();
                break;
            case 2:
                printEnrollments(readInt("Student ID: "));
                break;
            case 3:
                updateEnrollmentStatus(EnrollmentStatus.COMPLETED);
                break;
            case 4:
                updateEnrollmentStatus(EnrollmentStatus.CANCELLED);
                break;
            case 0:
                break;
            default:
                System.out.println("Invalid enrollment menu option.");
        }
    }

    private void enrollStudent() {
        int studentId = readInt("Student ID: ");
        int courseId = readInt("Course ID: ");
        Enrollment enrollment = enrollments.enrollStudent(studentId, courseId);
        System.out.println("Enrollment created with ID " + enrollment.getId() + ".");
    }

    private void updateEnrollmentStatus(EnrollmentStatus status) {
        int enrollmentId = readInt("Enrollment ID: ");
        enrollments.updateEnrollmentStatus(enrollmentId, status);
        System.out.println("Enrollment marked " + status + ".");
    }

    private void printEnrollments(int studentId) {
        ArrayList<Enrollment> matches = enrollments.getEnrollmentsForStudent(studentId);
        if (matches.isEmpty()) {
            System.out.println("No enrollments found for this student.");
        }
        for (Enrollment enrollment : matches) {
            Course course = courses.findCourseById(enrollment.getCourseId());
            System.out.println("ID: " + enrollment.getId() + " | Course: " + course.getCourseName()
                    + " (ID " + course.getId() + ") | Date: " + enrollment.getEnrollmentDate()
                    + " | " + enrollment.getStatus());
        }
    }

    private int readInt(String prompt) {
        return Integer.parseInt(readLine(prompt));
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            running = false;
            throw new InvalidInputException("Input ended. Exiting without saving an unfinished operation.");
        }
        return scanner.nextLine().trim();
    }
}
