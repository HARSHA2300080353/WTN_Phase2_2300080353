
package com.wtn.studenttesting.service;

import com.wtn.studenttesting.entity.Student;
import com.wtn.studenttesting.repository.StudentRepository;
import com.wtn.studenttesting.exception.StudentNotFoundException;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public Student createStudent(Student student) {
        return repository.save(student);
    }

    public Student getStudentById(int id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new StudentNotFoundException(
                                "Student not found with ID: " + id));
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    public void deleteStudent(int id) {

        if (!repository.existsById(id)) {
            throw new StudentNotFoundException(
                    "Student not found with ID: " + id);
        }

        repository.deleteById(id);
    }
}
