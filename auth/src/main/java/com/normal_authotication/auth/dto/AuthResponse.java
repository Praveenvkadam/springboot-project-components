package com.normal_authotication.auth.dto;

public record AuthResponse(

        String accessToken,
        String tokenType,
        long expiresIn,
        String userName,
        String email,
        String role

) {

    public AuthResponse(String accessToken, long expiresIn, String userName, String email, String role) {
        this(accessToken, "Bearer", expiresIn, userName, email, role);
    }
}