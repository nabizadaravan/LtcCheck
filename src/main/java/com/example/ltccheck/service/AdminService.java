package com.example.ltccheck.service;

import com.example.ltccheck.model.*;
import com.example.ltccheck.model.dto.*;
import com.example.ltccheck.model.entity.Course;
import com.example.ltccheck.model.entity.Schedule;
import com.example.ltccheck.model.entity.Student;
import com.example.ltccheck.model.entity.StudentGroup;
import com.example.ltccheck.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class AdminService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final StudentGroupRepository studentGroupRepository;
    private final AttendanceRepository attendanceRepository;
    private final AbsenceRepository absenceRepository;
    private final AttendanceTokenRepository attendanceTokenRepository;
    private final CourseRepository courseRepository;
    private final ScheduleRepository scheduleRepository;

    public AdminService(StudentRepository studentRepository, PasswordEncoder passwordEncoder,
                        StudentGroupRepository studentGroupRepository, AttendanceRepository attendanceRepository,
                        AbsenceRepository absenceRepository, AttendanceTokenRepository attendanceTokenRepository,
                        CourseRepository courseRepository, ScheduleRepository scheduleRepository) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.studentGroupRepository = studentGroupRepository;
        this.attendanceRepository = attendanceRepository;
        this.absenceRepository = absenceRepository;
        this.attendanceTokenRepository = attendanceTokenRepository;
        this.courseRepository = courseRepository;
        this.scheduleRepository = scheduleRepository;
    }



    public StudentDetailsDto createStudent(CreateStudentRequestDto requestDto) {
        if (studentRepository.findByUsername(requestDto.getUsername()).isPresent()) {
            throw new IllegalStateException("Bu istifadəçi adı artıq mövcuddur: " + requestDto.getUsername());
        }
        Student student = new Student();
        student.setFirstName(requestDto.getFirstName());
        student.setLastName(requestDto.getLastName());
        student.setUsername(requestDto.getUsername());
        student.setPassword(passwordEncoder.encode(requestDto.getPassword()));
        student.setRoles(Set.of(Role.ROLE_STUDENT));
        Student savedStudent = studentRepository.save(student);
        return mapToStudentDetailsDto(savedStudent);
    }

    @Transactional(readOnly = true)
    public List<StudentDetailsDto> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::mapToStudentDetailsDto)
                .collect(Collectors.toList());
    }

    public StudentDetailsDto assignGroupToStudent(Long studentId, Long groupId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalStateException("Tələbə tapılmadı, ID: " + studentId));

        if (groupId == null) {
            student.setStudentGroup(null);
        } else {
            StudentGroup group = studentGroupRepository.findById(groupId)
                    .orElseThrow(() -> new IllegalStateException("Qrup tapılmadı, ID: " + groupId));
            student.setStudentGroup(group);
        }

        Student updatedStudent = studentRepository.save(student);
        return mapToStudentDetailsDto(updatedStudent);
    }

    public void deleteStudent(Long studentId) {
        attendanceTokenRepository.deleteAll(attendanceTokenRepository.findByStudentId(studentId));
        absenceRepository.deleteAll(absenceRepository.findByStudentId(studentId));
        attendanceRepository.deleteAll(attendanceRepository.findByStudentId(studentId));
        studentRepository.deleteById(studentId);
    }



    public GroupDto createGroup(CreateGroupRequestDto requestDto) {
        Course course = courseRepository.findById(1L)
                .orElseThrow(() -> new IllegalStateException("Əsas kurs (ID: 1) tapılmadı."));
        StudentGroup group = new StudentGroup(requestDto.getName(), course);
        StudentGroup savedGroup = studentGroupRepository.save(group);
        return mapToGroupDto(savedGroup);
    }

    @Transactional(readOnly = true)
    public List<GroupDto> getAllGroups() {
        return studentGroupRepository.findAll().stream()
                .map(this::mapToGroupDto)
                .collect(Collectors.toList());
    }

    public void deleteGroup(Long groupId) {
        if (!studentRepository.findAllByStudentGroupId(groupId).isEmpty()) {
            throw new IllegalStateException("İçində tələbə olan qrupu silmək olmaz. Əvvəlcə tələbələri başqa qrupa keçirin.");
        }
        scheduleRepository.deleteAll(scheduleRepository.findAllByStudentGroupId(groupId));
        studentGroupRepository.deleteById(groupId);
    }



    @Transactional(readOnly = true)
    public List<ScheduleDto> getSchedulesForGroup(Long groupId) {
        return scheduleRepository.findAllByStudentGroupId(groupId).stream()
                .map(this::mapToScheduleDto)
                .collect(Collectors.toList());
    }

    public ScheduleDto createSchedule(CreateOrUpdateScheduleRequestDto requestDto) {
        StudentGroup group = studentGroupRepository.findById(requestDto.getGroupId())
                .orElseThrow(() -> new IllegalStateException("Qrup tapılmadı, ID: " + requestDto.getGroupId()));
        Schedule schedule = new Schedule(group, requestDto.getDayOfWeek(), requestDto.getStartTime());
        Schedule savedSchedule = scheduleRepository.save(schedule);
        return mapToScheduleDto(savedSchedule);
    }

    public ScheduleDto updateSchedule(Long scheduleId, CreateOrUpdateScheduleRequestDto requestDto) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new IllegalStateException("Cədvəl tapılmadı, ID: " + scheduleId));
        schedule.setDayOfWeek(requestDto.getDayOfWeek());
        schedule.setStartTime(requestDto.getStartTime());
        Schedule updatedSchedule = scheduleRepository.save(schedule);
        return mapToScheduleDto(updatedSchedule);
    }

    public void deleteSchedule(Long scheduleId) {
        scheduleRepository.deleteById(scheduleId);
    }


    private StudentDetailsDto mapToStudentDetailsDto(Student student) {
        StudentDetailsDto dto = new StudentDetailsDto();
        dto.setId(student.getId());
        dto.setFirstName(student.getFirstName());
        dto.setLastName(student.getLastName());
        dto.setUsername(student.getUsername());
        if (student.getStudentGroup() != null) {
            dto.setGroupName(student.getStudentGroup().getName());
        } else {
            dto.setGroupName("Təyin edilməyib");
        }
        return dto;
    }

    private GroupDto mapToGroupDto(StudentGroup group) {
        GroupDto dto = new GroupDto();
        dto.setId(group.getId());
        dto.setName(group.getName());
        return dto;
    }

    private ScheduleDto mapToScheduleDto(Schedule schedule) {
        ScheduleDto dto = new ScheduleDto();
        dto.setId(schedule.getId());
        dto.setDayOfWeek(schedule.getDayOfWeek());
        dto.setStartTime(schedule.getStartTime());
        return dto;
    }
}