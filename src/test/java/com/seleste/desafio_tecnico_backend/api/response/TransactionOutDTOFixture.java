package com.seleste.desafio_tecnico_backend.api.response;

import com.seleste.desafio_tecnico_backend.api.business.response.TransactionOutDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.UserOutDTO;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import org.apache.catalina.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionOutDTOFixture {
    public static TransactionOutDTO build(
            Long id,
            BigDecimal amount,
            UserOutDTO sender,
            UserOutDTO receiver,
            LocalDateTime timestamp
    ) {
        return new TransactionOutDTO(id,
                amount,
                sender,
                receiver,
                timestamp);
    }
}
