package com.seleste.desafio_tecnico_backend.infrastructure.exceptions;

public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(String message) {
        super(message);
    }
    public InsufficientBalanceException(String message, Throwable throwable) {
        super(message, throwable);
    }
}
