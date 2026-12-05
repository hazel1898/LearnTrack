package com.airtribe.learntrack;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;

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
import com.airtribe.learntrack.ui.Main;

public class LearnTrackTest {
    private static int checks;

    public static void main(String[] args) {
        testStudents();
        testCourses();
        testEnrollments();
        testConsoleWorkflows();
        testConsoleInvalidInput();
        testEndOfInput();
        System.out.println("PASS: " + checks + " checks.");
    }

    private static void testStudents() {
        StudentService students = new StudentService();
        check(students.listStudents().isEmpty(), "New student list is empty");
        Student first = students.addStudent(" Ada ", "Lovelace", "ada@example.com", "A");
        Student second = students.addStudent("Grace", "Hopper", "B");
        check(second.getId() > first.getId(), "Student IDs increase");
        check(first.getFirstName().equals("Ada"), "Names are trimmed");
        check(second.getEmail().isEmpty(), "Overload accepts omitted email");
        Person person = first;
        check(person.getDisplayName().equals("Ada Lovelace (Batch: A)"), "Polymorphic display name");
        students.updateStudent(first.getId(), "Augusta", "King", "augusta@example.com", "C");
        check(first.getFirstName().equals("Augusta") && first.getBatch().equals("C"), "Update student");
        try {
            students.updateStudent(first.getId(), "Changed", "Name", "invalid-email", "D");
            fail("Invalid email should fail");
        } catch (InvalidInputException expected) {
            check(first.getFirstName().equals("Augusta"), "Rejected update leaves student unchanged");
        }
        try {
            students.addStudent(" ", "Name", "A");
            fail("Empty first name should fail");
        } catch (InvalidInputException expected) {
            check(students.listStudents().size() == 2, "Invalid student is not added");
        }
        ArrayList<Student> copy = students.listStudents();
        copy.clear();
        check(students.listStudents().size() == 2, "Student list cannot be cleared externally");
        students.removeStudent(first.getId());
        students.updateStudent(first.getId(), "Augusta", "King", "", "D");
        check(!first.isActive() && students.listStudents().size() == 2,
                "Removal is soft and updates do not reactivate students");
        try {
            students.findStudentById(-1);
            fail("Missing student should fail");
        } catch (EntityNotFoundException expected) {
            check(expected.getMessage().contains("-1"), "Missing student message includes ID");
        }
    }

    private static void testCourses() {
        CourseService courses = new CourseService();
        check(courses.listCourses().isEmpty(), "New course list is empty");
        Course course = courses.addCourse(" Java ", "Fundamentals", 6);
        check(course.getCourseName().equals("Java"), "Course names are trimmed");
        try {
            courses.addCourse("Invalid", "Invalid duration", 0);
            fail("Zero duration should fail");
        } catch (InvalidInputException expected) {
            check(courses.listCourses().size() == 1, "Invalid course is not added");
        }
        courses.setCourseActive(course.getId(), false);
        check(!course.isActive(), "Deactivate course");
        courses.setCourseActive(course.getId(), true);
        check(course.isActive(), "Reactivate course");
        courses.listCourses().clear();
        check(courses.listCourses().size() == 1, "Course list is a copy");
        try {
            courses.findCourseById(-1);
            fail("Missing course should fail");
        } catch (EntityNotFoundException expected) {
            check(expected.getMessage().contains("Course"), "Missing course message is clear");
        }
    }

    private static void testEnrollments() {
        StudentService students = new StudentService();
        CourseService courses = new CourseService();
        EnrollmentService enrollments = new EnrollmentService(students, courses);
        Student student = students.addStudent("Ada", "Lovelace", "A");
        Course course = courses.addCourse("Java", "Fundamentals", 6);
        check(enrollments.getEnrollmentsForStudent(student.getId()).isEmpty(), "Empty enrollment list");
        try {
            enrollments.enrollStudent(-1, course.getId());
            fail("Unknown student should fail");
        } catch (EntityNotFoundException expected) {
            check(enrollments.getEnrollmentsForStudent(student.getId()).isEmpty(), "No orphan enrollment");
        }
        try {
            enrollments.enrollStudent(student.getId(), -1);
            fail("Unknown course should fail");
        } catch (EntityNotFoundException expected) {
            check(enrollments.getEnrollmentsForStudent(student.getId()).isEmpty(), "Unknown course not enrolled");
        }
        courses.setCourseActive(course.getId(), false);
        try {
            enrollments.enrollStudent(student.getId(), course.getId());
            fail("Inactive course should fail");
        } catch (InvalidInputException expected) {
            check(enrollments.getEnrollmentsForStudent(student.getId()).isEmpty(), "Inactive course blocked");
        }
        courses.setCourseActive(course.getId(), true);
        Enrollment first = enrollments.enrollStudent(student.getId(), course.getId());
        check(first.getEnrollmentDate().equals(LocalDate.now()), "Enrollment records today's date");
        try {
            enrollments.enrollStudent(student.getId(), course.getId());
            fail("Duplicate enrollment should fail");
        } catch (InvalidInputException expected) {
            check(enrollments.getEnrollmentsForStudent(student.getId()).size() == 1, "Duplicate blocked");
        }
        try {
            enrollments.updateEnrollmentStatus(first.getId(), null);
            fail("Null status should fail");
        } catch (InvalidInputException expected) {
            check(first.getStatus() == EnrollmentStatus.ACTIVE, "Null status leaves enrollment unchanged");
        }
        enrollments.updateEnrollmentStatus(first.getId(), EnrollmentStatus.CANCELLED);
        Enrollment second = enrollments.enrollStudent(student.getId(), course.getId());
        check(second.getId() != first.getId(), "Can re-enroll after cancellation with a new ID");
        enrollments.updateEnrollmentStatus(second.getId(), EnrollmentStatus.COMPLETED);
        try {
            enrollments.updateEnrollmentStatus(second.getId(), EnrollmentStatus.CANCELLED);
            fail("Completed enrollment should not change");
        } catch (InvalidInputException expected) {
            check(second.getStatus() == EnrollmentStatus.COMPLETED, "Terminal status is preserved");
        }
        try {
            enrollments.enrollStudent(student.getId(), course.getId());
            fail("Completed course should not be enrolled again");
        } catch (InvalidInputException expected) {
            check(enrollments.getEnrollmentsForStudent(student.getId()).size() == 2,
                    "Completed course duplicate blocked");
        }
        Student other = students.addStudent("Grace", "Hopper", "B");
        check(enrollments.getEnrollmentsForStudent(other.getId()).isEmpty(), "Student results are filtered");
        students.removeStudent(other.getId());
        try {
            enrollments.enrollStudent(other.getId(), course.getId());
            fail("Inactive student should fail");
        } catch (InvalidInputException expected) {
            check(enrollments.getEnrollmentsForStudent(other.getId()).isEmpty(), "Inactive student blocked");
        }
        students.removeStudent(student.getId());
        enrollments.getEnrollmentsForStudent(student.getId()).clear();
        check(enrollments.getEnrollmentsForStudent(student.getId()).size() == 2,
                "History survives deactivation and clearing a returned list");
        try {
            enrollments.updateEnrollmentStatus(-1, EnrollmentStatus.COMPLETED);
            fail("Missing enrollment should fail");
        } catch (EntityNotFoundException expected) {
            check(expected.getMessage().contains("Enrollment"), "Missing enrollment reported");
        }
        try {
            enrollments.getEnrollmentsForStudent(-1);
            fail("Missing student enrollment query should fail");
        } catch (EntityNotFoundException expected) {
            check(expected.getMessage().contains("Student"), "Unknown student differs from empty history");
        }
    }

