package com.airtribe.learntrack.service;

import java.util.ArrayList;

import com.airtribe.learntrack.entity.Course;
import com.airtribe.learntrack.entity.Enrollment;
import com.airtribe.learntrack.entity.EnrollmentStatus;
import com.airtribe.learntrack.entity.Student;
import com.airtribe.learntrack.exception.EntityNotFoundException;
import com.airtribe.learntrack.exception.InvalidInputException;
import com.airtribe.learntrack.util.IdGenerator;

public class EnrollmentService {
    private final ArrayList<Enrollment> enrollments = new ArrayList<>();
    private final StudentService studentService;
    private final CourseService courseService;

    public EnrollmentService(StudentService studentService, CourseService courseService) {
        if (studentService == null || courseService == null) {
            throw new InvalidInputException("Student and course services are required.");
        }
        this.studentService = studentService;
        this.courseService = courseService;
    }

    public Enrollment enrollStudent(int studentId, int courseId) {
        Student student = studentService.findStudentById(studentId);
        Course course = courseService.findCourseById(courseId);
        if (!student.isActive() || !course.isActive()) {
            throw new InvalidInputException("Both the student and course must be active.");
        }
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getStudentId() == studentId && enrollment.getCourseId() == courseId
                    && enrollment.getStatus() != EnrollmentStatus.CANCELLED) {
                throw new InvalidInputException("Student is already enrolled in or has completed this course.");
            }
        }
        Enrollment enrollment = new Enrollment(IdGenerator.getNextEnrollmentId(), studentId, courseId);
        enrollments.add(enrollment);
        return enrollment;
    }

    public Enrollment findEnrollmentById(int id) {
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getId() == id) {
                return enrollment;
            }
        }
        throw new EntityNotFoundException("Enrollment with ID " + id + " was not found.");
    }

    public ArrayList<Enrollment> getEnrollmentsForStudent(int studentId) {
        studentService.findStudentById(studentId);
        ArrayList<Enrollment> matches = new ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getStudentId() == studentId) {
                matches.add(enrollment);
            }
        }
        return matches;
    }

    public void updateEnrollmentStatus(int id, EnrollmentStatus status) {
        findEnrollmentById(id).setStatus(status);
    }
}
