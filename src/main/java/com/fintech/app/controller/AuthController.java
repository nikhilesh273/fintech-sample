package com.fintech.app.controller;

import com.fintech.app.common.ApiResponse;
import com.fintech.app.dto.LoginRequest;
import com.fintech.app.dto.RegisterRequest;
import com.fintech.app.dto.UserResponse;
import com.fintech.app.dto.VerifyOtpRequest;
import com.fintech.app.model.User;
import com.fintech.app.security.CustomUserDetailsService;
import com.fintech.app.security.JwtUtil;
import com.fintech.app.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User registration, OTP verification, and login APIs")
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Creates user with PENDING status and sends OTP")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(userService.register(request));
    }

    @PostMapping("/verify-otp")
    @Operation(summary = "Verify OTP", description = "Activates user and creates account with balance 1000")
    public ResponseEntity<ApiResponse<String>> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        return ResponseEntity.ok(userService.verifyOtp(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticate and return JWT token")
    public ResponseEntity<ApiResponse<Map<String, String>>> login(@Valid @RequestBody LoginRequest request) {

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getIdentifier(),
                            request.getPassword()
                    )
            );

            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getIdentifier());
            User user = userDetailsService.getUserByIdentifier(request.getIdentifier());

            String jwt = jwtUtil.generateToken(userDetails.getUsername(), user.getId());

            Map<String, String> response = new HashMap<>();
            response.put("token", jwt);
            response.put("userId", user.getId().toString());
            response.put("email", user.getEmail());

            return ResponseEntity.ok(ApiResponse.success(response, "Login successful", 200));

        } catch (BadCredentialsException | UsernameNotFoundException e) {
            throw e;
        }
    }
}
