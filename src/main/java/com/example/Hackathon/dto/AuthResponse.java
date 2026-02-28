package com.example.Hackathon.dto;


import com.example.Hackathon.entity.UserRole;

import lombok.Data;

@Data
public class AuthResponse {
    private String token;
    private String username;
    private UserRole role;
    private String fullName;
    private Long userId;
}