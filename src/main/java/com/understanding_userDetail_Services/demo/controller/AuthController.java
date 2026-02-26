package com.understanding_userDetail_Services.demo.controller;

import com.understanding_userDetail_Services.demo.dto.EmployeeLoginDTO;
import com.understanding_userDetail_Services.demo.dto.EmployeeRegisterDTO;
import com.understanding_userDetail_Services.demo.dto.EmployeeResponseDTO;
import com.understanding_userDetail_Services.demo.services.EmployeeServices;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final EmployeeServices employeeServices;
    private final AuthenticationManager authenticationManager;

    // 1️⃣ REGISTER ENDPOINT - Sign Up
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Validated @RequestBody EmployeeRegisterDTO registerDTO) {
        try {
            EmployeeResponseDTO registeredEmployee = employeeServices.registerEmployee(registerDTO);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Employee registered successfully!");
            response.put("data", registeredEmployee);

            return new ResponseEntity<>(response, HttpStatus.CREATED);

        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    // 2️⃣ LOGIN ENDPOINT - Sign In (Custom JSON)
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody EmployeeLoginDTO loginDTO) {
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginDTO.getEmail(),
                            loginDTO.getPassword()
                    )
            );

            // Set authentication in security context
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Get user details
            EmployeeResponseDTO userDetails = employeeServices.getEmployeeByEmail(loginDTO.getEmail());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Login successful!");
            response.put("data", userDetails);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Invalid email or password");

            return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
        }
    }

    // 3️⃣ GET CURRENT USER PROFILE
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getCurrentUser(Authentication authentication) {
        try {
            String email = authentication.getName();
            EmployeeResponseDTO userDetails = employeeServices.getEmployeeByEmail(email);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", userDetails);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "User not found");

            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
    }

    // 4️⃣ LOGOUT ENDPOINT
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout() {
        SecurityContextHolder.clearContext();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Logout successful!");

        return ResponseEntity.ok(response);
    }
}