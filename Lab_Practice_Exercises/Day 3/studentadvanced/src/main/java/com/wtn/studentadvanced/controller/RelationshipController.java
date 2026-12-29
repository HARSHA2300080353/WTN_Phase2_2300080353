
package com.wtn.studentadvanced.controller;

import com.wtn.studentadvanced.entity.*;
import com.wtn.studentadvanced.repository.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RestController
@RequestMapping("/relationships")
@Transactional
public class RelationshipController {

    private final StudentRepository studentRepository;
    private final AddressRepository addressRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    public RelationshipController(
            StudentRepository studentRepository,
            AddressRepository addressRepository,
            DepartmentRepository departmentRepository,
            CourseRepository courseRepository) {

        this.studentRepository = studentRepository;
        this.addressRepository = addressRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
    }

    @PostMapping("/students/{studentId}/address")
    public ResponseEntity<Student> assignAddress(
            @PathVariable("studentId") int studentId,
            @RequestBody Address address) {

        Student student = studentRepository
                .findById(studentId).orElse(null);

        if (student == null) {
            return ResponseEntity.notFound().build();
        }

        if (student.getAddress() != null) {
            return ResponseEntity.status(409).build();
        }

        address.setAddressId(null);
        student.setAddress(address);

        return ResponseEntity.ok(
                studentRepository.save(student));
    }

    @GetMapping("/addresses")
    public List<Address> getAddresses() {
        return addressRepository.findAll();
    }

    @PostMapping("/departments")
    public ResponseEntity<Department> createDepartment(
            @RequestBody Department department) {

        return ResponseEntity.status(201)
                .body(departmentRepository.save(department));
    }

    @PutMapping("/students/{studentId}/department/{departmentId}")
    public ResponseEntity<Student> assignDepartment(
            @PathVariable("studentId") int studentId,
            @PathVariable("departmentId") Long departmentId) {

        Student student = studentRepository
                .findById(studentId).orElse(null);

        Department department = departmentRepository
                .findById(departmentId).orElse(null);

        if (student == null || department == null) {
            return ResponseEntity.notFound().build();
        }

        student.setDepartmentEntity(department);
        student.setDepartment(department.getDepartmentName());

        return ResponseEntity.ok(
                studentRepository.save(student));
    }

    @GetMapping("/departments")
    public List<Department> getDepartments() {
        return departmentRepository.findAll();
    }

    @GetMapping("/departments/{departmentId}/students")
    public ResponseEntity<List<Student>> getDepartmentStudents(
            @PathVariable("departmentId") Long departmentId) {

        Department department = departmentRepository
                .findById(departmentId).orElse(null);

        if (department == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                List.copyOf(department.getStudents()));
    }

    @PostMapping("/courses")
    public ResponseEntity<Course> createCourse(
            @RequestBody Course course) {

        return ResponseEntity.status(201)
                .body(courseRepository.save(course));
    }

    @PutMapping("/students/{studentId}/courses/{courseId}")
    public ResponseEntity<Student> assignCourse(
            @PathVariable("studentId") int studentId,
            @PathVariable("courseId") Long courseId) {

        Student student = studentRepository
                .findById(studentId).orElse(null);

        Course course = courseRepository
                .findById(courseId).orElse(null);

        if (student == null || course == null) {
            return ResponseEntity.notFound().build();
        }

        student.getCourses().add(course);

        return ResponseEntity.ok(
                studentRepository.save(student));
    }

    @GetMapping("/courses")
    public List<Course> getCourses() {
        return courseRepository.findAll();
    }

    @GetMapping("/courses/{courseId}/students")
    public ResponseEntity<List<Student>> getCourseStudents(
            @PathVariable("courseId") Long courseId) {

        Course course = courseRepository
                .findById(courseId).orElse(null);

        if (course == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                List.copyOf(course.getStudents()));
    }
}
