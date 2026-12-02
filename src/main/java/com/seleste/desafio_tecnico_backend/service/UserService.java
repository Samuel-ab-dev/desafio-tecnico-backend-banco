package com.seleste.desafio_tecnico_backend.service;

import com.seleste.desafio_tecnico_backend.api.business.converter.UserConverter;
import com.seleste.desafio_tecnico_backend.api.business.request.UserInDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.UserOutDTO;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import com.seleste.desafio_tecnico_backend.infrastructure.enums.UserTypes;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.IllegalArgumentException;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.InsufficientBalanceException;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.ResourceNotFoundException;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.UnauthorizedException;
import com.seleste.desafio_tecnico_backend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;
    private final UserConverter converter;

    public void validateTransaction(UserEntity sender, BigDecimal amount) {
        if (sender.getUserTypes() == UserTypes.MERCHANT) {
            throw new UnauthorizedException("Usuário lojista não é autorizado a realizar transações");
        }
        if (sender.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Saldo de envio insuficiente");
        }
    }

    public UserEntity getUserEntityByDocumentation(String documentation) {
        return repository.findUserByDocumentation(documentation)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Usuário não encontrado"));
    }


    public UserOutDTO findUserByDocumentation(String documentation) {
        return converter.toUserOutDto(getUserEntityByDocumentation(documentation));
    }

    public UserEntity getUserEntityByID(Long id) {
        return repository.findUserById(id).orElseThrow(() ->
                new ResourceNotFoundException("Usuário não encontrado"));
    }

    public UserOutDTO findUserByID(Long id) {
        return converter.toUserOutDto(getUserEntityByID(id));
    }

    public UserOutDTO saveUser(UserInDTO inDTO) {
        UserEntity user = converter.toUserEntity(inDTO);
        UserEntity savedUser = repository.save(user);
        return converter.toUserOutDto(savedUser);
    }

    public UserOutDTO createUser(UserInDTO dto) throws Throwable {
        UserEntity newUser = converter.toUserEntity(dto);
        emailVerification(dto.email());
        newUser = repository.save(newUser);
        return converter.toUserOutDto(newUser);
    }

    public void emailVerification(String email) throws Throwable {
        if (existingEmail(email)) {
            throw new IllegalArgumentException("Email já cadastrado: " + email);
        }
    }

    public boolean existingEmail(String email) {
        return repository.existsByEmail(email);
    }

    public List<UserOutDTO> getAllUsers() {
        List<UserEntity> users = repository.findAll();
        return converter.toUserOutDTOList(users);
    }
}
