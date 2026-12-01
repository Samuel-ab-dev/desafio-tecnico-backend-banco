package com.seleste.desafio_tecnico_backend.api.business.request;

import com.seleste.desafio_tecnico_backend.entities.UserEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionInDTO(
        BigDecimal amount,
        UserEntity sender,
        UserEntity receiver,
        LocalDateTime timestamp
) {
}
