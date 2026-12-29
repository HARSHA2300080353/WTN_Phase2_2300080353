
package com.wtn.studentadvanced.controller;

import com.wtn.studentadvanced.entity.Student;
import com.wtn.studentadvanced.repository.StudentRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

    @GetMapping("/page")
    public Page<Student> getStudentsByPage(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "3") int size) {

        Pageable pageable = PageRequest.of(
                page, size, Sort.by("studentId"));

        return repository.findAll(pageable);
    }

    @GetMapping("/sort/name")
    public List<Student> sortByName() {

        return repository.findAll(
                Sort.by(Sort.Direction.ASC, "studentName"));
    }

    @GetMapping("/sort/marks")
    public List<Student> sortByMarks() {

        return repository.findAll(
                Sort.by(Sort.Direction.DESC, "marks"));
    }

    @GetMapping("/department/{department}")
    public List<Student> getByDepartment(
            @PathVariable("department") String department) {

        return repository.findByDepartment(department);
    }
}
