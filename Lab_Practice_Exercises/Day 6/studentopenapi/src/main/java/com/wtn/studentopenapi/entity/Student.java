
package com.wtn.studentopenapi.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;

@Entity
@Table(name = "students")
@Schema(description = "Student information")
public class Student {

    @Id
    @Schema(description = "Unique student ID", example = "1")
    private int studentId;

    @NotBlank(message = "Student name cannot be empty")
    @Schema(description = "Full name of the student", example = "Harsha")
    private String studentName;

    @Schema(description = "Student department", example = "AI & DS")
    private String department;

    @NotBlank
    @Email(message = "Email must be valid")
    @Schema(description = "Student email address", example = "harsha@example.com")
    private String email;

    @DecimalMin("0")
    @DecimalMax("100")
    @Schema(description = "Student marks", example = "85",
            minimum = "0", maximum = "100")
    private double marks;

    public Student() {
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }
}
