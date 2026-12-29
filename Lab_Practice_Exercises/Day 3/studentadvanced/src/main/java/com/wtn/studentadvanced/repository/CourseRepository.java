
package com.wtn.studentadvanced.repository;

import com.wtn.studentadvanced.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository
        extends JpaRepository<Course, Long> {
}
