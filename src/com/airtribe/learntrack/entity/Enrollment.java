package com.airtribe.learntrack.entity;

import java.time.LocalDate;

import com.airtribe.learntrack.exception.InvalidInputException;
import com.airtribe.learntrack.util.InputValidator;

public class Enrollment {
    private final int id;
    private final int studentId;
    private final int courseId;
    private final LocalDate enrollmentDate;
    private EnrollmentStatus status;

    public Enrollment(int id, int studentId, int courseId) {
        this.id = InputValidator.requirePositive(id, "Enrollment ID");
        this.studentId = InputValidator.requirePositive(studentId, "Student ID");
        this.courseId = InputValidator.requirePositive(courseId, "Course ID");
        enrollmentDate = LocalDate.now();
        status = EnrollmentStatus.ACTIVE;
    }

    public int getId() {
        return id;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getCourseId() {
        return courseId;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrollmentStatus status) {
        if (status == null) {
            throw new InvalidInputException("Enrollment status must not be empty.");
        }
        if (this.status != EnrollmentStatus.ACTIVE || status == EnrollmentStatus.ACTIVE) {
            throw new InvalidInputException("Only active enrollments can be completed or cancelled.");
        }
        this.status = status;
    }
}
