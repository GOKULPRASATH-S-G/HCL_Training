package com.hcl.studentanalytics.data;

import com.hcl.studentanalytics.model.Student;

import java.util.List;

public final class StudentData {

    private StudentData() {
    }

    public static List<Student> getStudents() {

        return List.of(
                new Student(101, "Arun Kumar", "Computer Science", 5, 88.0, 91.5, 85.0),
                new Student(102, "Priya Nair", "Computer Science", 5, 76.0, 82.0, 79.5),
                new Student(103, "Karthik Raja", "Computer Science", 3, 64.0, 70.0, 68.5),
                new Student(104, "Sneha Iyer", "Information Technology", 6, 92.0, 89.0, 94.0),
                new Student(105, "Rohan Verma", "Information Technology", 4, 71.0, 74.0, 69.0),
                new Student(106, "Divya Menon", "Information Technology", 6, 81.0, 78.5, 84.0),
                new Student(107, "Vikram Patel", "Artificial Intelligence", 5, 95.0, 94.0, 96.5),
                new Student(108, "Ananya Rao", "Artificial Intelligence", 5, 84.5, 87.0, 82.5),
                new Student(109, "Siddharth Joshi", "Artificial Intelligence", 3, 58.0, 62.0, 60.0),
                new Student(110, "Meera Krishnan", "Electronics", 4, 79.0, 83.0, 77.5),
                new Student(111, "Aditya Sharma", "Electronics", 6, 67.5, 72.0, 69.5),
                new Student(112, "Kavya Reddy", "Electronics", 4, 86.0, 88.5, 90.0));
    }
}
