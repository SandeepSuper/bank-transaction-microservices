package com.bank.accountservice.service;

import com.bank.accountservice.dto.AccountRequestDto;
import com.bank.accountservice.entity.Account;
import com.bank.accountservice.response.AccountResponse;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {
    Account createAccount(AccountRequestDto accountRequestDto);

    AccountResponse getAccountById(Long id);

    List<Account> getAllAccount();

    BigDecimal getBalance(Long id);

    Account debit(Long id, BigDecimal amount);

    Account credit(Long id, BigDecimal amount);
}
