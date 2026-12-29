
package com.wtn.studentadvanced.repository;

import com.wtn.studentadvanced.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface StudentRepository
        extends JpaRepository<Student, Integer> {

    List<Student> findByDepartment(String department);

    @Query("SELECT s FROM Student s WHERE s.marks > :marks")
    List<Student> findStudentsAboveMarks(
            @Param("marks") double marks);

    @Query("SELECT s FROM Student s WHERE s.department = :department")
    List<Student> findStudentsByDepartment(
            @Param("department") String department);

    @Query("SELECT AVG(s.marks) FROM Student s")
    Double findAverageMarks();
}
