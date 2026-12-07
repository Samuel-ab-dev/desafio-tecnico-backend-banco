package com.seleste.desafio_tecnico_backend.api.business.response;

import com.seleste.desafio_tecnico_backend.infrastructure.enums.UserTypes;

import java.math.BigDecimal;

public record UserOutDTO(
        Long id,
        String firstName,
        String lastName,
        String email,
        String documentation,
        String password,
        BigDecimal balance,
        UserTypes userTypes
) {
}
