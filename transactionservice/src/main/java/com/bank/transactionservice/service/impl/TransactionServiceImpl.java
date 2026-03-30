package com.bank.transactionservice.service.impl;

import com.bank.transactionservice.dto.TransactionRequestDto;
import com.bank.transactionservice.entity.Transaction;
import com.bank.transactionservice.event.SagaEvent;
import com.bank.transactionservice.repository.TransactionRepository;
import com.bank.transactionservice.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static com.bank.transactionservice.config.KafkaTopicConfig.SAGA_TOPIC;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    @Override
    public void transfer(TransactionRequestDto dto) {
        String transactionRef = UUID.randomUUID().toString();

        // 1. Save Transaction as PENDING
        Transaction txn = Transaction.builder()
                .transactionRef(transactionRef)
                .fromAccountId(dto.getFromId())
                .toAccountId(dto.getToId())
                .amount(dto.getAmount())
                .status(Transaction.TransactionStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        transactionRepository.save(txn);
        log.info("Transaction initiated with Ref: {} and Status: PENDING", transactionRef);

        // 2. Publish Saga Started Event
        SagaEvent event = SagaEvent.builder()
                .transactionRef(transactionRef)
                .fromAccountId(dto.getFromId())
                .toAccountId(dto.getToId())
                .amount(dto.getAmount())
                .eventType(SagaEvent.EventType.TRANSACTION_STARTED)
                .build();

        kafkaTemplate.send(SAGA_TOPIC, transactionRef, event);
        log.info("Published TRANSACTION_STARTED event for Ref: {}", transactionRef);
    }
}
