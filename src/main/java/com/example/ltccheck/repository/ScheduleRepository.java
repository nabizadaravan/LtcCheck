package com.example.ltccheck.repository;

import com.example.ltccheck.model.entity.Schedule;
import com.example.ltccheck.model.entity.StudentGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {


    Optional<Schedule> findByStudentGroupAndDayOfWeekAndStartTime(
            StudentGroup studentGroup, DayOfWeek dayOfWeek, LocalTime startTime);


    List<Schedule> findAll();


    List<Schedule> findAllByStudentGroupId(Long groupId);
}