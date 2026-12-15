package br.com.castellan.repository;

import br.com.castellan.entity.Transaction;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {
}
