package com.fintech.app.controller;

import com.fintech.app.common.ApiResponse;
import com.fintech.app.dto.TransferRequest;
import com.fintech.app.model.Transaction;
import com.fintech.app.security.CustomUserDetailsService;
import com.fintech.app.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Money transfer and transaction history APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class TransactionController {

    private final TransactionService transactionService;
    private final CustomUserDetailsService userDetailsService;

    @PostMapping("/transfer")
    @Operation(summary = "Transfer money", description = "Transfer money from authenticated user to another user")
    public ResponseEntity<ApiResponse<Transaction>> transfer(
            @Valid @RequestBody TransferRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long senderId = userDetailsService.getUserByIdentifier(userDetails.getUsername()).getId();
        transactionService.validateActiveUser(senderId);

        return ResponseEntity.ok(transactionService.transferMoney(senderId, request));
    }

    @GetMapping("/transactions")
    @Operation(summary = "Get transaction history", description = "Fetch all transactions for authenticated user")
    public ResponseEntity<ApiResponse<List<Transaction>>> getHistory(
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = userDetailsService.getUserByIdentifier(userDetails.getUsername()).getId();
        return ResponseEntity.ok(transactionService.getTransactionHistory(userId));
    }


    @GetMapping("/transactions/{userId}")
    @Operation(summary = "Get user transaction history", description = "Fetch transactions for a specific user ID")
    public ResponseEntity<ApiResponse<List<Transaction>>> getUserHistory(
            @PathVariable Long userId) {
        return ResponseEntity.ok(transactionService.getTransactionHistory(userId));
    }

    @GetMapping("/balance")
    @Operation(summary = "Get balance", description = "Get current account balance for authenticated user")
    public ResponseEntity<ApiResponse<BigDecimal>> getBalance(
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = userDetailsService.getUserByIdentifier(userDetails.getUsername()).getId();
        return ResponseEntity.ok(transactionService.getBalance(userId));
    }
}
