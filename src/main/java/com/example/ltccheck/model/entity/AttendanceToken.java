package com.example.ltccheck.model.entity;


import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "attendance_tokens")
@Data
@NoArgsConstructor
public class AttendanceToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    private LocalDateTime expiryDate;

    private boolean isUsed = false;

    public AttendanceToken(String token, Student student, int expiryTimeInSeconds) {
        this.token = token;
        this.student = student;
        this.expiryDate = LocalDateTime.now().plusSeconds(expiryTimeInSeconds);
    }
}
