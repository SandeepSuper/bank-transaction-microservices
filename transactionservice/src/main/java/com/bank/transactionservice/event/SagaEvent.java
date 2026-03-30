package com.bank.transactionservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SagaEvent {
    private String transactionRef;
    private Long fromAccountId;
    private Long toAccountId;
    private BigDecimal amount;
    private EventType eventType;
    private String errorMessage;

    public enum EventType {
        TRANSACTION_STARTED,
        ACCOUNT_DEBITED,
        ACCOUNT_CREDITED,
        TRANSACTION_FAILED,
        ACCOUNT_CREDIT_FAILED
    }
}
