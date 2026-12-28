package com.example.studentapp.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private int marks;

    protected Student() { }   // required by JPA

    public Student(String name, int marks) {
        this.name = name;
        this.marks = marks;
    }

    public Student(Long id, String name, int marks) {
        this.id = id;
        this.name = name;
        this.marks = marks;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getMarks() { return marks; }
}
