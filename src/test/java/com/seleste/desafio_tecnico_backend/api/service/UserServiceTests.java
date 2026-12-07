package com.seleste.desafio_tecnico_backend.api.service;

import com.seleste.desafio_tecnico_backend.api.business.converter.UserConverter;
import com.seleste.desafio_tecnico_backend.api.business.request.TransactionInDTO;
import com.seleste.desafio_tecnico_backend.api.business.request.UserInDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.UserOutDTO;
import com.seleste.desafio_tecnico_backend.api.request.TransactionInDTOFixture;
import com.seleste.desafio_tecnico_backend.api.request.UserInDTOFixture;
import com.seleste.desafio_tecnico_backend.api.response.UserOutDTOFixture;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import com.seleste.desafio_tecnico_backend.infrastructure.enums.UserTypes;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.IllegalArgumentException;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.InvalidTransactionException;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.ResourceNotFoundException;
import com.seleste.desafio_tecnico_backend.repositories.UserRepository;
import com.seleste.desafio_tecnico_backend.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTests {
    @InjectMocks
    private UserService service;
    @Mock
    private UserRepository repository;
    @Mock
    private UserConverter converter;


    UserEntity entity;

    UserOutDTO outDTO;
    List<UserOutDTO> outDTOList;

    UserInDTO inDTO;

    LocalDateTime dateTime;

    @BeforeEach
    void setup() {
        dateTime = LocalDateTime.of(2026, 11, 28, 22, 40, 11);

        entity = UserEntity.builder()
                .id(1L)
                .firstName("Lucia")
                .lastName("Menezes")
                .email("sender@test.com")
                .documentation("999888333999")
                .password("passwordtest")
                .balance(new BigDecimal("100.00"))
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
        outDTOList = List.of(outDTO);
    }

    @Test
    void mustSaveUser() throws Throwable {
        when(converter.toUserEntity(inDTO)).thenReturn(entity);
        when(repository.existsByEmail(inDTO.email()))
                .thenReturn(false);
        when(repository.save(entity)).thenReturn(entity);
        when(converter.toUserOutDto(entity))
                .thenReturn(outDTO);

        UserOutDTO result = service.saveUser(inDTO);
        assertNotNull(result);
        assertEquals(outDTO, result);

        verify(converter).toUserEntity(inDTO);
        verify(repository).existsByEmail(inDTO.email());
        verify(repository).save(entity);
        verify(converter).toUserOutDto(entity);
        verifyNoMoreInteractions(repository, converter);
    }

    @Test
    void mustGetUserEntityById() {
        when(repository.findUserById(entity.getId())).thenReturn(Optional.of(entity));

        UserEntity result = service.getUserEntityByID(entity.getId());

        assertNotNull(result);
        assertEquals(entity, result);

        verify(repository).findUserById(entity.getId());
        verifyNoMoreInteractions(repository, converter);
    }

    @Test
    void mustThrowExceptionIfEmailAlreadyRegistered() {
        when(converter.toUserEntity(inDTO))
                .thenReturn(entity);
        when(repository.existsByEmail(inDTO.email())).thenReturn(true);

       IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.saveUser(inDTO));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Email já cadastrado"));
        verify(converter).toUserEntity(inDTO);
        verify(repository).existsByEmail(inDTO.email());
        verify(repository, never()).save(any());
        verify(converter, never()).toUserOutDto(any());
    }

    @Test
    void mustThrowExceptionIfIDNotFound() {
        Long id = 999L;

        when(repository.findUserById(id)).thenReturn(Optional.empty());

      ResourceNotFoundException e  = assertThrows(ResourceNotFoundException.class, () ->
                service.findUserByID(id));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Usuário não encontrado"));
        verify(repository).findUserById(id);
        verifyNoInteractions(converter);
    }


}
