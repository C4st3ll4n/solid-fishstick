package br.com.castellan.listener;

import br.com.castellan.dto.event.TransactionCreatedEvent;
import br.com.castellan.service.EventPersistenceService;
import io.micronaut.configuration.kafka.annotation.KafkaListener;
import io.micronaut.configuration.kafka.annotation.Topic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@KafkaListener(groupId = "balance-ms")
public class TransactionCreatedListener {

    private static final Logger LOG = LoggerFactory.getLogger(TransactionCreatedListener.class);

    private final EventPersistenceService eventPersistenceService;

    public TransactionCreatedListener(EventPersistenceService eventPersistenceService) {
        this.eventPersistenceService = eventPersistenceService;
    }

    @Topic("transactions")
    public void receive(TransactionCreatedEvent event) {
        LOG.info("Received TransactionCreated event name={}", event != null ? event.name() : null);
        eventPersistenceService.handleTransactionCreated(event);
    }
}
