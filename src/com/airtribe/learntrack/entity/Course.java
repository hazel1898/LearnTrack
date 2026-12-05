package com.airtribe.learntrack.entity;

import com.airtribe.learntrack.util.InputValidator;

public class Course {
    private final int id;
    private String courseName;
    private String description;
    private int durationInWeeks;
    private boolean active;

    public Course(int id, String courseName, String description, int durationInWeeks) {
        this.id = InputValidator.requirePositive(id, "Course ID");
        setCourseName(courseName);
        setDescription(description);
        setDurationInWeeks(durationInWeeks);
        active = true;
    }

    public int getId() {
        return id;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = InputValidator.requireText(courseName, "Course name");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = InputValidator.requireText(description, "Description");
    }

    public int getDurationInWeeks() {
        return durationInWeeks;
    }

    public void setDurationInWeeks(int durationInWeeks) {
        this.durationInWeeks = InputValidator.requirePositive(durationInWeeks, "Duration");
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
