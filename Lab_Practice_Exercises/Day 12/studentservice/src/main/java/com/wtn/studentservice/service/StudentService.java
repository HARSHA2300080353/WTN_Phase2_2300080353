
package com.wtn.studentservice.service;

import com.wtn.studentservice.entity.Student;
import com.wtn.studentservice.repository.StudentRepository;
import com.wtn.studentservice.event.StudentRegistrationEvent;
import com.wtn.studentservice.kafka.StudentEventProducer;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class StudentService {

    private final StudentRepository repository;

    private final StudentEventProducer producer;

    public StudentService(
            StudentRepository repository,
            StudentEventProducer producer) {

        this.repository = repository;
        this.producer = producer;
    }

    public Student addStudent(Student student) {

        boolean newStudent =
                !repository.existsById(student.getStudentId());

        Student savedStudent = repository.save(student);

        if (newStudent) {

            StudentRegistrationEvent event =
                    new StudentRegistrationEvent(

                            UUID.randomUUID().toString(),

                            "STUDENT_REGISTERED",

                            savedStudent.getStudentId(),

                            savedStudent.getStudentName(),

                            savedStudent.getDepartment(),

                            savedStudent.getEmail(),

                            Instant.now().toString()
                    );

            producer.publishStudentRegistrationEvent(event);
        }

        return savedStudent;
    }

    public List<Student> getAllStudents() {

        return repository.findAll();
    }

    public Student getStudentById(int id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Student not found"));
    }
}
