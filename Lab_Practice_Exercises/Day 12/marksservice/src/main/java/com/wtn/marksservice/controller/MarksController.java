package com.wtn.marksservice.controller;

import com.wtn.marksservice.entity.Marks;
import com.wtn.marksservice.service.MarksService;
import com.wtn.marksservice.dto.MarksDetailsDTO;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/marks")
public class MarksController {

    private final MarksService service;

    public MarksController(MarksService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Marks> addMarks(
            @RequestBody Marks marks) {

        return ResponseEntity.status(201)
                .body(service.addMarks(marks));
    }

    @GetMapping
    public List<Marks> getMarks() {
        return service.getAllMarks();
    }

    @GetMapping("/student/{id}")
    public List<Marks> getStudentMarks(
            @PathVariable("id") int id) {

        return service.getMarksByStudentId(id);
    }

    @GetMapping("/details/{id}")
    public MarksDetailsDTO getMarksDetails(
            @PathVariable("id") int id) {

        return service.getMarksDetails(id);
    }
}