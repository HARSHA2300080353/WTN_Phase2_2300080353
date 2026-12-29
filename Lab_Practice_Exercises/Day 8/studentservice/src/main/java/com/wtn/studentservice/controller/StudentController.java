
package com.wtn.studentservice.controller;

import com.wtn.studentservice.entity.Student;
import com.wtn.studentservice.service.StudentService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Student> addStudent(
            @RequestBody Student student) {

        return ResponseEntity.status(201)
                .body(service.addStudent(student));
    }

    @GetMapping
    public List<Student> getStudents() {
        return service.getAllStudents();
    }

    @GetMapping("/{id}")
    public Student getStudent(
            @PathVariable("id") int id) {

        return service.getStudentById(id);
    }
}
