package com.seleste.desafio_tecnico_backend.api.converter;

import com.seleste.desafio_tecnico_backend.api.business.converter.UserConverter;
import com.seleste.desafio_tecnico_backend.api.business.request.UserInDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.UserOutDTO;
import com.seleste.desafio_tecnico_backend.api.request.UserInDTOFixture;
import com.seleste.desafio_tecnico_backend.api.response.UserOutDTOFixture;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import com.seleste.desafio_tecnico_backend.infrastructure.enums.UserTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
public class UserConverterTests {

    UserConverter converter;

    UserInDTO inDTO;
    UserOutDTO outDTO;
    UserEntity entity;

    @BeforeEach
    public void setup() {
        converter = Mappers.getMapper(UserConverter.class);


        entity = UserEntity.builder()
                .firstName("Lucia")
                .lastName("Menezes")
                .email("teste@test.com")
                .documentation("999888333999")
                .password("passwordtest")
                .balance(new BigDecimal("28.33"))
                .userTypes(UserTypes.COMMON)
                .build();

        inDTO = UserInDTOFixture.build(
                "Lucia",
                "Menezes",
                "teste@test.com",
                "999888333999",
                "passwordtest",
                new BigDecimal("28.33"),
                UserTypes.COMMON
        );
        outDTO = UserOutDTOFixture.build(
                1L,
                "Lucia",
                "Menezes",
                "teste@test.com",
                "999888333999",
                "passwordtest",
                new BigDecimal("28.33"),
                UserTypes.COMMON
        );
    }

    @Test
    void mustConvertToUserEntity() {
    UserEntity result = converter.toUserEntity(inDTO);
    assertNotNull(result);
    assertEquals(entity, result);
    }

    @Test
    void mustConvertToInDTO() {
        UserInDTO inDTO1 = converter.toUserInDto(entity);
        assertNotNull(inDTO1);
        assertEquals(inDTO, inDTO1);
    }

    @Test
    void mustConvertToOutDTO() {
        entity.setId(1L);
        UserOutDTO outDTO1 = converter.toUserOutDto(entity);
        assertNotNull(outDTO1);
        assertEquals(outDTO, outDTO1);
    }
}
