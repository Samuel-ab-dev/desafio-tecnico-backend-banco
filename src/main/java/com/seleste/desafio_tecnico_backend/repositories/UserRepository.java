package com.seleste.desafio_tecnico_backend.repositories;

import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findUserByDocumentation(String documentation);

    Optional<UserEntity> findUserById(Long id);

    boolean existsByEmail(String email);
}
