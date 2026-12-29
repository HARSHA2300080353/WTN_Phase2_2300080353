
package com.wtn.studentmonolith.controller;

import com.wtn.studentmonolith.entity.Student;
import com.wtn.studentmonolith.entity.Department;
import com.wtn.studentmonolith.repository.StudentRepository;
import com.wtn.studentmonolith.repository.DepartmentRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;

    public StudentController(
            StudentRepository studentRepository,
            DepartmentRepository departmentRepository) {

        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
    }

    @PostMapping
    public ResponseEntity<Student> addStudent(
            @RequestBody Student student,
            @RequestParam("departmentId") int departmentId) {

        Department department = departmentRepository
                .findById(departmentId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Department not found"));

        student.setDepartment(department);

        return ResponseEntity.status(201)
                .body(studentRepository.save(student));
    }

    @GetMapping
    public List<Student> getStudents() {
        return studentRepository.findAll();
    }

    @GetMapping("/{id}")
    public Student getStudent(@PathVariable("id") int id) {

        return studentRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Student not found"));
    }
}
