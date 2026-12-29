
package com.wtn.marksservice.service;

import com.wtn.marksservice.entity.Marks;
import com.wtn.marksservice.repository.MarksRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MarksService {

    private final MarksRepository repository;

    public MarksService(MarksRepository repository) {
        this.repository = repository;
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
}
