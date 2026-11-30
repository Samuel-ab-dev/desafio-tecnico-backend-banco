package com.seleste.desafio_tecnico_backend.infrastructure.controller;

import com.seleste.desafio_tecnico_backend.business.request.UserInDTO;
import com.seleste.desafio_tecnico_backend.business.response.UserOutDTO;
import com.seleste.desafio_tecnico_backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    @PostMapping
    public ResponseEntity<UserOutDTO> createUser(@RequestBody UserInDTO inDTO) {
        return ResponseEntity.ok(service.saveUser(inDTO));
    }

    @GetMapping
    public ResponseEntity<List<UserOutDTO>> getAllUsers() {
        List<UserOutDTO> users = this.service.getAllUsers();
        return ResponseEntity.ok(users);
    }
}
