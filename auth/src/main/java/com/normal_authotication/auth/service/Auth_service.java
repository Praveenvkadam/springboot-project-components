package com.normal_authotication.auth.service;

import com.normal_authotication.auth.dto.*;
import java.util.List;

public interface Auth_service {

    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    void forgotPassword(ForgotPasswordRequest request);

    // Employee own profile
    EmployeeResponse getProfile(String email);
    EmployeeResponse updateProfile(String email, UpdateProfileRequest request);

    // Admin only
    List<EmployeeResponse> getAllEmployees();
    EmployeeResponse getEmployeeById(Long id);
    void deleteEmployee(Long id);
}