
package com.wtn.studenttesting.service;

import com.wtn.studenttesting.entity.Student;
import com.wtn.studenttesting.repository.StudentRepository;
import com.wtn.studenttesting.exception.StudentNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @InjectMocks
    private StudentService service;

    private Student student;

    @BeforeEach
    void setUp() {
        student = new Student(
                1,
                "Harsha",
                "AI & DS",
                "harsha@example.com",
                85
        );
    }

    @Test
    void testCreateStudent() {

        when(repository.save(student))
                .thenReturn(student);

        Student result = service.createStudent(student);

        assertNotNull(result);
        assertEquals(1, result.getStudentId());
        assertEquals("Harsha", result.getStudentName());

        verify(repository, times(1)).save(student);
    }

    @Test
    void testGetStudentById() {

        when(repository.findById(1))
                .thenReturn(Optional.of(student));

        Student result = service.getStudentById(1);

        assertNotNull(result);
        assertEquals("Harsha", result.getStudentName());
        assertEquals(85.0, result.getMarks());

        verify(repository, times(1)).findById(1);
    }

    @Test
    void testStudentNotFound() {

        when(repository.findById(999))
                .thenReturn(Optional.empty());

        StudentNotFoundException exception =
                assertThrows(
                        StudentNotFoundException.class,
                        () -> service.getStudentById(999));

        assertEquals(
                "Student not found with ID: 999",
                exception.getMessage());

        verify(repository, times(1)).findById(999);
    }

    @Test
    void testDeleteStudent() {

        when(repository.existsById(1))
                .thenReturn(true);

        service.deleteStudent(1);

        verify(repository, times(1)).existsById(1);
        verify(repository, times(1)).deleteById(1);
    }
}
