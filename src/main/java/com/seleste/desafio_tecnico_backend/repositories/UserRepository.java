package com.seleste.desafio_tecnico_backend.repositories;

import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserRepository, Long> {
    Optional<UserEntity> findUserByDocument(String document);

    Optional<UserEntity> findUserById(Long id);
}
