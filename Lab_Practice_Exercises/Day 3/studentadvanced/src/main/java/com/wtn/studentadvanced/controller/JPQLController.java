
package com.wtn.studentadvanced.controller;

import com.wtn.studentadvanced.entity.Student;
import com.wtn.studentadvanced.repository.StudentRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/jpql")
public class JPQLController {

    private final StudentRepository repository;

    public JPQLController(StudentRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/marks/{marks}")
    public List<Student> getStudentsAboveMarks(
            @PathVariable("marks") double marks) {

        return repository.findStudentsAboveMarks(marks);
    }

    @GetMapping("/department/{department}")
    public List<Student> getStudentsByDepartment(
            @PathVariable("department") String department) {

        return repository.findStudentsByDepartment(department);
    }

    @GetMapping("/average")
    public Double getAverageMarks() {

        return repository.findAverageMarks();
    }
}
