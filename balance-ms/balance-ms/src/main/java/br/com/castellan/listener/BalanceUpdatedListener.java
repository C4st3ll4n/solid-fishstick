package br.com.castellan.listener;

import br.com.castellan.dto.event.BalanceUpdatedEvent;
import br.com.castellan.service.EventPersistenceService;
import io.micronaut.configuration.kafka.annotation.KafkaListener;
import io.micronaut.configuration.kafka.annotation.Topic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@KafkaListener(groupId = "balance-ms")
public class BalanceUpdatedListener {

    private static final Logger LOG = LoggerFactory.getLogger(BalanceUpdatedListener.class);

    private final EventPersistenceService eventPersistenceService;

    public BalanceUpdatedListener(EventPersistenceService eventPersistenceService) {
        this.eventPersistenceService = eventPersistenceService;
    }

    @Topic("balances")
    public void receive(BalanceUpdatedEvent event) {
        LOG.info("Received BalanceUpdated event name={}", event != null ? event.name() : null);
        eventPersistenceService.handleBalanceUpdated(event);
    }
}
