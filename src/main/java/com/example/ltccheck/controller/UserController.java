package com.example.ltccheck.controller;

import com.example.ltccheck.model.entity.Student;
import com.example.ltccheck.model.dto.UserDto;
import com.example.ltccheck.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final StudentRepository studentRepository;

    public UserController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        Student student = studentRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("İstifadəçi tapılmadı: " + username));

        UserDto userDto = new UserDto();
        userDto.setUsername(student.getUsername());
        userDto.setFirstName(student.getFirstName());
        userDto.setLastName(student.getLastName());
        userDto.setRoles(student.getRoles());

        return ResponseEntity.ok(userDto);
    }
}