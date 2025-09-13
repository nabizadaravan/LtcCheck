
package com.example.ltccheck.repository;

import com.example.ltccheck.model.entity.Student;
import com.example.ltccheck.model.entity.StudentGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUsername(String username);


    List<Student> findAllByStudentGroupId(Long groupId);
}