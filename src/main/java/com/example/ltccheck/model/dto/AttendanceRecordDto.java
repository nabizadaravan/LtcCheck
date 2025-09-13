package com.example.ltccheck.model.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AttendanceRecordDto {
    private String studentFullName;
    private LocalDate checkInDate;
    private LocalTime checkInTime;

    public AttendanceRecordDto(String studentFullName, LocalDate checkInDate, LocalTime checkInTime) {
        this.studentFullName = studentFullName;
        this.checkInDate = checkInDate;
        this.checkInTime = checkInTime;
    }
}