package com.example.ltccheck.repository;

import com.example.ltccheck.model.entity.Absence;
import com.example.ltccheck.model.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.LocalDate;

@Repository
public interface AbsenceRepository extends JpaRepository<Absence, Long> {

    List<Absence> findByStudentUsernameOrderByAbsenceDateDesc(String username);


    List<Absence> findAllByOrderByAbsenceDateDesc();


    boolean existsByStudentAndAbsenceDate(Student student, LocalDate date);

    List<Absence> findByStudentId(Long studentId);
}