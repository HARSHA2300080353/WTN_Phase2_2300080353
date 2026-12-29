
package com.wtn.studentadvanced.repository;

import com.wtn.studentadvanced.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository
        extends JpaRepository<Department, Long> {
}
