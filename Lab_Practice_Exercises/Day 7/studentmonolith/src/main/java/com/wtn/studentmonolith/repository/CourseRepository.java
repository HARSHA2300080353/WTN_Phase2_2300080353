
package com.wtn.studentmonolith.repository;

import com.wtn.studentmonolith.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository
        extends JpaRepository<Course, Integer> {
}
