package com.seleste.desafio_tecnico_backend.api.request;

import com.seleste.desafio_tecnico_backend.api.business.request.TransactionInDTO;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionInDTOFixture {
    public static TransactionInDTO build(
            BigDecimal amount,
            UserEntity sender,
            UserEntity receiver,
            LocalDateTime timestamp
    ) {
        return new TransactionInDTO(amount,
                sender,
                receiver,
                timestamp);
    }
}
