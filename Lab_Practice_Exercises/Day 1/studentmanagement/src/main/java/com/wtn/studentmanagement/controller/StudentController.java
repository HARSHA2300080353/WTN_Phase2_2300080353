
package com.wtn.studentmanagement.controller;

import com.wtn.studentmanagement.model.Student;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final List<Student> students = new ArrayList<>();

    @GetMapping
    public List<Student> getAllStudents() {
        return students;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(
            @PathVariable("id") int id) {

        for (Student student : students) {
            if (student.getStudentId() == id) {
                return ResponseEntity.ok(student);
            }
        }

        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Student> addStudent(
            @RequestBody Student student) {

        for (Student existing : students) {
            if (existing.getStudentId() ==
                    student.getStudentId()) {
                return ResponseEntity.status(409).build();
            }
        }

        students.add(student);

        return ResponseEntity.status(201).body(student);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable("id") int id,
            @RequestBody Student updatedStudent) {

        for (Student student : students) {
            if (student.getStudentId() == id) {

                student.setStudentName(
                        updatedStudent.getStudentName());

                student.setDepartment(
                        updatedStudent.getDepartment());

                student.setEmail(
                        updatedStudent.getEmail());

                student.setMarks(
                        updatedStudent.getMarks());

                return ResponseEntity.ok(student);
            }
        }

        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStudent(
            @PathVariable("id") int id) {

        boolean removed = students.removeIf(
                student -> student.getStudentId() == id);

        if (removed) {
            return ResponseEntity.ok(
                    "Student deleted successfully");
        }

        return ResponseEntity.notFound().build();
    }
}
