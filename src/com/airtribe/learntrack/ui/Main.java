package com.airtribe.learntrack.ui;

import java.util.Scanner;

import com.airtribe.learntrack.service.CourseService;
import com.airtribe.learntrack.service.EnrollmentService;
import com.airtribe.learntrack.service.StudentService;

public class Main {
    public static void main(String[] args) {
        StudentService students = new StudentService();
        CourseService courses = new CourseService();
        EnrollmentService enrollments = new EnrollmentService(students, courses);
        try (Scanner scanner = new Scanner(System.in)) {
            new ConsoleMenu(scanner, students, courses, enrollments).run();
        }
    }
}
