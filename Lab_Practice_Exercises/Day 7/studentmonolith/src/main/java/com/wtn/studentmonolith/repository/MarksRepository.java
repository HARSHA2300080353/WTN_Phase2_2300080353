
package com.wtn.studentmonolith.repository;

import com.wtn.studentmonolith.entity.Marks;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MarksRepository
        extends JpaRepository<Marks, Integer> {

    List<Marks> findByStudent_StudentId(int studentId);
}
