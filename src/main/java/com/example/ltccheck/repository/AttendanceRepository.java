
package com.example.ltccheck.repository;

import com.example.ltccheck.model.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findAllByOrderByCheckInTimeDesc();

    List<Attendance> findByStudentUsernameOrderByCheckInTimeDesc(String username);


    @Query("SELECT COUNT(a) > 0 FROM Attendance a WHERE a.student.id = :studentId AND DATE(a.checkInTime) = :date")
    boolean existsByStudentIdAndDate(Long studentId, LocalDate date);

    List<Attendance> findByStudentId(Long studentId);
}