package br.com.castellan.dto.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public record TransactionCreatedEvent(
        @JsonProperty("Name") String name,
        @JsonProperty("Payload") TransactionCreatedPayload payload
) {
}
