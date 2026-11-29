package com.seleste.desafio_tecnico_backend.repositories;

import com.seleste.desafio_tecnico_backend.entities.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {
}
