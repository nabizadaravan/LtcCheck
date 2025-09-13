package com.example.ltccheck.model.dto;

import lombok.Data;

@Data
public class CreateStudentRequestDto {
    private String firstName;
    private String lastName;
    private String username;
    private String password;
}