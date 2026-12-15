package br.com.castellan.service;

import br.com.castellan.dto.BalanceResponse;
import br.com.castellan.entity.Account;
import br.com.castellan.exception.AccountNotFoundException;
import br.com.castellan.repository.AccountRepository;
import jakarta.inject.Singleton;

@Singleton
public class BalanceService {

    private final AccountRepository accountRepository;

    public BalanceService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public BalanceResponse getBalance(String accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        return new BalanceResponse(account.getId(), account.getBalance());
    }
}
