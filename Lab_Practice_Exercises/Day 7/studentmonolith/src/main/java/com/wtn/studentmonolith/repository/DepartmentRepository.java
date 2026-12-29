
package com.wtn.studentmonolith.repository;

import com.wtn.studentmonolith.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository
        extends JpaRepository<Department, Integer> {
}