    private static void testConsoleWorkflows() {
        // Counters are process-wide; discover the next IDs instead of assuming they start at 1.
        StudentService probeStudents = new StudentService();
        CourseService probeCourses = new CourseService();
        Student probeStudent = probeStudents.addStudent("Probe", "Student", "P");
        Course probeCourse = probeCourses.addCourse("Probe", "Probe", 1);
        Enrollment probeEnrollment = new EnrollmentService(probeStudents, probeCourses)
                .enrollStudent(probeStudent.getId(), probeCourse.getId());
        int studentId = probeStudent.getId() + 1;
        int courseId = probeCourse.getId() + 1;
        int enrollmentId = probeEnrollment.getId() + 1;
        String output = runConsole("1\n1\nAlan\nTuring\nalan@example.com\nA\n"
                + "1\n2\n1\n3\n" + studentId + "\n"
                + "1\n4\n" + studentId + "\nAlan\nTuring\n\nB\n"
                + "2\n1\nJava\nCore Java\n8\n2\n2\n"
                + "3\n1\n" + studentId + "\n" + courseId + "\n"
                + "3\n2\n" + studentId + "\n"
                + "3\n4\n" + enrollmentId + "\n"
                + "3\n2\n" + studentId + "\n"
                + "3\n1\n" + studentId + "\n" + courseId + "\n"
                + "3\n3\n" + (enrollmentId + 1) + "\n"
                + "3\n2\n" + studentId + "\n"
                + "3\n4\n" + (enrollmentId + 1) + "\n"
                + "2\n4\n" + courseId + "\n2\n3\n" + courseId + "\n"
                + "1\n5\n" + studentId + "\n1\n2\n0\n");
        contains(output, "Student saved with ID " + studentId);
        contains(output, "Alan Turing (Batch: A)");
        contains(output, "Course created with ID " + courseId);
        contains(output, "8 weeks | ACTIVE");
        contains(output, "Enrollment created with ID");
        contains(output, "Course: Java (ID " + courseId + ")");
        contains(output, "Enrollment marked CANCELLED.");
        contains(output, "Enrollment marked COMPLETED.");
        contains(output, "| CANCELLED");
        contains(output, "| COMPLETED");
        contains(output, "Only active enrollments can be completed or cancelled.");
        contains(output, "Course deactivated.");
        contains(output, "Course activated.");
        contains(output, "Student deactivated.");
        contains(output, "Alan Turing (Batch: B) | Email: (not provided) | INACTIVE");
        contains(output, "Goodbye!");
    }

    private static void testConsoleInvalidInput() {
        String output = runConsole("abc\n999999999999999999\n9\n"
                + "1\n2\n2\n2\n1\n3\n-1\n3\n2\n-1\n"
                + "1\n9\n2\n9\n3\n9\n0\n");
        contains(output, "Invalid number.");
        contains(output, "Invalid option.");
        contains(output, "No students found.");
        contains(output, "No courses found.");
        contains(output, "Student with ID -1 was not found.");
        contains(output, "Invalid student menu option.");
        contains(output, "Invalid course menu option.");
        contains(output, "Invalid enrollment menu option.");
        contains(output, "Goodbye!");
    }

    private static void testEndOfInput() {
        contains(runConsole(""), "Input ended. Exiting");
        String output = runConsole("1\n1\nUnfinished\n");
        contains(output, "Input ended. Exiting");
        check(!output.contains("Student saved"), "EOF does not save a partial student");
        contains(output, "Goodbye!");
    }

    private static String runConsole(String input) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream output = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(output);
            Main.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static void contains(String output, String expected) {
        check(output.contains(expected), "Console output contains: " + expected);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            fail(message);
        }
        checks++;
    }

    private static void fail(String message) {
        throw new AssertionError(message);
    }
}
