package com.example.ltccheck.service;

import com.example.ltccheck.exception.TokenException;
import com.example.ltccheck.model.dto.AbsenceRecordDto;
import com.example.ltccheck.model.entity.*;
import com.example.ltccheck.model.dto.AttendanceRecordDto;
import com.example.ltccheck.model.dto.CheckInResponseDto;
import com.example.ltccheck.model.dto.TokenResponseDto;
import com.example.ltccheck.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AttendanceService {


    private final StudentRepository studentRepository;
    private final AttendanceTokenRepository tokenRepository;
    private final AttendanceRepository attendanceRepository;
    private final AbsenceRepository absenceRepository;
    private final ScheduleRepository scheduleRepository;


    @Value("${app.checkin.window.before-minutes}")
    private int beforeMinutes;

    @Value("${app.checkin.window.after-minutes}")
    private int afterMinutes;

    private static final int TOKEN_EXPIRY_SECONDS = 60;


    public AttendanceService(StudentRepository studentRepository,
                             AttendanceTokenRepository tokenRepository,
                             AttendanceRepository attendanceRepository,
                             ScheduleRepository scheduleRepository,
                             AbsenceRepository absenceRepository) {
        this.studentRepository = studentRepository;
        this.tokenRepository = tokenRepository;
        this.attendanceRepository = attendanceRepository;
        this.scheduleRepository = scheduleRepository;
        this.absenceRepository = absenceRepository;
    }


    @Transactional
    public TokenResponseDto generateTokenForStudent(String username) {
        Student student = studentRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("İstifadəçi tapılmadı: " + username));


        findActiveScheduleForStudent(student)
                .orElseThrow(() -> new TokenException("Hazırda sizin üçün aktiv dərs saatı yoxdur."));

        String tokenValue = UUID.randomUUID().toString();
        AttendanceToken attendanceToken = new AttendanceToken(tokenValue, student, TOKEN_EXPIRY_SECONDS);
        tokenRepository.save(attendanceToken);
        return new TokenResponseDto(tokenValue, TOKEN_EXPIRY_SECONDS);
    }


    @Transactional
    public CheckInResponseDto processCheckIn(String tokenValue) {
        AttendanceToken token = tokenRepository.findByToken(tokenValue)
                .orElseThrow(() -> new TokenException("Etibarsız QR kod."));
        if (token.isUsed()) {
            throw new TokenException("Bu QR kod artıq istifadə olunub.");
        }
        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new TokenException("QR kodun etibarlılıq müddəti bitib.");
        }

        Student student = token.getStudent();


        Schedule relevantSchedule = findActiveScheduleForStudent(student)
                .orElseThrow(() -> new TokenException("Giriş üçün icazə verilən vaxt pəncərəsi aktiv deyil."));

        token.setUsed(true);
        tokenRepository.save(token);


        Attendance newAttendance = new Attendance(student, relevantSchedule.getStudentGroup().getCourse());
        attendanceRepository.save(newAttendance);

        String message = String.format("Xoş gəldiniz, %s %s!", student.getFirstName(), student.getLastName());
        return new CheckInResponseDto(message);
    }


    private Optional<Schedule> findActiveScheduleForStudent(Student student) {
        if (student.getStudentGroup() == null) {
            return Optional.empty();
        }

        LocalDateTime now = LocalDateTime.now();
        DayOfWeek today = now.getDayOfWeek();
        LocalTime currentTime = now.toLocalTime();

        List<Schedule> todaySchedules = scheduleRepository.findAll().stream()
                .filter(s -> s.getStudentGroup().equals(student.getStudentGroup()) && s.getDayOfWeek() == today)
                .toList();

        for (Schedule schedule : todaySchedules) {
            LocalTime lessonStartTime = schedule.getStartTime();


            LocalTime windowStart = lessonStartTime.minusMinutes(beforeMinutes);
            LocalTime windowEnd = lessonStartTime.plusMinutes(afterMinutes);

            if (!currentTime.isBefore(windowStart) && currentTime.isBefore(windowEnd)) {
                return Optional.of(schedule);
            }
        }

        return Optional.empty();
    }



    public List<AttendanceRecordDto> getAllAttendanceHistory() {
        return attendanceRepository.findAllByOrderByCheckInTimeDesc().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<AttendanceRecordDto> getAttendanceHistoryForStudent(String username) {
        return attendanceRepository.findByStudentUsernameOrderByCheckInTimeDesc(username).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private AttendanceRecordDto mapToDto(Attendance attendance) {
        String fullName = attendance.getStudent().getFirstName() + " " + attendance.getStudent().getLastName();
        return new AttendanceRecordDto(
                fullName,
                attendance.getCheckInTime().toLocalDate(),
                attendance.getCheckInTime().toLocalTime()
        );
    }
    public List<AbsenceRecordDto> getAllAbsenceHistory() {
        return absenceRepository.findAllByOrderByAbsenceDateDesc().stream()
                .map(this::mapAbsenceToDto)
                .collect(Collectors.toList());
    }

    public List<AbsenceRecordDto> getAbsenceHistoryForStudent(String username) {
        return absenceRepository.findByStudentUsernameOrderByAbsenceDateDesc(username).stream()
                .map(this::mapAbsenceToDto)
                .collect(Collectors.toList());
    }

    private AbsenceRecordDto mapAbsenceToDto(Absence absence) {
        String fullName = absence.getStudent().getFirstName() + " " + absence.getStudent().getLastName();
        return new AbsenceRecordDto(
                fullName,
                absence.getAbsenceDate(),
                absence.getSchedule().getDayOfWeek(),
                absence.getSchedule().getStartTime(),
                absence.getSchedule().getStudentGroup().getName()
        );
    }
}