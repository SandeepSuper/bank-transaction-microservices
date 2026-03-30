package com.bank.accountservice.controller;

import com.bank.accountservice.dto.AccountRequestDto;
import com.bank.accountservice.entity.Account;
import com.bank.accountservice.response.AccountResponse;
import com.bank.accountservice.response.ApiResponse;
import com.bank.accountservice.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<ApiResponse<Account>> createAccount(@Valid @RequestBody AccountRequestDto dto) {
        Account account = accountService.createAccount(dto);
        return new ResponseEntity<>(
                new ApiResponse<>(true, HttpStatus.CREATED.value(), "Account created successfully", account),
                HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AccountResponse>> getAccountById(@PathVariable Long id) {

        AccountResponse account = accountService.getAccountById(id);

        ApiResponse<AccountResponse> response = new ApiResponse<>(
                true,
                HttpStatus.OK.value(),
                "Account fetched successfully",
                account
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Account>>> getAllAccount() {
        return ResponseEntity.ok(new ApiResponse<>(true, HttpStatus.OK.value(), "Accounts fetched successfully",
                accountService.getAllAccount()));
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<ApiResponse<BigDecimal>> checkBalance(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(true, HttpStatus.OK.value(), "Balance fetched successfully",
                accountService.getBalance(id)));
    }

    /**
     * Called by transaction-service via OpenFeign to debit an account.
     */
    @PutMapping("/{id}/debit")
    public ResponseEntity<ApiResponse<Account>> debit(@PathVariable Long id,
            @RequestBody Map<String, BigDecimal> body) {
        BigDecimal amount = body.get("amount");
        return ResponseEntity.ok(
                new ApiResponse<>(true, HttpStatus.OK.value(), "Debit successful", accountService.debit(id, amount)));
    }

    /**
     * Called by transaction-service via OpenFeign to credit an account.
     */
    @PutMapping("/{id}/credit")
    public ResponseEntity<ApiResponse<Account>> credit(@PathVariable Long id,
            @RequestBody Map<String, BigDecimal> body) {
        BigDecimal amount = body.get("amount");
        return ResponseEntity.ok(
                new ApiResponse<>(true, HttpStatus.OK.value(), "Credit successful", accountService.credit(id, amount)));
    }
}
