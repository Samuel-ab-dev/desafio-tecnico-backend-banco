package com.seleste.desafio_tecnico_backend.api.service;

import com.seleste.desafio_tecnico_backend.api.business.converter.TransactionConverter;
import com.seleste.desafio_tecnico_backend.api.business.events.TransactionCompletedEvent;
import com.seleste.desafio_tecnico_backend.api.business.request.AuthorizationInDTO;
import com.seleste.desafio_tecnico_backend.api.business.request.TransactionInDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.AuthorizationOutDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.TransactionOutDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.UserOutDTO;
import com.seleste.desafio_tecnico_backend.api.request.TransactionInDTOFixture;
import com.seleste.desafio_tecnico_backend.api.response.TransactionOutDTOFixture;
import com.seleste.desafio_tecnico_backend.api.response.UserOutDTOFixture;
import com.seleste.desafio_tecnico_backend.entities.TransactionEntity;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import com.seleste.desafio_tecnico_backend.infrastructure.enums.UserTypes;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.*;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.IllegalArgumentException;
import com.seleste.desafio_tecnico_backend.repositories.TransactionRepository;
import com.seleste.desafio_tecnico_backend.service.TransactionService;
import com.seleste.desafio_tecnico_backend.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTests {
    @InjectMocks
    private TransactionService service;
    @Mock
    private TransactionRepository repository;
    @Mock
    private TransactionConverter converter;
    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private RestClient restClient;
    @Mock
    private UserService userService;
    @Mock
    private ApplicationEventPublisher applicationEventPublisher;


    UserEntity sender;
    UserEntity senderInvalid;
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

    @BeforeEach
    void setup() {
        dateTime = LocalDateTime.of(2026, 11, 28, 22, 40, 11);
        initialDate = LocalDateTime.of(2026, 11, 24, 21, 40, 11);
        finishDate = LocalDateTime.of(2026, 11, 30, 23, 40, 11);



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
                1L,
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
                2L,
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
    }

    private AuthorizationOutDTO buildAuthorizedResponse() {
        return new AuthorizationOutDTO(
                new AuthorizationInDTO(true)
        );
    }


    @Test
    void mustCreateTransactionSuccessfully() {
        when(userService.getUserEntityByID(sender.getId())).thenReturn(sender);
        when(userService.getUserEntityByID(receiver.getId())).thenReturn(receiver);

        when(restClient.get()
                .uri("/api/v1/notify")
                .retrieve()
                .toEntity(AuthorizationOutDTO.class))
                .thenReturn(ResponseEntity.ok(
                        buildAuthorizedResponse()));

        when(converter.toTransactionEntity(inDTO, sender, receiver))
                .thenReturn(entity);
        when(repository.save(entity))
                .thenReturn(entity);
        when(converter.toTransactionOutDTO(entity))
                .thenReturn(outDTO);
        TransactionOutDTO result = service.createTransaction(inDTO);

        assertEquals(outDTO, result);

        assertEquals(0, new BigDecimal("71.67").compareTo(sender.getBalance()));
        assertEquals(0, new BigDecimal("78.33").compareTo(receiver.getBalance()));

        verify(repository).save(entity);
        verify(applicationEventPublisher)
                .publishEvent(any(TransactionCompletedEvent.class));
    }

    @Test
    void mustNotPublishEventIfTransactionIsNotAuthorized() {
        when(userService.getUserEntityByID(sender.getId())).thenReturn(sender);
        when(userService.getUserEntityByID(receiver.getId())).thenReturn(receiver);

        AuthorizationOutDTO authorizationDTO =
                new AuthorizationOutDTO(new AuthorizationInDTO(false));


        when(restClient.get()
                .uri("/api/v1/notify")
                .retrieve()
                .toEntity(AuthorizationOutDTO.class))
                .thenReturn(ResponseEntity.ok(authorizationDTO));

        UnauthorizedException e = assertThrows(
                UnauthorizedException.class,
                () -> service.createTransaction(inDTO)
        );

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Transação não autorizada"));

        verify(applicationEventPublisher, never())
                .publishEvent(any(TransactionCompletedEvent.class));
        verifyNoInteractions(repository, converter);
    }

    @Test
    void mustNotPublishEventIfTransactionIsNotSaved() {
        when(userService.getUserEntityByID(sender.getId())).thenReturn(sender);
        when(userService.getUserEntityByID(receiver.getId())).thenReturn(receiver);

        when(restClient.get()
                .uri("/api/v1/notify")
                .retrieve()
                .toEntity(AuthorizationOutDTO.class))
                .thenReturn(ResponseEntity.ok(buildAuthorizedResponse()));

        when(converter.toTransactionEntity(inDTO, sender, receiver))
                .thenReturn(entity);

        when(repository.save(entity))
                .thenThrow(new UnauthorizedException("Falha ao salvar transação"));

        UnauthorizedException e = assertThrows(
                UnauthorizedException.class,
                () -> service.createTransaction(inDTO)
        );

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Falha ao salvar transação"));

        verify(repository).save(entity);
        verify(applicationEventPublisher, never())
                .publishEvent(any(TransactionCompletedEvent.class));
        verify(converter, never()).toTransactionOutDTO(any(TransactionEntity.class));
    }

    @Test
    void mustThrowExceptionIfSenderIsMerchant() {
        UnauthorizedException e = assertThrows(
                UnauthorizedException.class,
                () -> service.validateTransaction(
                        senderInvalid,
                        new BigDecimal("28.33")
                )
        );

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is(
                "Usuário lojista não é autorizado a realizar transações"));
        verifyNoMoreInteractions(repository, converter);
    }

    @Test
    void mustFindTransactions() {
        when(repository.findByTimestampBetween(initialDate, finishDate)).thenReturn(entityList);
        when(converter.toTransactionOutDTOList(entityList)).thenReturn(outDTOList);
        List<TransactionOutDTO> result = service.findTransaction(initialDate, finishDate);

        assertNotNull(result);
        assertEquals(outDTOList, result);

        verify(repository).findByTimestampBetween(initialDate, finishDate);
        verify(converter).toTransactionOutDTOList(entityList);
        verifyNoMoreInteractions(repository, converter);
    }

    @Test
    void mustThrowExceptionIfLaterThanFinishDate() {
        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> service.findTransaction(finishDate, initialDate)
        );
        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("A data inicial não pode ser posterior à data final."));
        verifyNoMoreInteractions(repository);
    }

    @Test
    void mustThrowExceptionIfTransactionsListIsEmpty() {
        when(repository.findByTimestampBetween(initialDate, finishDate)).thenReturn(List.of());
        ResourceNotFoundException e = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findTransaction(initialDate, finishDate)
        );

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Nenhuma transação encontrada"));
        verify(repository).findByTimestampBetween(initialDate, finishDate);
        verifyNoInteractions(converter);
    }

    @Test
    void mustThrowExceptionIfBalanceIsInsufficient() {
        InsufficientBalanceException e = assertThrows(
                InsufficientBalanceException.class,
                () -> service.validateTransaction(
                        sender,
                        new BigDecimal("100.01")
                )
        );

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is(
                "Saldo de envio insuficiente"));
        verifyNoMoreInteractions(repository, converter);
    }

    @Test
    void mustThrowExceptionIfTransactionAmountIsZero() {
        InsufficientBalanceException e = assertThrows(
                InsufficientBalanceException.class,
                () -> service.createTransaction(inDTONoAmount)
        );
        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("O valor deve ser maior que zero"));
        verifyNoInteractions(repository, userService, restClient);
    }

    @Test
    void mustThrowExceptionIfTransactionAmountIsNull() {
        TransactionInDTO inDTO = TransactionInDTOFixture.build(
                null,
                sender.getId(),
                sender.getId(),
                dateTime
        );

        InsufficientBalanceException e = assertThrows(
                InsufficientBalanceException.class,
                () -> service.createTransaction(inDTO)
        );
        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("O valor deve ser maior que zero"));
        verifyNoInteractions(repository, userService, restClient);
    }

    @Test
    void mustThrowExceptionIfTransactionAmountIsNegative() {
        TransactionInDTO inDTO = TransactionInDTOFixture.build(
                new BigDecimal("-14.44"),
                receiver.getId(),
                sender.getId(),
                dateTime
        );

        InsufficientBalanceException e = assertThrows(
                InsufficientBalanceException.class,
                () -> service.createTransaction(inDTO)
        );
        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("O valor deve ser maior que zero"));
        verifyNoInteractions(repository, userService, restClient);
    }

    @Test
    void mustThrowExceptionIfSenderAndReceiverIdsAreEqual() {
        TransactionInDTO inDTO = TransactionInDTOFixture.build(
                new BigDecimal("28.33"),
                sender.getId(),
                sender.getId(),
                dateTime
        );

        when(userService.getUserEntityByID(sender.getId())).thenReturn(sender);
        InvalidTransactionException e = assertThrows(
                InvalidTransactionException.class,
                () -> service.createTransaction(inDTO)
        );

        assertThat(e, notNullValue());
        assertThat(sender, notNullValue());
        assertThat(e.getMessage(), is("Não é permitido transferência para o mesmo usuário."));
        verify(userService, times(2)).getUserEntityByID(sender.getId());
        verifyNoMoreInteractions(repository, converter, restClient);
    }

    @Test
    void mustThrowExceptionIfTransactionDataIsInvalid() {
        InvalidTransactionException e = assertThrows(
                InvalidTransactionException.class,
                () -> service.createTransaction(null)
        );
        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Dados da transação inválidos"));
        verifyNoInteractions(repository, userService);
    }
}
