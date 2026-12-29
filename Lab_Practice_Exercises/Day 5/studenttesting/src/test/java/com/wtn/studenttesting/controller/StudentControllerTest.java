
package com.wtn.studenttesting.controller;

import com.wtn.studenttesting.entity.Student;
import com.wtn.studenttesting.repository.StudentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository repository;

    @BeforeEach
    void setUp() {

        repository.deleteAll();

        repository.save(new Student(
                1,
                "Harsha",
                "AI & DS",
                "harsha@example.com",
                85
        ));
    }

    @Test
    void testCreateStudent() throws Exception {

        String json = """
                {
                    "studentId": 2,
                    "studentName": "Ravi",
                    "department": "CSE",
                    "email": "ravi@example.com",
                    "marks": 75
                }
                """;

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value(2))
                .andExpect(jsonPath("$.studentName").value("Ravi"));

        assertTrue(repository.existsById(2));
    }

    @Test
    void testGetStudent() throws Exception {

        mockMvc.perform(get("/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.studentName").value("Harsha"));
    }

    @Test
    void testStudentNotFound() throws Exception {

        mockMvc.perform(get("/students/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetAllStudents() throws Exception {

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName")
                        .value("Harsha"));
    }

    @Test
    void testDeleteStudent() throws Exception {

        mockMvc.perform(delete("/students/1"))
                .andExpect(status().isNoContent());

        assertFalse(repository.existsById(1));

        mockMvc.perform(get("/students/1"))
                .andExpect(status().isNotFound());
    }
}
