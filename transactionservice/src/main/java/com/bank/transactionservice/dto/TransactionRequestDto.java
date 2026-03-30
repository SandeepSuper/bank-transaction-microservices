package com.bank.transactionservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransactionRequestDto {

    @NotNull(message = "fromId is required")
    private Long fromId;

    @NotNull(message = "toId is required")
    private Long toId;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive and greater than 0")
    private BigDecimal amount;
}
