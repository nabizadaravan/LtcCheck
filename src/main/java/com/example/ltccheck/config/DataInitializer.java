package com.example.ltccheck.config;

import com.example.ltccheck.model.entity.Course;
import com.example.ltccheck.model.Role;
import com.example.ltccheck.model.entity.Schedule;
import com.example.ltccheck.model.entity.Student;
import com.example.ltccheck.model.entity.StudentGroup;
import com.example.ltccheck.repository.CourseRepository;
import com.example.ltccheck.repository.ScheduleRepository;
import com.example.ltccheck.repository.StudentGroupRepository;
import com.example.ltccheck.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;


public class DataInitializer implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;
    private final StudentGroupRepository studentGroupRepository;
    private final ScheduleRepository scheduleRepository;

    public DataInitializer(StudentRepository studentRepository, CourseRepository courseRepository,
                           PasswordEncoder passwordEncoder, StudentGroupRepository studentGroupRepository,
                           ScheduleRepository scheduleRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.passwordEncoder = passwordEncoder;
        this.studentGroupRepository = studentGroupRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (studentRepository.count() == 0) {
            System.out.println("Verilənlər bazası boşdur. Başlanğıc test məlumatları yaradılır...");


            Course mainCourse = new Course("LTC Lab Main Course");
            courseRepository.save(mainCourse);

            StudentGroup groupA = new StudentGroup("Frontend Cümə", mainCourse);
            studentGroupRepository.save(groupA);

            StudentGroup groupB = new StudentGroup("Backend Şənbə", mainCourse);
            studentGroupRepository.save(groupB);

            Schedule scheduleA = new Schedule(groupA, DayOfWeek.WEDNESDAY, LocalTime.of(10, 0));
            scheduleRepository.save(scheduleA);

            Schedule scheduleB = new Schedule(groupB, DayOfWeek.SATURDAY, LocalTime.of(15, 0));
            scheduleRepository.save(scheduleB);


            Student admin = new Student("Admin", "User", "admin", passwordEncoder.encode("admin123"), Set.of(Role.ROLE_ADMIN, Role.ROLE_STUDENT));
            studentRepository.save(admin);

            Student student1 = new Student("Ali", "Valiyev", "ali", passwordEncoder.encode("ali123"), Set.of(Role.ROLE_STUDENT));
            student1.setStudentGroup(groupA);
            studentRepository.save(student1);

            Student student2 = new Student("Nigar", "Mammadova", "nigar", passwordEncoder.encode("nigar123"), Set.of(Role.ROLE_STUDENT));
            student2.setStudentGroup(groupB);
            studentRepository.save(student2);

            System.out.println("Başlanğıc məlumatlar uğurla yaradıldı!");
        }
    }
}