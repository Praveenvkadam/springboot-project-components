package com.normal_authotication.auth.service_imp;

import com.normal_authotication.auth.config.JwtUtils;
import com.normal_authotication.auth.dto.*;
import com.normal_authotication.auth.entity.Employee;
import com.normal_authotication.auth.entity.Role;
import com.normal_authotication.auth.repo.Reposetry;
import com.normal_authotication.auth.service.Auth_service;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class Auth_service_imp implements Auth_service {

    private final Reposetry reposetry;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    // ─────────────────────────────────────────────
    // REGISTER — first user = ADMIN, rest = EMPLOYEE
    // ─────────────────────────────────────────────
    @Override
    public AuthResponse register(RegisterRequest request) {

        if (reposetry.existsByEmail(request.email())) {
            throw new RuntimeException("Email is already registered: " + request.email());
        }

        Role assignedRole = reposetry.count() == 0 ? Role.ADMIN : Role.EMPLOYEE;

        Employee employee = new Employee();
        employee.setUserName(request.userName());
        employee.setEmail(request.email());
        employee.setPassword(passwordEncoder.encode(request.password()));
        employee.setRole(assignedRole);

        reposetry.save(employee);

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.email());
        String token = jwtUtils.generateToken(userDetails);

        return new AuthResponse(
                token,
                jwtUtils.getExpirationTime(),
                employee.getUserName(),
                employee.getEmail(),
                employee.getRole().name()
        );
    }

    // ─────────────────────────────────────────────
    // LOGIN
    // ─────────────────────────────────────────────
    @Override
    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        Employee employee = reposetry.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("User not found: " + request.email()));

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.email());
        String token = jwtUtils.generateToken(userDetails);

        return new AuthResponse(
                token,
                jwtUtils.getExpirationTime(),
                employee.getUserName(),
                employee.getEmail(),
                employee.getRole().name()
        );
    }

    // ─────────────────────────────────────────────
    // FORGOT PASSWORD — generates temp password
    // ─────────────────────────────────────────────
    @Override
    public void forgotPassword(ForgotPasswordRequest request) {

        // 1. Find employee by email
        Employee employee = reposetry.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("No account found with email: " + request.email()));

        // 2. Update with new hashed password directly
        employee.setPassword(passwordEncoder.encode(request.newPassword()));
        reposetry.save(employee);
    }

    // ─────────────────────────────────────────────
    // GET OWN PROFILE
    // ─────────────────────────────────────────────
    @Override
    public EmployeeResponse getProfile(String email) {
        Employee employee = reposetry.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
        return toResponse(employee);
    }

    // ─────────────────────────────────────────────
    // UPDATE OWN PROFILE
    // ─────────────────────────────────────────────
    @Override
    public EmployeeResponse updateProfile(String email, UpdateProfileRequest request) {
        Employee employee = reposetry.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));

        if (!email.equals(request.email()) && reposetry.existsByEmail(request.email())) {
            throw new RuntimeException("Email already in use: " + request.email());
        }

        employee.setUserName(request.userName());
        employee.setEmail(request.email());
        reposetry.save(employee);

        return toResponse(employee);
    }

    // ─────────────────────────────────────────────
    // ADMIN — get all employees
    // ─────────────────────────────────────────────
    @Override
    public List<EmployeeResponse> getAllEmployees() {
        return reposetry.findByRole(Role.EMPLOYEE)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ─────────────────────────────────────────────
    // ADMIN — get employee by ID
    // ─────────────────────────────────────────────
    @Override
    public EmployeeResponse getEmployeeById(Long id) {
        Employee employee = reposetry.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
        return toResponse(employee);
    }

    // ─────────────────────────────────────────────
    // ADMIN — delete employee
    // ─────────────────────────────────────────────
    @Override
    public void deleteEmployee(Long id) {
        if (!reposetry.existsById(id)) {
            throw new RuntimeException("Employee not found with id: " + id);
        }
        reposetry.deleteById(id);
    }

    // ─────────────────────────────────────────────
    // HELPER
    // ─────────────────────────────────────────────
    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getUserName(),
                employee.getEmail(),
                employee.getRole().name(),
                employee.getCreatedAt(),
                employee.getUpdatedAt()
        );
    }
}