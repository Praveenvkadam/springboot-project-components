package com.normal_authotication.auth.dto;

import java.time.LocalDateTime;

public record EmployeeResponse(

        Long id,
        String userName,
        String email,
        String role,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {}