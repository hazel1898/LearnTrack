package com.airtribe.learntrack.entity;

import com.airtribe.learntrack.util.InputValidator;

public class Person {
    private final int id;
    private String firstName;
    private String lastName;
    private String email;

    public Person(int id, String firstName, String lastName, String email) {
        this.id = InputValidator.requirePositive(id, "Person ID");
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
    }

    public int getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = InputValidator.requireText(firstName, "First name");
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = InputValidator.requireText(lastName, "Last name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = InputValidator.optionalEmail(email);
    }

    public String getDisplayName() {
        return firstName + " " + lastName;
    }
}
