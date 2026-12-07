package com.seleste.desafio_tecnico_backend.infrastructure.exceptions;

import java.time.LocalDateTime;

public record ExceptionsDTO(
        LocalDateTime timestamp,
        int statusCode,
        String error,
        String message,
        String path) {
}
