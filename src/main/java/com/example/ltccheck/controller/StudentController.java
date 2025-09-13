package com.example.ltccheck.controller;

import com.example.ltccheck.model.dto.AbsenceRecordDto;
import com.example.ltccheck.model.dto.AttendanceRecordDto;
import com.example.ltccheck.model.dto.TokenResponseDto;
import com.example.ltccheck.service.AttendanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final AttendanceService attendanceService;

    public StudentController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping("/token")
    public ResponseEntity<TokenResponseDto> getNewToken(Authentication authentication) {

        String username = authentication.getName();
        TokenResponseDto tokenResponse = attendanceService.generateTokenForStudent(username);
        return ResponseEntity.ok(tokenResponse);
    }



    @GetMapping("/history")
    public ResponseEntity<List<AttendanceRecordDto>> getMyHistory(Authentication authentication) {
        String username = authentication.getName();
        List<AttendanceRecordDto> history = attendanceService.getAttendanceHistoryForStudent(username);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/absences")
    public ResponseEntity<List<AbsenceRecordDto>> getMyAbsenceHistory(Authentication authentication) {
        String username = authentication.getName();
        List<AbsenceRecordDto> absenceHistory = attendanceService.getAbsenceHistoryForStudent(username);
        return ResponseEntity.ok(absenceHistory);
    }


}