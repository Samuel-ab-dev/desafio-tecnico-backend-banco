package com.seleste.desafio_tecnico_backend.api.business.events;

public record TransactionCompletedEvent(Long senderId,
                                        Long receiverId) {
}
