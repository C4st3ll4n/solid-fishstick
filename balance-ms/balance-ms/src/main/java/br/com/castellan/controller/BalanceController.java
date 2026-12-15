package br.com.castellan.controller;

import br.com.castellan.dto.BalanceResponse;
import br.com.castellan.service.BalanceService;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.PathVariable;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Controller("/balances")
@Tag(name = "Balances")
public class BalanceController {

    private final BalanceService balanceService;

    public BalanceController(BalanceService balanceService) {
        this.balanceService = balanceService;
    }

    @Get("/{account_id}")
    @Operation(summary = "Consulta o saldo atual de uma conta")
    @ApiResponse(
            responseCode = "200",
            description = "Saldo encontrado",
            content = @Content(schema = @Schema(implementation = BalanceResponse.class))
    )
    @ApiResponse(responseCode = "404", description = "Conta não encontrada")
    public BalanceResponse getBalance(
            @Parameter(name = "account_id", description = "Identificador da conta", required = true)
            @PathVariable("account_id") String accountId
    ) {
        return balanceService.getBalance(accountId);
    }
}
