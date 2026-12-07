package com.seleste.desafio_tecnico_backend.repositories;

import com.seleste.desafio_tecnico_backend.entities.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {
    List<TransactionEntity> findByTimestampBetween(LocalDateTime initialDate, LocalDateTime finishDate);
}
