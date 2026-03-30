package com.bank.accountservice.service.impl;

import com.bank.accountservice.dto.AccountRequestDto;
import com.bank.accountservice.dto.UserDto;
import com.bank.accountservice.entity.Account;
import com.bank.accountservice.enums.AccountStatus;
import com.bank.accountservice.exception.ResourceNotFoundException;
import com.bank.accountservice.repository.AccountRepository;
import com.bank.accountservice.response.AccountResponse;
import com.bank.accountservice.service.AccountService;
import com.bank.accountservice.service.UserClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final UserClient userClient;

    @Transactional
    @Override
    public Account createAccount(AccountRequestDto dto) {

        BigDecimal balance = dto.getBalance() != null
                ? dto.getBalance()
                : BigDecimal.ZERO;

        UserDto user = userClient.getUserById(dto.getUserId());

        if (user == null) {
            throw new ResourceNotFoundException(
                    "User not found with id: " + dto.getUserId());
        }

        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .userId(user.getId())
                .balance(balance)
                .status(AccountStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

        return accountRepository.save(account);
    }

   /* @Override
    public Account getAccountById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
    }*/

    public AccountResponse getAccountById(Long id) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found with id: " + id));

        UserDto user = userClient.getUserById(account.getUserId());

        return AccountResponse.builder()
                .accountId(account.getId())
                .accountNumber(account.getAccountNumber())
                .balance(account.getBalance())
                .status(account.getStatus())
                .user(user)
                .build();
    }

    @Override
    public List<Account> getAllAccount() {
        return accountRepository.findAll();
    }

    @Override
    public BigDecimal getBalance(Long id) {
        return accountRepository.findBalanceByAccountId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
    }

    @Override
    @Transactional
    public Account debit(Long id, BigDecimal amount) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance for account: " + id);
        }
        account.setBalance(account.getBalance().subtract(amount));
        return accountRepository.save(account);
    }

    @Override
    @Transactional
    public Account credit(Long id, BigDecimal amount) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
        account.setBalance(account.getBalance().add(amount));
        return accountRepository.save(account);
    }

    private String generateAccountNumber() {
        return "ACC" + System.currentTimeMillis();
    }
}
