package com.seleste.desafio_tecnico_backend.entities;

import com.seleste.desafio_tecnico_backend.infrastructure.enums.UserTypes;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@Builder
@Entity(name = "users")
@Table(name = "users")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "firstName")
    private String firstName;
    @Column(name = "lastName")
    private String lastName;
    @Column(nullable = false, unique = true, name = "email")
    private String email;
    @Column(nullable = false, unique = true, name = "documentation")
    private String documentation;
    @Column(name = "password")
    private String password;
    @Column(name = "balance")
    private BigDecimal balance;
    @Enumerated(EnumType.STRING)
    @Column(name = "userType")
    private UserTypes userTypes;
}
