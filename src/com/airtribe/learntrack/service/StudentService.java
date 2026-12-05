package com.airtribe.learntrack.service;

import java.util.ArrayList;

import com.airtribe.learntrack.entity.Student;
import com.airtribe.learntrack.exception.EntityNotFoundException;
import com.airtribe.learntrack.util.IdGenerator;

public class StudentService {
    private final ArrayList<Student> students = new ArrayList<>();

    public Student addStudent(String firstName, String lastName, String email, String batch) {
        Student student = new Student(IdGenerator.getNextStudentId(), firstName, lastName, email, batch);
        students.add(student);
        return student;
    }

    public Student addStudent(String firstName, String lastName, String batch) {
        return addStudent(firstName, lastName, "", batch);
    }

    public Student findStudentById(int id) {
        for (Student student : students) {
            if (student.getId() == id) {
                return student;
            }
        }
        throw new EntityNotFoundException("Student with ID " + id + " was not found.");
    }

    public ArrayList<Student> listStudents() {
        return new ArrayList<>(students);
    }

    public Student updateStudent(int id, String firstName, String lastName, String email, String batch) {
        Student student = findStudentById(id);
        // Validate every field before changing the stored student.
        Student validated = new Student(id, firstName, lastName, email, batch);
        student.setFirstName(validated.getFirstName());
        student.setLastName(validated.getLastName());
        student.setEmail(validated.getEmail());
        student.setBatch(validated.getBatch());
        return student;
    }

    public void removeStudent(int id) {
        findStudentById(id).setActive(false);
    }
}
