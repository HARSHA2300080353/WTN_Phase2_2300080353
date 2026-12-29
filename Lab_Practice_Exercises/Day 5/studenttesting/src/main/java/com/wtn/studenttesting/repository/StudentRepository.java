
package com.wtn.studenttesting.repository;

import com.wtn.studenttesting.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository
        extends JpaRepository<Student, Integer> {
}
