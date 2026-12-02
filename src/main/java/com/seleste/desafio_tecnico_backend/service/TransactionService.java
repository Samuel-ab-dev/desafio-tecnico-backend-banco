package com.seleste.desafio_tecnico_backend.service;

import com.seleste.desafio_tecnico_backend.api.business.converter.TransactionConverter;
import com.seleste.desafio_tecnico_backend.api.business.request.TransactionInDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.TransactionOutDTO;
import com.seleste.desafio_tecnico_backend.entities.TransactionEntity;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.InvalidTransactionException;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.UnauthorizedException;
import com.seleste.desafio_tecnico_backend.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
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
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository repository;
    private final TransactionConverter converter;
    private final RestClient restClient;
    private final UserService userService;
    @Value("${authorization.url}")
    private String authorizationUrl;

    @Transactional
    public TransactionOutDTO createTransaction(TransactionInDTO inDTO) {
        if (inDTO == null) {
            throw new InvalidTransactionException("Dados da transação inválidos");
        }

        if (inDTO.amount() == null || inDTO.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("O valor deve ser maior que zero");
        }

        UserEntity sender = userService.getUserEntityByID(inDTO.senderId());
        UserEntity receiver = userService.getUserEntityByID(inDTO.receiverId());
        if (sender.getId().equals(receiver.getId())) {
            throw new InvalidTransactionException("Não é permitido transferência para o mesmo usuário.");
        }
        userService.validateTransaction(sender, inDTO.amount());

        boolean isAuthorized = this.authorizeTransaction(sender, inDTO.amount());
        if (!isAuthorized) {
            throw new UnauthorizedException("Transação não autorizada");
        }

        sender.setBalance(sender.getBalance().subtract(inDTO.amount()));
        receiver.setBalance(receiver.getBalance().add(inDTO.amount()));


        TransactionEntity transaction = converter.toTransactionEntity(inDTO, sender, receiver);

        TransactionEntity savedTransactions = repository.save(transaction);

        return converter.toTransactionOutDTO(savedTransactions);
    }

    public boolean authorizeTransaction(UserEntity sender, BigDecimal value) {
        ResponseEntity<Map> authorizationResponse = restClient.get()
                .uri(authorizationUrl)
                .retrieve()
                .toEntity(Map.class);

        if (authorizationResponse.getStatusCode() == HttpStatus.OK) {
            Map<?, ?> body = authorizationResponse.getBody();
            if (body == null) {
                return false;
            }
            Map<?, ?> data = (Map<?, ?>) body.get("data");
            if (data == null) {
                return false;
            }
            return Boolean.TRUE.equals(data.get("authorization"));
        }
        return false;
    }

    @Transactional(readOnly = true)
    public List<TransactionOutDTO> findTransaction(LocalDateTime initialDate,
                                                   LocalDateTime finishDate) {

        if (initialDate == null || finishDate == null) {
            throw new IllegalArgumentException(
                    "As datas inicial e final são obrigatórias."
            );
        }

        if (initialDate.isAfter(finishDate)) {
            throw new IllegalArgumentException(
                    "A data inicial não pode ser posterior à data final."
            );
        }

        List<TransactionEntity> transactions = this.repository.findByTimestampBetween(initialDate,
                finishDate);

            return this.converter.toTransactionOutDTOList(transactions);
    }
}
