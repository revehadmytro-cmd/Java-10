package com.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Student {

    private long id;
    private String firstName;
    private String lastName;
    private String university;
    private String faculty;
    private String phone;
    private String group;
    private int age;

    public Student() {
    }

    public Student(long id,
                   String firstName,
                   String lastName,
                   String university,
                   String faculty,
                   String phone,
                   String group,
                   int age) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.university = university;
        this.faculty = faculty;
        this.phone = phone;
        this.group = group;
        this.age = age;
    }

    @JsonProperty("id")
    public long getId() {
        return id;
    }

    @JsonProperty("id")
    public void setId(long id) {
        this.id = id;
    }

    @JsonProperty("firstName")
    public String getFirstName() {
        return firstName;
    }

    @JsonProperty("firstName")
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    @JsonProperty("lastName")
    public String getLastName() {
        return lastName;
    }

    @JsonProperty("lastName")
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    @JsonProperty("university")
    public String getUniversity() {
        return university;
    }

    @JsonProperty("university")
    public void setUniversity(String university) {
        this.university = university;
    }

    @JsonProperty("faculty")
    public String getFaculty() {
        return faculty;
    }

    @JsonProperty("faculty")
    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }

    @JsonProperty("phone")
    public String getPhone() {
        return phone;
    }

    @JsonProperty("phone")
    public void setPhone(String phone) {
        this.phone = phone;
    }

    @JsonProperty("group")
    public String getGroup() {
        return group;
    }

    @JsonProperty("group")
    public void setGroup(String group) {
        this.group = group;
    }

    @JsonProperty("age")
    public int getAge() {
        return age;
    }

    @JsonProperty("age")
    public void setAge(int age) {
        this.age = age;
    }
}
