
package com.wtn.studentmonolith.controller;

import com.wtn.studentmonolith.entity.Department;
import com.wtn.studentmonolith.repository.DepartmentRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentRepository repository;

    public DepartmentController(DepartmentRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Department> addDepartment(
            @RequestBody Department department) {

        return ResponseEntity.status(201)
                .body(repository.save(department));
    }

    @GetMapping
    public List<Department> getDepartments() {
        return repository.findAll();
    }
}
