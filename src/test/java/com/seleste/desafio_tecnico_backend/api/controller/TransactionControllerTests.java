package com.seleste.desafio_tecnico_backend.api.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.seleste.desafio_tecnico_backend.api.business.request.TransactionInDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.TransactionOutDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.UserOutDTO;
import com.seleste.desafio_tecnico_backend.api.request.TransactionInDTOFixture;
import com.seleste.desafio_tecnico_backend.api.response.TransactionOutDTOFixture;
import com.seleste.desafio_tecnico_backend.api.response.UserOutDTOFixture;
import com.seleste.desafio_tecnico_backend.entities.TransactionEntity;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import com.seleste.desafio_tecnico_backend.infrastructure.enums.UserTypes;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.GlobalExceptionHandler;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.InsufficientBalanceException;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.ResourceNotFoundException;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.UnauthorizedException;
import com.seleste.desafio_tecnico_backend.service.TransactionService;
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
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class TransactionControllerTests {
    @InjectMocks
    TransactionController controller;
    @Mock
    TransactionService service;

    private final ObjectMapper objMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    private MockMvc mockMvc;

    private String url;
    private String getURI;

    private String json;

    UserEntity sender;
    UserEntity senderInvalid;
    UserEntity senderNoAmount;
    UserEntity receiver;
    UserOutDTO senderOutDTO;
    UserOutDTO senderOutDTONoAmount;
    UserOutDTO senderOutDTOInvalid;
    UserOutDTO receiverOutDTO;
    TransactionInDTO inDTO;
    TransactionInDTO inDTOInvalid;
    TransactionInDTO inDTONoAmount;
    TransactionOutDTO outDTO;
    List<TransactionOutDTO> outDTOList;
    TransactionEntity entity;
    List<TransactionEntity> entityList;

    LocalDateTime dateTime;
    LocalDateTime initialDate;
    LocalDateTime finishDate;
    LocalDateTime invalidInitialDate;
    LocalDateTime invalidFinishDate;

    @BeforeEach
    void setup() throws JsonProcessingException {

        dateTime = LocalDateTime.of(2026, 11, 28, 22, 40, 11);
        initialDate = LocalDateTime.of(2026, 11, 24, 21, 40, 11);
        finishDate = LocalDateTime.of(2026, 11, 30, 23, 40, 11);


        invalidInitialDate = LocalDateTime.of(2026, 10, 24, 21, 40, 11);
        invalidFinishDate = LocalDateTime.of(2026, 10, 31, 23, 40, 11);


        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .alwaysDo(print()).build();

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


        senderInvalid = UserEntity.builder()
                .id(3L)
                .firstName("Carlo")
                .lastName("Menezes")
                .email("senderInvalid@test.com")
                .documentation("999888333299")
                .password("passwordtest")
                .balance(new BigDecimal("100.00"))
                .userTypes(UserTypes.MERCHANT)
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
                .id(1L)
                .amount(new BigDecimal("28.33"))
                .sender(sender)
                .receiver(receiver)
                .timestamp(dateTime)
                .build();

        entityList = List.of(entity);

        inDTO = TransactionInDTOFixture.build(
                new BigDecimal("28.33"),
                receiver.getId(),
                sender.getId(),
                dateTime
        );

        inDTONoAmount = TransactionInDTOFixture.build(
                BigDecimal.ZERO,
                receiver.getId(),
                4L,
                dateTime
        );

        inDTOInvalid = TransactionInDTOFixture.build(
                new BigDecimal("28.33"),
                receiver.getId(),
                senderInvalid.getId(),
                dateTime
        );

        senderOutDTO = UserOutDTOFixture.build(
                2L,
                "Joao",
                "Silva",
                "receiver@test.com",
                "111222333444",
                "passwordtest",
                new BigDecimal("100.00"),
                UserTypes.COMMON
        );

        senderOutDTOInvalid = UserOutDTOFixture.build(3L,
                "Carlo",
                "Menezes",
                "senderInvalid@test.com",
                "999888333299",
                "passwordtest",
                new BigDecimal("100.00"),
                UserTypes.MERCHANT
                );

        receiverOutDTO = UserOutDTOFixture.build(
                1L,
                "Lucia",
                "Meneze",
                "sender@test.com",
                "999888333999",
                "passwordtest",
                new BigDecimal("100.00"),
                UserTypes.COMMON
        );


        outDTO = TransactionOutDTOFixture.build(
                1L,
                new BigDecimal("28.33"),
                receiverOutDTO,
                senderOutDTO,
                dateTime
        );

        senderOutDTONoAmount = UserOutDTOFixture.build(4L,
                "Janna",
                "Menezes",
                "senderNoAmount@test.com",
                "999888333199",
                "passwordtest",
                BigDecimal.ZERO,
                UserTypes.COMMON
        );
        outDTOList = List.of(outDTO);

        url = "/transactions";
        getURI = "/findTransactions";


        json = objMapper.writeValueAsString(inDTO);
    }

    @Test
    void mustCreateNewTransaction() throws Exception {
        when(service.createTransaction(inDTO)).thenReturn(outDTO);
        mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(json)).andExpect(status().isOk());

        ArgumentCaptor<TransactionInDTO> captor =
                ArgumentCaptor.forClass(TransactionInDTO.class);

        verify(service).createTransaction(captor.capture());

        TransactionInDTO captured = captor.getValue();

        assertNotNull(inDTO);

        assertAll(
                () -> assertEquals(new BigDecimal("28.33"), captured.amount()),
                () -> assertEquals(2L, captured.receiverId()),
                () -> assertEquals(1L, captured.senderId()),
                () -> assertEquals(dateTime, captured.timestamp())
        );
        verifyNoMoreInteractions(service);
    }

    @Test
    void mustGetTransactionsByTimestamp() throws Exception {
        when(service.findTransaction(initialDate, finishDate)).thenReturn(outDTOList);
        mockMvc.perform(get(url + getURI)
                        .param("initialDate", initialDate.toString())
                        .param("finishDate", finishDate.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        verify(service).findTransaction(initialDate, finishDate);

        assertNotNull(outDTOList);
        assertNotNull(outDTO);

        verifyNoMoreInteractions(service);
    }

    @Test
    void mustThrowExceptionIfNoTransactionFound() throws Exception {
        when(service.findTransaction(invalidInitialDate, invalidFinishDate))
                .thenThrow(new ResourceNotFoundException("Nenhuma transação encontrada"));

        mockMvc.perform(get(url + getURI)
                        .param("initialDate", invalidInitialDate.toString())
                        .param("finishDate", invalidFinishDate.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content()
                        .contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        verify(service).findTransaction(invalidInitialDate, invalidFinishDate);
        verifyNoMoreInteractions(service);
    }

    @Test
    void mustThrowExceptionIfDateIsNotPresent() throws Exception {
        mockMvc.perform(get(url + getURI)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        verifyNoInteractions(service);
    }

    @Test
    void mustThrowExceptionIfUserIsMerchant() throws Exception {
        String jsonInvalid = objMapper.writeValueAsString(inDTOInvalid);

        when(service.createTransaction(inDTOInvalid)).thenThrow(new UnauthorizedException
                ("Usuário lojista não é autorizado a realizar transações"));

        mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(jsonInvalid)).andExpect(status().isUnauthorized());

        ArgumentCaptor<TransactionInDTO> captor =
                ArgumentCaptor.forClass(TransactionInDTO.class);

        verify(service).createTransaction(captor.capture());

        TransactionInDTO captured = captor.getValue();

        assertNotNull(inDTOInvalid);

        assertAll(
                () -> assertEquals(new BigDecimal("28.33"), captured.amount()),
                () -> assertEquals(2L, captured.receiverId()),
                () -> assertEquals(3L, captured.senderId()),
                () -> assertEquals(dateTime, captured.timestamp())
        );
        verifyNoMoreInteractions(service);
    }

    @Test
    void mustThrowExceptionIfTransactionAmountIsZero()  throws Exception {
        String jsonNoAmount = objMapper.writeValueAsString(inDTONoAmount);

        when(service.createTransaction(inDTONoAmount)).thenThrow(
                new InsufficientBalanceException("O valor deve ser maior que zero")
        );
        mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(jsonNoAmount)).andExpect(status().isPaymentRequired());

        ArgumentCaptor<TransactionInDTO> captor =
                ArgumentCaptor.forClass(TransactionInDTO.class);

        verify(service).createTransaction(captor.capture());

        TransactionInDTO captured = captor.getValue();

        assertNotNull(inDTONoAmount);

        assertAll(
                () -> assertEquals(BigDecimal.ZERO, captured.amount()),
                () -> assertEquals(2L, captured.receiverId()),
                () -> assertEquals(4L, captured.senderId()),
                () -> assertEquals(dateTime, captured.timestamp())
        );
        verifyNoMoreInteractions(service);
    }

}
