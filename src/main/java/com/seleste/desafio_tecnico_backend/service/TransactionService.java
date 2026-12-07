package com.seleste.desafio_tecnico_backend.service;

import com.seleste.desafio_tecnico_backend.api.business.converter.TransactionConverter;
import com.seleste.desafio_tecnico_backend.api.business.events.TransactionCompletedEvent;
import com.seleste.desafio_tecnico_backend.api.business.request.AuthorizationInDTO;
import com.seleste.desafio_tecnico_backend.api.business.request.TransactionInDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.AuthorizationOutDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.TransactionOutDTO;
import com.seleste.desafio_tecnico_backend.entities.TransactionEntity;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import com.seleste.desafio_tecnico_backend.infrastructure.enums.UserTypes;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.IllegalArgumentException;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.InsufficientBalanceException;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.InvalidTransactionException;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.ResourceNotFoundException;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.UnauthorizedException;
import com.seleste.desafio_tecnico_backend.repositories.TransactionRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class TransactionService {
    private final TransactionRepository repository;
    private final TransactionConverter converter;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final RestClient restClient;
    private final UserService userService;
    public TransactionService(
            TransactionRepository repository,
            TransactionConverter converter,
            ApplicationEventPublisher applicationEventPublisher,
            @Qualifier("authorizationRestClient") RestClient restClient,
            UserService userService) {

        this.repository = repository;
        this.converter = converter;
        this.applicationEventPublisher = applicationEventPublisher;
        this.restClient = restClient;
        this.userService = userService;
    }


    public void validateTransaction(UserEntity sender, BigDecimal amount) {
        if (sender.getUserTypes() == UserTypes.MERCHANT) {
            throw new UnauthorizedException("Usuário lojista não é autorizado a realizar transações");
        }
        if (sender.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Saldo de envio insuficiente");
        }
    }


    @Transactional
    public TransactionOutDTO createTransaction(TransactionInDTO inDTO) {
        if (inDTO == null) {
            throw new InvalidTransactionException("Dados da transação inválidos");
        }

        if (inDTO.amount() == null || inDTO.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InsufficientBalanceException("O valor deve ser maior que zero");
        }

        UserEntity sender = userService.getUserEntityByID(inDTO.senderId());
        UserEntity receiver = userService.getUserEntityByID(inDTO.receiverId());
        if (sender.getId().equals(receiver.getId())) {
            throw new InvalidTransactionException("Não é permitido transferência para o mesmo usuário.");
        }
        validateTransaction(sender, inDTO.amount());

        boolean isAuthorized = this.authorizeTransaction(sender, inDTO.amount());
        if (!isAuthorized) {
            throw new UnauthorizedException("Transação não autorizada");
        }

        sender.setBalance(sender.getBalance().subtract(inDTO.amount()));
        receiver.setBalance(receiver.getBalance().add(inDTO.amount()));


        TransactionEntity transaction = converter.toTransactionEntity(inDTO, sender, receiver);
        if(transaction == null) {
            throw new UnauthorizedException("Falha ao salvar transação");
        }
        TransactionEntity savedTransactions = repository.save(transaction);


      applicationEventPublisher.publishEvent(new
              TransactionCompletedEvent(sender.getId(), receiver.getId()));

        return converter.toTransactionOutDTO(savedTransactions);
    }

    public boolean authorizeTransaction(UserEntity sender, BigDecimal value) {
        ResponseEntity<AuthorizationOutDTO> response = restClient.get()
                .uri("/api/v1/notify")
                .retrieve()
                .toEntity(AuthorizationOutDTO.class);

        AuthorizationOutDTO body = response.getBody();

        return body != null
                && body.data() != null
                && Boolean.TRUE.equals(body.data().authorization());
    }

    @Transactional(readOnly = true)
    public List<TransactionOutDTO> findTransaction(LocalDateTime initialDate,
                                                   LocalDateTime finishDate) {
        if (initialDate.isAfter(finishDate)) {
            throw new IllegalArgumentException(
                    "A data inicial não pode ser posterior à data final."
            );
        }

        List<TransactionEntity> transactions = this.repository.findByTimestampBetween(initialDate,
                finishDate);
        if (transactions.isEmpty()) {
            throw new ResourceNotFoundException("Nenhuma transação encontrada");
        }
        return this.converter.toTransactionOutDTOList(transactions);
    }
}
