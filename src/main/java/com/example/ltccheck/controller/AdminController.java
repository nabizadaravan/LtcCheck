package com.example.ltccheck.controller;

import com.example.ltccheck.model.dto.*;
import com.example.ltccheck.service.AdminService;
import com.example.ltccheck.service.AttendanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AttendanceService attendanceService;
    private final AdminService adminService;

    public AdminController(AttendanceService attendanceService, AdminService adminService) {
        this.attendanceService = attendanceService;
        this.adminService = adminService;
    }


    @PostMapping("/check-in")
    public ResponseEntity<CheckInResponseDto> processCheckIn(@RequestBody CheckInRequestDto request) {
        return ResponseEntity.ok(attendanceService.processCheckIn(request.getToken()));
    }

    @GetMapping("/history")
    public ResponseEntity<List<AttendanceRecordDto>> getAllHistory() {
        return ResponseEntity.ok(attendanceService.getAllAttendanceHistory());
    }

    @GetMapping("/absences")
    public ResponseEntity<List<AbsenceRecordDto>> getAllAbsenceHistory() {
        return ResponseEntity.ok(attendanceService.getAllAbsenceHistory());
    }


    @PostMapping("/students")
    public ResponseEntity<StudentDetailsDto> createStudent(@RequestBody CreateStudentRequestDto requestDto) {
        return ResponseEntity.ok(adminService.createStudent(requestDto));
    }

    @GetMapping("/students")
    public ResponseEntity<List<StudentDetailsDto>> getAllStudents() {
        return ResponseEntity.ok(adminService.getAllStudents());
    }

    @PutMapping("/students/{studentId}/group")
    public ResponseEntity<StudentDetailsDto> assignGroupToStudent(@PathVariable Long studentId, @RequestBody AssignGroupRequestDto requestDto) {
        return ResponseEntity.ok(adminService.assignGroupToStudent(studentId, requestDto.getGroupId()));
    }

    @DeleteMapping("/students/{studentId}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long studentId) {
        adminService.deleteStudent(studentId);
        return ResponseEntity.noContent().build();
    }


    @PostMapping("/groups")
    public ResponseEntity<GroupDto> createGroup(@RequestBody CreateGroupRequestDto requestDto) {
        return ResponseEntity.ok(adminService.createGroup(requestDto));
    }

    @GetMapping("/groups")
    public ResponseEntity<List<GroupDto>> getAllGroups() {
        return ResponseEntity.ok(adminService.getAllGroups());
    }

    @DeleteMapping("/groups/{groupId}")
    public ResponseEntity<Void> deleteGroup(@PathVariable Long groupId) {
        adminService.deleteGroup(groupId);
        return ResponseEntity.noContent().build();
    }



    @GetMapping("/groups/{groupId}/schedules")
    public ResponseEntity<List<ScheduleDto>> getSchedulesForGroup(@PathVariable Long groupId) {
        return ResponseEntity.ok(adminService.getSchedulesForGroup(groupId));
    }

    @PostMapping("/schedules")
    public ResponseEntity<ScheduleDto> createSchedule(@RequestBody CreateOrUpdateScheduleRequestDto requestDto) {
        return ResponseEntity.ok(adminService.createSchedule(requestDto));
    }

    @PutMapping("/schedules/{scheduleId}")
    public ResponseEntity<ScheduleDto> updateSchedule(@PathVariable Long scheduleId, @RequestBody CreateOrUpdateScheduleRequestDto requestDto) {
        return ResponseEntity.ok(adminService.updateSchedule(scheduleId, requestDto));
    }

    @DeleteMapping("/schedules/{scheduleId}")
    public ResponseEntity<Void> deleteSchedule(@PathVariable Long scheduleId) {
        adminService.deleteSchedule(scheduleId);
        return ResponseEntity.noContent().build();
    }
}