package com.example.ltccheck.model.dto;

import lombok.Data;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Data
public class CreateOrUpdateScheduleRequestDto {
    private Long groupId;
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
}