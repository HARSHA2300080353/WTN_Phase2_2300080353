package com.wtn.studentmonolith.repository;

import com.wtn.studentmonolith.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository
        extends JpaRepository<Student, Integer> {
}