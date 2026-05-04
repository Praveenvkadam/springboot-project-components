package com.normal_authotication.auth.controller;

import com.normal_authotication.auth.dto.*;
import com.normal_authotication.auth.service.Auth_service;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for registration, login, profile, and admin operations")
public class AuthController {

    private final Auth_service authService;

    // ─────────────────────────────────────────────
    // PUBLIC — REGISTER
    // ─────────────────────────────────────────────
    @Operation(
            summary = "Register a new user",
            description = "First registered user becomes ADMIN. All subsequent users become EMPLOYEE."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User registered successfully",
                    content = @Content(schema = @Schema(implementation = AuthResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error or email already exists",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    // ─────────────────────────────────────────────
    // PUBLIC — LOGIN
    // ─────────────────────────────────────────────
    @Operation(
            summary = "Login with email and password",
            description = "Returns a JWT token valid for the configured expiration period."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful",
                    content = @Content(schema = @Schema(implementation = AuthResponse.class))),
            @ApiResponse(responseCode = "401", description = "Invalid credentials",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // ─────────────────────────────────────────────
    // PUBLIC — FORGOT PASSWORD
    // ─────────────────────────────────────────────
    @Operation(
            summary = "Forgot password",
            description = "Generates a temporary password and sends it to the registered email."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Temporary password sent"),
            @ApiResponse(responseCode = "404", description = "Email not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ResponseEntity.ok("Temporary password sent to: " + request.email());
    }

    // ─────────────────────────────────────────────
    // AUTHENTICATED — GET OWN PROFILE
    // ─────────────────────────────────────────────
    @Operation(
            summary = "Get own profile",
            description = "Returns the profile of the currently authenticated user.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile fetched successfully",
                    content = @Content(schema = @Schema(implementation = EmployeeResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/profile")
    public ResponseEntity<EmployeeResponse> getProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(authService.getProfile(userDetails.getUsername()));
    }

    // ─────────────────────────────────────────────
    // AUTHENTICATED — UPDATE OWN PROFILE
    // ─────────────────────────────────────────────
    @Operation(
            summary = "Update own profile",
            description = "Updates the username and email of the currently authenticated user.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile updated successfully",
                    content = @Content(schema = @Schema(implementation = EmployeeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error or email already in use"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PutMapping("/profile")
    public ResponseEntity<EmployeeResponse> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(authService.updateProfile(userDetails.getUsername(), request));
    }

    // ─────────────────────────────────────────────
    // ADMIN — GET ALL EMPLOYEES
    // ─────────────────────────────────────────────
    @Operation(
            summary = "[ADMIN] Get all employees",
            description = "Returns a list of all employees. Accessible by ADMIN only.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employees fetched successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied — ADMIN only")
    })
    @GetMapping("/admin/employees")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<EmployeeResponse>> getAllEmployees() {
        return ResponseEntity.ok(authService.getAllEmployees());
    }

    // ─────────────────────────────────────────────
    // ADMIN — GET EMPLOYEE BY ID
    // ─────────────────────────────────────────────
    @Operation(
            summary = "[ADMIN] Get employee by ID",
            description = "Returns a single employee by their ID. Accessible by ADMIN only.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee found"),
            @ApiResponse(responseCode = "403", description = "Access denied — ADMIN only"),
            @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    @GetMapping("/admin/employees/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EmployeeResponse> getEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(authService.getEmployeeById(id));
    }

    // ─────────────────────────────────────────────
    // ADMIN — DELETE EMPLOYEE
    // ─────────────────────────────────────────────
    @Operation(
            summary = "[ADMIN] Delete employee by ID",
            description = "Deletes an employee by their ID. Accessible by ADMIN only.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Employee deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied — ADMIN only"),
            @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    @DeleteMapping("/admin/employees/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        authService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }
}