package com.fintech.app.service.impl;

import com.fintech.app.common.ApiResponse;
import com.fintech.app.dto.TransferRequest;
import com.fintech.app.exception.ApiException;
import com.fintech.app.model.Account;
import com.fintech.app.model.Transaction;
import com.fintech.app.model.User;
import com.fintech.app.repository.AccountRepository;
import com.fintech.app.repository.TransactionRepository;
import com.fintech.app.repository.UserRepository;
import com.fintech.app.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;


@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;


    @Transactional
    public ApiResponse<Transaction> transferMoney(Long senderId, TransferRequest request) {

        if (senderId.equals(request.getReceiverId())) {
            throw new ApiException("Cannot transfer money to yourself", HttpStatus.BAD_REQUEST);
        }

        Account senderAccount = accountRepository.findByUserId(senderId)
                .orElseThrow(() -> new ApiException("Sender account not found", HttpStatus.NOT_FOUND));

        Account receiverAccount = accountRepository.findByUserId(request.getReceiverId())
                .orElseThrow(() -> new ApiException("Receiver account not found", HttpStatus.NOT_FOUND));

        if (senderAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new ApiException("Insufficient balance", HttpStatus.BAD_REQUEST);
        }

        if (request.getAmount().compareTo(BigDecimal.valueOf(0.01)) < 0) {
            throw new ApiException("Minimum transfer amount is 0.01", HttpStatus.BAD_REQUEST);
        }

        senderAccount.setBalance(senderAccount.getBalance().subtract(request.getAmount()));
        receiverAccount.setBalance(receiverAccount.getBalance().add(request.getAmount()));


        accountRepository.save(senderAccount);
        accountRepository.save(receiverAccount);

        Transaction transaction = new Transaction();
        transaction.setSenderId(senderId);
        transaction.setReceiverId(request.getReceiverId());
        transaction.setAmount(request.getAmount());
        transaction.setStatus("SUCCESS");
        transaction.setReceiverName(receiverAccount.getUser().getName());
        transaction.setSenderName(senderAccount.getUser().getName());
        transaction.setTimestamp(java.time.LocalDateTime.now());

        Transaction savedTransaction = transactionRepository.save(transaction);

        return ApiResponse.success(savedTransaction, "Money transferred successfully", HttpStatus.OK.value());
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<Transaction>> getTransactionHistory(Long userId) {

        List<Transaction> transactions = transactionRepository.findBySenderIdOrReceiverId(userId, userId);

        transactions.sort((t1, t2) -> t2.getTimestamp().compareTo(t1.getTimestamp()));

        return ApiResponse.success(transactions, "Transaction history retrieved", HttpStatus.OK.value());
    }

    @Transactional(readOnly = true)
    public ApiResponse<BigDecimal> getBalance(Long userId) {

        Account account = accountRepository.findByUserId(userId)
                .orElseThrow(() -> new ApiException("Account not found", HttpStatus.NOT_FOUND));

        return ApiResponse.success(account.getBalance(), "Balance retrieved", HttpStatus.OK.value());
    }

    public void validateActiveUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        if (user.getStatus() != com.fintech.app.model.enums.UserStatus.ACTIVE) {
            throw new ApiException("User account not active", HttpStatus.FORBIDDEN);
        }

    }

}
