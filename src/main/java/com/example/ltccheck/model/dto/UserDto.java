package com.example.ltccheck.model.dto;

import com.example.ltccheck.model.Role;
import lombok.Data;
import java.util.Set;

@Data
public class UserDto {
    private String username;
    private String firstName;
    private String lastName;
    private Set<Role> roles;
}