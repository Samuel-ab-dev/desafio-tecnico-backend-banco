package com.seleste.desafio_tecnico_backend.api.response;

import com.seleste.desafio_tecnico_backend.api.business.response.UserOutDTO;
import com.seleste.desafio_tecnico_backend.infrastructure.enums.UserTypes;

import java.math.BigDecimal;

public class UserOutDTOFixture {
    public static UserOutDTO build(
            Long id,
            String firstName,
            String lastName,
            String email,
            String documentation,
            String password,
            BigDecimal balance,
            UserTypes userTypes
    ) {
        return new UserOutDTO(
                id,
                firstName,
                lastName,
                email,
                documentation,
                password,
                balance,
                userTypes);
    }
}
