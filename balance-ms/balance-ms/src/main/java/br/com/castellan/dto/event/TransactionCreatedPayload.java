package br.com.castellan.dto.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public record TransactionCreatedPayload(
        @JsonProperty("id") String id,
        @JsonProperty("account_id_from") String accountIdFrom,
        @JsonProperty("account_id_to") String accountIdTo,
        @JsonProperty("amount") Double amount
) {
}
