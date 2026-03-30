package com.bank.apigateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class FallbackController {

    @GetMapping("/fallback/auth")
    public Mono<String> authFallback() {
        return Mono.just("Authentication Service is taking too long to respond or is down. Please try again later.");
    }

    @GetMapping("/fallback/account")
    public Mono<String> accountFallback() {
        return Mono.just("Account Service is currently unavailable. Please try again later.");
    }

    @GetMapping("/fallback/transaction")
    public Mono<String> transactionFallback() {
        return Mono.just("Transaction Service is currently unavailable. Please try again later.");
    }
}
