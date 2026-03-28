package com.fintech.app.service;

import com.fintech.app.common.ApiResponse;
import com.fintech.app.dto.TransferRequest;
import com.fintech.app.model.Transaction;
import jakarta.validation.Valid;


import java.math.BigDecimal;
import java.util.List;

public interface TransactionService {
    void validateActiveUser(Long senderId);

    ApiResponse<Transaction> transferMoney(Long senderId, @Valid TransferRequest request);

     ApiResponse<List<Transaction>> getTransactionHistory(Long userId);

     ApiResponse<BigDecimal> getBalance(Long userId);
}
