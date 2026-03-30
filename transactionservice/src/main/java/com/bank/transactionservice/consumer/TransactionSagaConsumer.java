package com.bank.transactionservice.consumer;

import com.bank.transactionservice.entity.Transaction;
import com.bank.transactionservice.event.SagaEvent;
import com.bank.transactionservice.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import static com.bank.transactionservice.config.KafkaTopicConfig.SAGA_TOPIC;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionSagaConsumer {

    private final TransactionRepository transactionRepository;

    @KafkaListener(topics = SAGA_TOPIC, groupId = "transaction-group")
    public void consume(SagaEvent event) {
        log.info("Received event for Transaction {}: {}", event.getTransactionRef(), event.getEventType());

        transactionRepository.findByTransactionRef(event.getTransactionRef())
                .ifPresentOrElse(txn -> {
                    if (event.getEventType() == SagaEvent.EventType.ACCOUNT_CREDITED) {
                        txn.setStatus(Transaction.TransactionStatus.SUCCESS);
                        transactionRepository.save(txn);
                        log.info("Transaction {} marked as SUCCESS.", event.getTransactionRef());
                    } else if (event.getEventType() == SagaEvent.EventType.TRANSACTION_FAILED) {
                        txn.setStatus(Transaction.TransactionStatus.FAILED);
                        transactionRepository.save(txn);
                        log.error("Transaction {} marked as FAILED. Reason: {}", event.getTransactionRef(), event.getErrorMessage());
                    }
                }, () -> log.error("Transaction Ref {} not found!", event.getTransactionRef()));
    }
}
