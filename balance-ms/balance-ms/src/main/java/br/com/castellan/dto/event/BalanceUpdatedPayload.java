package br.com.castellan.dto.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public record BalanceUpdatedPayload(
        @JsonProperty("account_id_from") String accountIdFrom,
        @JsonProperty("account_id_to") String accountIdTo,
        @JsonProperty("balance_account_id_from") Double balanceAccountIdFrom,
        @JsonProperty("balance_account_id_to") Double balanceAccountIdTo
) {
}
