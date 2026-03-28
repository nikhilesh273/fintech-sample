package com.fintech.app.service;

import com.fintech.app.common.ApiResponse;
import com.fintech.app.dto.RegisterRequest;
import com.fintech.app.dto.UserResponse;
import com.fintech.app.dto.VerifyOtpRequest;
import com.fintech.app.model.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

public interface UserService {

    ApiResponse<UserResponse> register(RegisterRequest request);

    ApiResponse<String> verifyOtp(@Valid VerifyOtpRequest request);

    User findByIdentifier(@NotBlank(message = "Email or mobile is required") String identifier);

    void validateCredentials(User user, @NotBlank(message = "Password is required") String password);
}
