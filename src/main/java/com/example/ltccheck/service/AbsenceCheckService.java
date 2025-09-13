package com.example.ltccheck.service;

import com.example.ltccheck.model.entity.Absence;
import com.example.ltccheck.model.entity.Schedule;
import com.example.ltccheck.model.entity.Student;
import com.example.ltccheck.repository.AbsenceRepository;
import com.example.ltccheck.repository.AttendanceRepository;
import com.example.ltccheck.repository.ScheduleRepository;
import com.example.ltccheck.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AbsenceCheckService {

    private final ScheduleRepository scheduleRepository;
    private final StudentRepository studentRepository;
    private final AttendanceRepository attendanceRepository;
    private final AbsenceRepository absenceRepository;

    @Value("${app.checkin.window.after-minutes}")
    private int afterMinutes;

    public AbsenceCheckService(ScheduleRepository scheduleRepository, StudentRepository studentRepository,
                               AttendanceRepository attendanceRepository, AbsenceRepository absenceRepository) {
        this.scheduleRepository = scheduleRepository;
        this.studentRepository = studentRepository;
        this.attendanceRepository = attendanceRepository;
        this.absenceRepository = absenceRepository;
    }

    @Scheduled(cron = "${app.absence.check.cron}")
    @Transactional
    public void markAbsencesForFinishedLessons() {
        LocalDate today = LocalDate.now();
        DayOfWeek todayOfWeek = today.getDayOfWeek();
        LocalTime now = LocalTime.now();

        System.out.printf("[%s] Avtomatik qayıb yoxlaması başladı...\n", now);

        List<Schedule> todaySchedules = scheduleRepository.findAll().stream()
                .filter(s -> s.getDayOfWeek() == todayOfWeek)
                .toList();

        for (Schedule schedule : todaySchedules) {
            LocalTime lessonStartTime = schedule.getStartTime();
            LocalTime checkInDeadline = lessonStartTime.plusMinutes(afterMinutes);

            if (now.isAfter(checkInDeadline)) {


                List<Student> studentsInGroup = studentRepository.findAllByStudentGroupId(schedule.getStudentGroup().getId());

                for (Student student : studentsInGroup) {
                    boolean alreadyMarkedAbsent = absenceRepository.existsByStudentAndAbsenceDate(student, today);
                    if (alreadyMarkedAbsent) {
                        continue;
                    }

                    boolean hasAttended = attendanceRepository.existsByStudentIdAndDate(student.getId(), today);

                    if (!hasAttended) {
                        Absence newAbsence = new Absence(student, today, schedule);
                        absenceRepository.save(newAbsence);
                        System.out.printf("QAYIB YAZILDI: Tələbə %s %s, Tarix: %s\n",
                                student.getFirstName(), student.getLastName(), today);
                    }
                }
            }
        }
        System.out.println("Avtomatik qayıb yoxlaması bitdi.");
    }
}