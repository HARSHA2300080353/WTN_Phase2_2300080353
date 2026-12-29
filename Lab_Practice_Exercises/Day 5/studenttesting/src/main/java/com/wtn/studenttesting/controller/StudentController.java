
package com.wtn.studenttesting.controller;

import com.wtn.studenttesting.entity.Student;
import com.wtn.studenttesting.service.StudentService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(
            @RequestBody Student student) {

        return ResponseEntity.status(201)
                .body(service.createStudent(student));
    }

    @GetMapping("/{id}")
    public Student getStudent(
            @PathVariable("id") int id) {

        return service.getStudentById(id);
    }

    @GetMapping
    public List<Student> getAllStudents() {
        return service.getAllStudents();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(
            @PathVariable("id") int id) {

        service.deleteStudent(id);

        return ResponseEntity.noContent().build();
    }
}
