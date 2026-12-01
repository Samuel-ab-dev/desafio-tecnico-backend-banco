package com.seleste.desafio_tecnico_backend.api.business.response;

import com.seleste.desafio_tecnico_backend.entities.UserEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionOutDTO(
        Long id,
        BigDecimal amount,
        UserEntity sender,
        UserEntity receiver,
        LocalDateTime timestamp
) {
}
