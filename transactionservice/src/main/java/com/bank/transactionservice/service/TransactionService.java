package com.bank.transactionservice.service;

import com.bank.transactionservice.dto.TransactionRequestDto;

public interface TransactionService {
    void transfer(TransactionRequestDto dto);
}
