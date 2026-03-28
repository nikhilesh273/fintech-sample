package com.fintech.app.service.impl;

import com.fintech.app.common.ApiResponse;
import com.fintech.app.dto.RegisterRequest;
import com.fintech.app.dto.UserResponse;
import com.fintech.app.dto.VerifyOtpRequest;
import com.fintech.app.exception.ApiException;
import com.fintech.app.model.Account;
import com.fintech.app.model.Otp;
import com.fintech.app.model.User;
import com.fintech.app.model.enums.UserStatus;
import com.fintech.app.repository.AccountRepository;
import com.fintech.app.repository.OtpRepository;
import com.fintech.app.repository.UserRepository;
import com.fintech.app.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final OtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public ApiResponse<UserResponse> register(RegisterRequest request) {
        log.info("password"+request.getPassword());

        if (userRepository.existsByEmailOrMobile(request.getEmail(), request.getMobile())) {
            throw new ApiException("Email or Mobile already registered", HttpStatus.CONFLICT);
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail().toLowerCase().trim());
        user.setMobile(request.getMobile().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setStatus(UserStatus.PENDING);

        User savedUser = userRepository.save(user);

        generateAndSaveOtp(user.getMobile());

        UserResponse response = UserResponse.fromUser(savedUser);
        return ApiResponse.success(response, "User registered successfully. OTP sent to mobile.", HttpStatus.CREATED.value());
    }

    private void generateAndSaveOtp(String mobile) {

        otpRepository.deleteByMobile(mobile);

        String otp = String.valueOf(100000 + new Random().nextInt(900000));

        Otp otpEntity = new Otp();
        otpEntity.setMobile(mobile);
        otpEntity.setOtp(otp);
        otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(5));
        otpEntity.setVerified(false);

        otpRepository.save(otpEntity);

        System.out.println("========================================");
        System.out.println("OTP for " + mobile + ": " + otp);
        System.out.println("Expires at: " + otpEntity.getExpiryTime());
        System.out.println("========================================");
    }

    @Transactional
    public ApiResponse<String> verifyOtp(VerifyOtpRequest request) {

        Optional<Otp> otpOptional = otpRepository.findTopByMobileOrderByCreatedAtDesc(request.getMobile());

        if (otpOptional.isEmpty()) {
            throw new ApiException("No OTP found for this mobile", HttpStatus.NOT_FOUND);
        }

        Otp otp = otpOptional.get();

        if (otp.isVerified()) {
            throw new ApiException("OTP already used", HttpStatus.BAD_REQUEST);
        }

        if (LocalDateTime.now().isAfter(otp.getExpiryTime())) {
            throw new ApiException("OTP expired. Please request a new one.", HttpStatus.BAD_REQUEST);
        }

        if (!otp.getOtp().equals(request.getOtp())) {
            throw new ApiException("Invalid OTP", HttpStatus.BAD_REQUEST);
        }

        otp.setVerified(true);
        otpRepository.save(otp);

        User user = userRepository.findByMobile(request.getMobile())
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);

        createAccountForUser(user);

        return ApiResponse.success(null,"User activated successfully. Account created with balance 1000.", HttpStatus.OK.value());
    }

    private void createAccountForUser(User user) {
        Account account = new Account();
        account.setUser(user);
        account.setBalance(java.math.BigDecimal.valueOf(1000));
        accountRepository.save(account);
    }

    public User findByIdentifier(String identifier) {
        return userRepository.findByEmailOrMobile(identifier, identifier)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
    }

    public void validateCredentials(User user, String password) {
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ApiException("Invalid credentials", HttpStatus.UNAUTHORIZED);
        }

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ApiException("User not activated. Please verify OTP first.", HttpStatus.FORBIDDEN);
        }
    }

}
