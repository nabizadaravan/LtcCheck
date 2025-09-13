package com.example.ltccheck.model.dto;

import lombok.Data;

@Data
public class StudentDetailsDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String username;
    private String groupName;
}