package com.example.ltccheck.model.dto;

import lombok.Data;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AbsenceRecordDto {
    private String studentFullName;
    private LocalDate absenceDate;
    private DayOfWeek dayOfWeek;
    private LocalTime lessonStartTime;
    private String groupName;

    public AbsenceRecordDto(String studentFullName, LocalDate absenceDate, DayOfWeek dayOfWeek, LocalTime lessonStartTime, String groupName) {
        this.studentFullName = studentFullName;
        this.absenceDate = absenceDate;
        this.dayOfWeek = dayOfWeek;
        this.lessonStartTime = lessonStartTime;
        this.groupName = groupName;
    }
}