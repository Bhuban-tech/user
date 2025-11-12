package com.example.demo.DTO;

import com.example.demo.Model.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserResponseDto {
    private String id;
    private String name;
    private String email;
    private String phoneNumber;
    private String profile;
    private Role role;
    private String courseId;
}
