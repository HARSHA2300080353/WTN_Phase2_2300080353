
package com.wtn.studentmonolith.controller;

import com.wtn.studentmonolith.entity.Course;
import com.wtn.studentmonolith.entity.Department;
import com.wtn.studentmonolith.repository.CourseRepository;
import com.wtn.studentmonolith.repository.DepartmentRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/courses")
public class CourseController {

    private final CourseRepository courseRepository;
    private final DepartmentRepository departmentRepository;

    public CourseController(
            CourseRepository courseRepository,
            DepartmentRepository departmentRepository) {

        this.courseRepository = courseRepository;
        this.departmentRepository = departmentRepository;
    }

    @PostMapping
    public ResponseEntity<Course> addCourse(
            @RequestBody Course course,
            @RequestParam("departmentId") int departmentId) {

        Department department = departmentRepository
                .findById(departmentId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Department not found"));

        course.setDepartment(department);

        return ResponseEntity.status(201)
                .body(courseRepository.save(course));
    }

    @GetMapping
    public List<Course> getCourses() {
        return courseRepository.findAll();
    }
}
