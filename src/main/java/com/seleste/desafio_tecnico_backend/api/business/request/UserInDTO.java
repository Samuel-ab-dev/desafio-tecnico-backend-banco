package com.seleste.desafio_tecnico_backend.api.business.request;

import com.seleste.desafio_tecnico_backend.infrastructure.enums.UserTypes;

import java.math.BigDecimal;

public record UserInDTO(
        String firstName,
        String lastName,
        String email,
        String documentation,
        String password,
        BigDecimal balance,
        UserTypes userTypes
) {
}
