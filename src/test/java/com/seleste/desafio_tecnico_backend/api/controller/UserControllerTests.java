package com.seleste.desafio_tecnico_backend.api.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.seleste.desafio_tecnico_backend.api.business.request.TransactionInDTO;
import com.seleste.desafio_tecnico_backend.api.business.request.UserInDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.UserOutDTO;
import com.seleste.desafio_tecnico_backend.api.request.UserInDTOFixture;
import com.seleste.desafio_tecnico_backend.api.response.UserOutDTOFixture;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import com.seleste.desafio_tecnico_backend.infrastructure.enums.UserTypes;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.GlobalExceptionHandler;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.ResourceNotFoundException;
import com.seleste.desafio_tecnico_backend.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class UserControllerTests {
    @InjectMocks
    UserController controller;
    @Mock
    UserService service;

    private final ObjectMapper objMapper = new ObjectMapper();

    private MockMvc mockMvc;

    private String url;
    private String getURI;

    private String json;

    UserInDTO inDTO;
    UserOutDTO outDTO;
    List<UserOutDTO> outDTOList;
    UserEntity entity;
    List<UserEntity> entityList;

    @BeforeEach
    void setup() throws JsonProcessingException {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .alwaysDo(print()).build();

        entity = UserEntity.builder()
                .firstName("Lucia")
                .lastName("Menezes")
                .email("teste@test.com")
                .documentation("999888333999")
                .password("passwordtest")
                .balance(new BigDecimal("28.33"))
                .userTypes(UserTypes.COMMON)
                .build();

        entityList = List.of(entity);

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

        url = "/users";
        getURI = "/find";


        json = objMapper.writeValueAsString(inDTO);
    }

    @Test
    void mustCreateUser() throws Throwable {
        when(service.saveUser(inDTO)).thenReturn(outDTO);
        mockMvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(json)).andExpect(status().isOk());
        ArgumentCaptor<UserInDTO> captor =
                ArgumentCaptor.forClass(UserInDTO.class);

        verify(service).saveUser(captor.capture());

        UserInDTO capture = captor.getValue();

        assertEquals("Lucia", capture.firstName());
        assertEquals("Menezes", capture.lastName());
        assertEquals("teste@test.com", capture.email());
        assertEquals("999888333999", capture.documentation());
        assertEquals("passwordtest", capture.password());
        assertEquals(new BigDecimal("28.33"), capture.balance());
        assertEquals(UserTypes.COMMON, capture.userTypes());
    }

    @Test
    void mustGetAllUsers() throws Exception {
        when(service.getAllUsers()).thenReturn(outDTOList);
        mockMvc.perform(get(url)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        verify(service).getAllUsers();

        assertNotNull(outDTOList);
        assertEquals(1, outDTOList.size());
        assertEquals(outDTO, outDTOList.get(0));

        verifyNoMoreInteractions(service);
    }

    @Test
    void mustGetUserById() throws Exception {
        when(service.findUserByID(1L)).thenReturn(outDTO);
        mockMvc.perform(get(url + getURI)
                        .param("id", "1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(service).findUserByID(1L);

        assertNotNull(outDTO);

        assertEquals(1L, outDTO.id());
        assertEquals("Lucia", outDTO.firstName());
        assertEquals("Menezes", outDTO.lastName());
        assertEquals("teste@test.com", outDTO.email());

        verifyNoMoreInteractions(service);
    }

    @Test
    void mustThrowNotFoundWhenUserDoesNotExists() throws Exception {
        when(service.findUserByID(99L)).thenThrow(
                new ResourceNotFoundException("Usuário não encontrado"));

        mockMvc.perform(get(url + getURI)
                        .param("id", "99")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content()
                        .contentTypeCompatibleWith(MediaType.APPLICATION_JSON));


        verify(service).findUserByID(99L);
        verifyNoMoreInteractions(service);
    }
}
