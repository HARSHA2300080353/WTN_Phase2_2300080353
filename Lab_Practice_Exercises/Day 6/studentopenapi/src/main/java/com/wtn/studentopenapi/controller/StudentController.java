
package com.wtn.studentopenapi.controller;

import com.wtn.studentopenapi.entity.Student;
import com.wtn.studentopenapi.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ArraySchema;

import java.util.List;

@RestController
@RequestMapping("/students")
@Tag(name = "Student Management",
        description = "APIs for student CRUD operations")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @Operation(
            summary = "Get all students",
            description = "Retrieves all student records from the database"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Students retrieved successfully",
            content = @Content(
                    mediaType = "application/json",
                    array = @ArraySchema(
                            schema = @Schema(implementation = Student.class)
                    )
            )
    )
    @GetMapping
    public List<Student> getAllStudents() {
        return service.getAllStudents();
    }

    @Operation(
            summary = "Get student by ID",
            description = "Retrieves a particular student using the student ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Student found",
                    content = @Content(
                            schema = @Schema(implementation = Student.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found",
                    content = @Content
            )
    })
    @GetMapping("/{id}")
    public Student getStudentById(
            @Parameter(description = "Unique student ID",
                    example = "1", required = true)
            @PathVariable("id") int id) {

        return service.getStudentById(id);
    }

    @Operation(
            summary = "Create a student",
            description = "Adds a new student record to the database"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Student created successfully",
                    content = @Content(
                            schema = @Schema(implementation = Student.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid student data",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Student ID already exists",
                    content = @Content
            )
    })
    @PostMapping
    public ResponseEntity<Student> createStudent(
            @Valid @RequestBody Student student) {

        return ResponseEntity.status(201)
                .body(service.createStudent(student));
    }

    @Operation(
            summary = "Update a student",
            description = "Updates an existing student using the student ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Student updated successfully",
                    content = @Content(
                            schema = @Schema(implementation = Student.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid student data",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found",
                    content = @Content
            )
    })
    @PutMapping("/{id}")
    public Student updateStudent(
            @Parameter(description = "Student ID to update",
                    example = "1", required = true)
            @PathVariable("id") int id,
            @Valid @RequestBody Student student) {

        return service.updateStudent(id, student);
    }

    @Operation(
            summary = "Delete a student",
            description = "Deletes an existing student using the student ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Student deleted successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found",
                    content = @Content
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(
            @Parameter(description = "Student ID to delete",
                    example = "1", required = true)
            @PathVariable("id") int id) {

        service.deleteStudent(id);

        return ResponseEntity.noContent().build();
    }
}
