
package com.wtn.studentmonolith.controller;

import com.wtn.studentmonolith.entity.*;
import com.wtn.studentmonolith.repository.*;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/marks")
public class MarksController {

    private final MarksRepository marksRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public MarksController(
            MarksRepository marksRepository,
            StudentRepository studentRepository,
            CourseRepository courseRepository) {

        this.marksRepository = marksRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    @PostMapping
    public ResponseEntity<Marks> addMarks(
            @RequestBody Marks marks,
            @RequestParam("studentId") int studentId,
            @RequestParam("courseId") int courseId) {

        Student student = studentRepository
                .findById(studentId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Student not found"));

        Course course = courseRepository
                .findById(courseId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Course not found"));

        if (marks.getScore() < 0 ||
                marks.getScore() > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Marks must be between 0 and 100");
        }

        marks.setStudent(student);
        marks.setCourse(course);

        return ResponseEntity.status(201)
                .body(marksRepository.save(marks));
    }

    @GetMapping
    public List<Marks> getMarks() {
        return marksRepository.findAll();
    }

    @GetMapping("/student/{id}")
    public List<Marks> getStudentMarks(
            @PathVariable("id") int id) {

        return marksRepository
                .findByStudent_StudentId(id);
    }
}
