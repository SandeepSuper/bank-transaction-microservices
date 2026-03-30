package com.bank.accountservice.consumer;

import com.bank.accountservice.event.SagaEvent;
import com.bank.accountservice.service.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import static com.bank.accountservice.config.KafkaTopicConfig.SAGA_TOPIC;

@Component
@RequiredArgsConstructor
@Slf4j
public class AccountSagaConsumer {

    private final AccountService accountService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = SAGA_TOPIC, groupId = "account-group")
    public void handleSagaEvent(SagaEvent event) {
        log.info("Processing event {}: {}", event.getTransactionRef(), event.getEventType());

        switch (event.getEventType()) {
            case TRANSACTION_STARTED:
                handleTransactionStarted(event);
                break;
            case ACCOUNT_DEBITED:
                handleAccountDebited(event);
                break;
            case ACCOUNT_CREDIT_FAILED:
                handleAccountCreditFailed(event);
                break;
            default:
                // Ignore other events
                break;
        }
    }

    private void handleTransactionStarted(SagaEvent event) {
        try {
            log.info("Saga [Step 1]: Debiting Account {} for Ref: {}", event.getFromAccountId(), event.getTransactionRef());
            accountService.debit(event.getFromAccountId(), event.getAmount());
            
            event.setEventType(SagaEvent.EventType.ACCOUNT_DEBITED);
            kafkaTemplate.send(SAGA_TOPIC, event.getTransactionRef(), event);
        } catch (Exception e) {
            log.error("Saga [Step 1 Fail]: Debit failed for Ref: {}. Reason: {}", event.getTransactionRef(), e.getMessage());
            event.setEventType(SagaEvent.EventType.TRANSACTION_FAILED);
            event.setErrorMessage(e.getMessage());
            kafkaTemplate.send(SAGA_TOPIC, event.getTransactionRef(), event);
        }
    }

    private void handleAccountDebited(SagaEvent event) {
        try {
            log.info("Saga [Step 2]: Crediting Account {} for Ref: {}", event.getToAccountId(), event.getTransactionRef());
            accountService.credit(event.getToAccountId(), event.getAmount());
            
            event.setEventType(SagaEvent.EventType.ACCOUNT_CREDITED);
            kafkaTemplate.send(SAGA_TOPIC, event.getTransactionRef(), event);
        } catch (Exception e) {
            log.error("Saga [Step 2 Fail]: Credit failed for Ref: {}. Triggering Compensation.", event.getTransactionRef());
            event.setEventType(SagaEvent.EventType.ACCOUNT_CREDIT_FAILED);
            event.setErrorMessage(e.getMessage());
            kafkaTemplate.send(SAGA_TOPIC, event.getTransactionRef(), event);
        }
    }

    private void handleAccountCreditFailed(SagaEvent event) {
        try {
            log.info("Saga [Compensation]: Refunding Account {} for Ref: {}", event.getFromAccountId(), event.getTransactionRef());
            accountService.credit(event.getFromAccountId(), event.getAmount());
            
            event.setEventType(SagaEvent.EventType.TRANSACTION_FAILED);
            kafkaTemplate.send(SAGA_TOPIC, event.getTransactionRef(), event);
        } catch (Exception e) {
            log.error("Saga [CRITICAL]: Compensation failed for Ref: {}!", event.getTransactionRef());
            // In a real system, this would go to a DLQ or human intervention
        }
    }
}
