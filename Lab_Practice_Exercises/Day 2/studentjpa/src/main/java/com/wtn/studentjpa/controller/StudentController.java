
package com.wtn.studentjpa.controller;

import com.wtn.studentjpa.entity.Student;
import com.wtn.studentjpa.repository.StudentRepository;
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
    public ResponseEntity<Student> saveStudent(
            @RequestBody Student student) {

        if (repository.existsById(student.getStudentId())) {
            return ResponseEntity.status(409).build();
        }

        return ResponseEntity.status(201)
                .body(repository.save(student));
    }

    @GetMapping
    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(
            @PathVariable("id") int id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStudent(
            @PathVariable("id") int id) {

        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);

        return ResponseEntity.ok(
                "Student deleted successfully");
    }

    @GetMapping("/department/{department}")
    public List<Student> getByDepartment(
            @PathVariable("department") String department) {

        return repository.findByDepartment(department);
    }

    @GetMapping("/name/{name}")
    public List<Student> getByStudentName(
            @PathVariable("name") String name) {

        return repository.findByStudentName(name);
    }

    @GetMapping("/marks/{marks}")
    public List<Student> getByMarksGreaterThan(
            @PathVariable("marks") double marks) {

        return repository.findByMarksGreaterThan(marks);
    }
}
