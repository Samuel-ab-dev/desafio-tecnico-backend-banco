package com.seleste.desafio_tecnico_backend.api.request;

import com.seleste.desafio_tecnico_backend.api.business.request.UserInDTO;
import com.seleste.desafio_tecnico_backend.infrastructure.enums.UserTypes;

import java.math.BigDecimal;

public class UserInDTOFixture {
    public static UserInDTO build(
            String firstName,
            String lastName,
            String email,
            String documentation,
            String password,
            BigDecimal balance,
            UserTypes userTypes
    ) {
        return new UserInDTO(firstName,
                lastName,
                email,
                documentation,
                password,
                balance,
                userTypes);
    }
}
