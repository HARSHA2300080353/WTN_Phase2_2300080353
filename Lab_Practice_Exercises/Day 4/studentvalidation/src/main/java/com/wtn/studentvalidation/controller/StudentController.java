
package com.wtn.studentvalidation.controller;

import jakarta.validation.Valid;
import com.wtn.studentvalidation.entity.Student;
import com.wtn.studentvalidation.repository.StudentRepository;
import com.wtn.studentvalidation.exception.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentRepository repository;

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Student> addStudent(
            @Valid @RequestBody Student student) {

        if (repository.existsById(student.getStudentId())) {
            throw new DuplicateStudentException(
                    "Student ID already exists: "
                            + student.getStudentId());
        }

        if (student.getMarks() < 0 ||
                student.getMarks() > 100) {
            throw new InvalidMarksException(
                    "Marks must be between 0 and 100");
        }

        return ResponseEntity.status(201)
                .body(repository.save(student));
    }

    @GetMapping
    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Student getStudent(@PathVariable("id") int id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new StudentNotFoundException(
                                "Student not found with ID: " + id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStudent(
            @PathVariable("id") int id) {

        if (!repository.existsById(id)) {
            throw new StudentNotFoundException(
                    "Student not found with ID: " + id);
        }

        repository.deleteById(id);

        return ResponseEntity.ok(
                "Student deleted successfully");
    }
}
