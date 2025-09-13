
package com.example.ltccheck.repository;

import com.example.ltccheck.model.entity.AttendanceToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceTokenRepository extends JpaRepository<AttendanceToken, Long> {
    Optional<AttendanceToken> findByToken(String token);

    List<AttendanceToken> findByStudentId(Long studentId);
}