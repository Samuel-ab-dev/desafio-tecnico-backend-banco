package com.seleste.desafio_tecnico_backend.api.business.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionOutDTO(
        Long id,
        BigDecimal amount,
        UserOutDTO sender,
        UserOutDTO receiver,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime timestamp
) {
}
