
package com.wtn.studentvalidation.repository;

import com.wtn.studentvalidation.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository
        extends JpaRepository<Student, Integer> {
}
