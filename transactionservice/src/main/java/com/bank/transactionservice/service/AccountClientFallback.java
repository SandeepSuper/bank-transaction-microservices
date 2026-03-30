package com.bank.transactionservice.service;

import com.bank.transactionservice.dto.AccountDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class AccountClientFallback implements AccountClient {

    @Override
    public AccountDto getAccountById(Long id) {
        AccountDto fallback = new AccountDto();
        fallback.setId(id);
        fallback.setAccountNumber("N/A");
        fallback.setBalance(BigDecimal.ZERO);
        fallback.setStatus("SERVICE_UNAVAILABLE");
        return fallback;
    }

    @Override
    public AccountDto debit(Long id, Map<String, BigDecimal> body) {
        throw new RuntimeException("Account service is currently unavailable. Unable to process debit.");
    }

    @Override
    public AccountDto credit(Long id, Map<String, BigDecimal> body) {
        throw new RuntimeException("Account service is currently unavailable. Unable to process credit.");
    }
}
