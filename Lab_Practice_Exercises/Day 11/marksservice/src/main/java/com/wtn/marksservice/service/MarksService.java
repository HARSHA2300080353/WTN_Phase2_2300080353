package com.wtn.marksservice.service;

import com.wtn.marksservice.entity.Marks;
import com.wtn.marksservice.repository.MarksRepository;
import com.wtn.marksservice.client.StudentClient;
import com.wtn.marksservice.client.CourseClient;
import com.wtn.marksservice.dto.StudentDTO;
import com.wtn.marksservice.dto.CourseDTO;
import com.wtn.marksservice.dto.MarksDetailsDTO;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MarksService {

    private final MarksRepository repository;
    private final StudentClient studentClient;
    private final CourseClient courseClient;

    public MarksService(
            MarksRepository repository,
            StudentClient studentClient,
            CourseClient courseClient) {

        this.repository = repository;
        this.studentClient = studentClient;
        this.courseClient = courseClient;
    }

    public Marks addMarks(Marks marks) {

        if (marks.getScore() < 0 ||
                marks.getScore() > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Marks must be between 0 and 100");
        }

        return repository.save(marks);
    }

    public List<Marks> getAllMarks() {
        return repository.findAll();
    }

    public List<Marks> getMarksByStudentId(int studentId) {
        return repository.findByStudentId(studentId);
    }

    public MarksDetailsDTO getMarksDetails(int id) {

        Marks marks = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Marks not found"));

        StudentDTO student =
                studentClient.getStudentById(
                        marks.getStudentId());

        CourseDTO course =
                courseClient.getCourseById(
                        marks.getCourseId());

        return new MarksDetailsDTO(
                marks.getMarksId(),
                marks.getScore(),
                student,
                course
        );
    }
}