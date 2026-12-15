package br.com.castellan.repository;

import br.com.castellan.entity.Client;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

@Repository
public interface ClientRepository extends JpaRepository<Client, String> {
}
