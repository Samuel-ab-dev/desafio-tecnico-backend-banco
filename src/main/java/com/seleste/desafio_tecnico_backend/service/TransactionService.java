package com.seleste.desafio_tecnico_backend.service;

import com.seleste.desafio_tecnico_backend.business.converter.TransactionConverter;
import com.seleste.desafio_tecnico_backend.business.request.TransactionInDTO;
import com.seleste.desafio_tecnico_backend.business.response.TransactionOutDTO;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.ResourceNotFoundException;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.UnauthorizedException;
import com.seleste.desafio_tecnico_backend.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository repository;
    private final TransactionConverter converter;
    private final UserService userService;

    @Transactional
    public TransactionOutDTO createTransaction(TransactionInDTO inDTO) {
        if(Objects.isNull(inDTO) || inDTO.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResourceNotFoundException("Nenhum parâmetro encontrado");
        }
        UserEntity sender = userService.getUserEntityById(inDTO.sender().getId());
        UserEntity receiver = userService.getUserEntityById(inDTO.receiver().getId());
        if(sender.getId().equals(receiver.getId())) {
            throw new UnauthorizedException("Não é permitido transferência para o mesmo usuário.");
        }
        userService.validateTransaction(sender, inDTO.amount());
    }

    public boolean authorizeTransaction(UserEntity sender, BigDecimal value) {
        
    }
}
