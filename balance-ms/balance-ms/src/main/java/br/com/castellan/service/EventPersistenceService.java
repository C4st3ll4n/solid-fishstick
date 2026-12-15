package br.com.castellan.service;

import br.com.castellan.dto.event.BalanceUpdatedEvent;
import br.com.castellan.dto.event.BalanceUpdatedPayload;
import br.com.castellan.dto.event.TransactionCreatedEvent;
import br.com.castellan.dto.event.TransactionCreatedPayload;
import br.com.castellan.entity.Account;
import br.com.castellan.entity.Client;
import br.com.castellan.entity.Transaction;
import br.com.castellan.repository.AccountRepository;
import br.com.castellan.repository.ClientRepository;
import br.com.castellan.repository.TransactionRepository;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.UUID;

@Singleton
public class EventPersistenceService {

    private static final Logger LOG = LoggerFactory.getLogger(EventPersistenceService.class);

    private final AccountRepository accountRepository;
    private final ClientRepository clientRepository;
    private final TransactionRepository transactionRepository;

    public EventPersistenceService(
            AccountRepository accountRepository,
            ClientRepository clientRepository,
            TransactionRepository transactionRepository
    ) {
        this.accountRepository = accountRepository;
        this.clientRepository = clientRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public void handleBalanceUpdated(BalanceUpdatedEvent event) {
        if (event == null || event.payload() == null) {
            LOG.warn("Ignoring BalanceUpdated event with empty payload");
            return;
        }

        BalanceUpdatedPayload payload = event.payload();
        Account from = upsertAccount(payload.accountIdFrom(), payload.balanceAccountIdFrom());
        Account to = upsertAccount(payload.accountIdTo(), payload.balanceAccountIdTo());

        LOG.info(
                "Balances upserted from={} balance={} to={} balance={}",
                from.getId(),
                from.getBalance(),
                to.getId(),
                to.getBalance()
        );
    }

    @Transactional
    public void handleTransactionCreated(TransactionCreatedEvent event) {
        if (event == null || event.payload() == null) {
            LOG.warn("Ignoring TransactionCreated event with empty payload");
            return;
        }

        TransactionCreatedPayload payload = event.payload();

        if (transactionRepository.existsById(payload.id())) {
            LOG.info("Ignoring TransactionCreated: transaction already exists id={}", payload.id());
            return;
        }

        Account accountFrom = findOrCreateAccount(payload.accountIdFrom());
        Account accountTo = findOrCreateAccount(payload.accountIdTo());

        Transaction transaction = new Transaction(
                payload.id(),
                accountFrom,
                accountTo,
                payload.amount(),
                LocalDateTime.now()
        );

        transactionRepository.save(transaction);
        LOG.info("Transaction persisted id={} amount={}", transaction.getId(), transaction.getAmount());
    }

    private Account upsertAccount(String accountId, Double balance) {
        return accountRepository.findById(accountId)
                .map(account -> {
                    account.updateBalance(balance);
                    return accountRepository.update(account);
                })
                .orElseGet(() -> createAccount(accountId, balance));
    }

    private Account findOrCreateAccount(String accountId) {
        return accountRepository.findById(accountId)
                .orElseGet(() -> createAccount(accountId, 0.0));
    }

    private Account createAccount(String accountId, Double balance) {
        LocalDateTime now = LocalDateTime.now();
        Client client = new Client(
                UUID.randomUUID().toString(),
                "kafka-stub",
                accountId + "@kafka.local",
                now
        );
        clientRepository.save(client);

        Account account = new Account(accountId, client, balance, now);
        Account saved = accountRepository.save(account);
        LOG.info("Account created from event id={} balance={}", saved.getId(), saved.getBalance());
        return saved;
    }
}
