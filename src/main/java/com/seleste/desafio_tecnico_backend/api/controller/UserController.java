package com.seleste.desafio_tecnico_backend.api.controller;

import com.seleste.desafio_tecnico_backend.api.business.request.UserInDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.UserOutDTO;
import com.seleste.desafio_tecnico_backend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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
    @Operation(summary = "Create User",
            description = "Cria um novo usuário.")
    @ApiResponse(responseCode = "201", description = "Usuário criado com sucesso")
    @ApiResponse(responseCode = "403", description = "Falha ao criar usuário")
    @ApiResponse(responseCode = "401", description = "Credenciais inválidas")
    @ApiResponse(responseCode = "500", description = "Erro interno no servidor")
    public ResponseEntity<UserOutDTO> createUser(@RequestBody UserInDTO inDTO) throws Throwable {
        return ResponseEntity.ok(service.saveUser(inDTO));
    }

    @GetMapping
    @Operation(summary = "Get All Users",
            description = "Localiza todos os usuários.")
    @ApiResponse(responseCode = "200", description = "Usuários encontrados com sucesso")
    @ApiResponse(responseCode = "404", description = "Nenhum usuário localizado")
    @ApiResponse(responseCode = "401", description = "Credenciais inválidas")
    @ApiResponse(responseCode = "500", description = "Erro interno no servidor")
    public ResponseEntity<List<UserOutDTO>> getAllUsers() {
        List<UserOutDTO> users = this.service.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping(value = "/find", params = "id")
    @Operation(summary = "Get User By Id",
            description = "Localiza usuário pelo ID.")
    @ApiResponse(responseCode = "200", description = "Usuário encontrado com sucesso")
    @ApiResponse(responseCode = "400", description = "ID de usuário inválido")
    @ApiResponse(responseCode = "404", description = "Nenhum usuário localizado")
    @ApiResponse(responseCode = "500", description = "Erro interno no servidor")
    public ResponseEntity<UserOutDTO> getUserByID(@RequestParam("id")
                                                      Long id) {
        UserOutDTO user = this.service.findUserByID(id);
        return ResponseEntity.ok(user);
    }


}
