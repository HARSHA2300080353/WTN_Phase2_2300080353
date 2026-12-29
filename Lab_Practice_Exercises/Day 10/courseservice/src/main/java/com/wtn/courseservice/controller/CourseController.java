
package com.wtn.courseservice.controller;

import com.wtn.courseservice.entity.Course;
import com.wtn.courseservice.service.CourseService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/courses")
public class CourseController {

    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Course> addCourse(
            @RequestBody Course course) {

        return ResponseEntity.status(201)
                .body(service.addCourse(course));
    }

    @GetMapping
    public List<Course> getCourses() {
        return service.getAllCourses();
    }

    @GetMapping("/{id}")
    public Course getCourse(
            @PathVariable("id") int id) {

        return service.getCourseById(id);
    }
}
