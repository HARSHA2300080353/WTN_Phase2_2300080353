
package com.wtn.studentopenapi.repository;

import com.wtn.studentopenapi.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository
        extends JpaRepository<Student, Integer> {
}
