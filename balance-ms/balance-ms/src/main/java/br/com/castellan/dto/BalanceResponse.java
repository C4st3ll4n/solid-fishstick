package br.com.castellan.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public record BalanceResponse(
        @JsonProperty("account_id") String accountId,
        Double balance
) {
}
