package com.seleste.desafio_tecnico_backend.api.converter;

import com.seleste.desafio_tecnico_backend.api.business.converter.TransactionConverter;
import com.seleste.desafio_tecnico_backend.api.business.request.TransactionInDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.TransactionOutDTO;
import com.seleste.desafio_tecnico_backend.api.request.TransactionInDTOFixture;
import com.seleste.desafio_tecnico_backend.api.response.TransactionOutDTOFixture;
import com.seleste.desafio_tecnico_backend.api.response.UserOutDTOFixture;
import com.seleste.desafio_tecnico_backend.entities.TransactionEntity;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import com.seleste.desafio_tecnico_backend.infrastructure.enums.UserTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class TransactionConverterTests {
    TransactionConverter converter;

    TransactionInDTO inDTO;
    TransactionOutDTO outDTO;
    List<TransactionOutDTO> outDTOList;
    TransactionEntity entity;
    List<TransactionEntity> entityList;
    LocalDateTime dateTime;
    UserEntity sender;
    UserEntity receiver;

    @BeforeEach
    public void setup() {
        converter = Mappers.getMapper(TransactionConverter.class);

        dateTime = LocalDateTime.of(2026, 11, 28, 22, 40, 11);

        sender = UserEntity.builder()
                .id(1L)
                .firstName("Lucia")
                .lastName("Menezes")
                .email("sender@test.com")
                .documentation("999888333999")
                .password("passwordtest")
                .balance(new BigDecimal("100.00"))
                .userTypes(UserTypes.COMMON)
                .build();

        receiver = UserEntity.builder()
                .id(2L)
                .firstName("Joao")
                .lastName("Silva")
                .email("receiver@test.com")
                .documentation("111222333444")
                .password("passwordtest")
                .balance(new BigDecimal("50.00"))
                .userTypes(UserTypes.COMMON)
                .build();

        entity = TransactionEntity.builder()
                .amount(new BigDecimal("28.33"))
                .sender(sender)
                .receiver(receiver)
                .timestamp(dateTime)
                .build();

        entityList = List.of(entity);

        inDTO = TransactionInDTOFixture.build(
                new BigDecimal("28.33"),
                2L,
                1L,
                dateTime
        );

        outDTO = TransactionOutDTOFixture.build(
                1L,
                new BigDecimal("28.33"),
                UserOutDTOFixture.build(1L,
                        "Lucia",
                        "Menezes",
                        "sender@test.com",
                        "999888333999",
                        "passwordtest",
                        new BigDecimal("100.00"),
                        UserTypes.COMMON),
                UserOutDTOFixture.build(2L,
                        "Joao",
                        "Silva",
                        "receiver@test.com",
                        "111222333444",
                        "passwordtest",
                        new BigDecimal("50.00"),
                        UserTypes.COMMON),
                dateTime
        );

        outDTOList = List.of(outDTO);
    }

    @Test
    void mustConvertToTransactionEntity() {
        TransactionEntity result = converter.toTransactionEntity(inDTO, sender, receiver);
        assertNotNull(result);
        assertEquals(entity, result);
        assertNull(result.getId());
    }

    @Test
    void mustConvertToInDTO() {
        TransactionInDTO result = converter.toTransactionInDTO(entity);
        assertNotNull(result);
        assertEquals(inDTO, result);
    }

    @Test
    void mustConvertToOutDTO() {
        entity.setId(1L);
        TransactionOutDTO result = converter.toTransactionOutDTO(entity);
        assertNotNull(result);
        assertEquals(outDTO, result);
    }

    @Test
    void mustConvertToOutDTOList() {
        entity.setId(1L);
        List<TransactionOutDTO> result = converter.toTransactionOutDTOList(entityList);
        assertNotNull(result);
        assertEquals(outDTOList, result);
    }
}
