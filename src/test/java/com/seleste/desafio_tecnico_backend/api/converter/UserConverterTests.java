package com.seleste.desafio_tecnico_backend.api.converter;

import com.seleste.desafio_tecnico_backend.api.business.converter.UserConverter;
import com.seleste.desafio_tecnico_backend.api.business.request.UserInDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.UserOutDTO;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDateTime;

@ExtendWith(MockitoExtension.class)
public class UserConverterTests {
    UserConverter converter;
    UserInDTO inDTO;
    UserOutDTO outDTO;
    UserEntity entity;
    LocalDateTime dateTime;

    public void setup() {
        converter = Mappers.getMapper(UserConverter.class);

        dateTime = LocalDateTime.from(Instant.parse
                ("2025-01-01T10:00:00Z")
        );
    }
}
