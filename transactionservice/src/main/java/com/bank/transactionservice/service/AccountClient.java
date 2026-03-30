package com.bank.transactionservice.service;

import com.bank.transactionservice.config.FeignConfig;
import com.bank.transactionservice.dto.AccountDto;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;

//@FeignClient(name = "account-service", url = "${account.service.url}")
//@FeignClient(name = "account-service", url = "http://localhost:8091")
//@FeignClient(name = "ACCOUNT-SERVICE")
@FeignClient(
        name = "ACCOUNT-SERVICE",
        configuration = FeignConfig.class,
        fallback = AccountClientFallback.class
)
public interface AccountClient {

    @GetMapping("/api/accounts/{id}")
    AccountDto getAccountById(@PathVariable("id") Long id);

    @PutMapping("/api/accounts/{id}/debit")
    AccountDto debit(@PathVariable("id") Long id, @RequestBody Map<String, BigDecimal> body);

    @PutMapping("/api/accounts/{id}/credit")
    AccountDto credit(@PathVariable("id") Long id, @RequestBody Map<String, BigDecimal> body);
}
