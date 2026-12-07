package com.seleste.desafio_tecnico_backend.api.controller;


import com.seleste.desafio_tecnico_backend.api.business.request.TransactionInDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.TransactionOutDTO;
import com.seleste.desafio_tecnico_backend.infrastructure.exceptions.ResourceNotFoundException;
import com.seleste.desafio_tecnico_backend.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService service;

    @PostMapping
    @Operation(summary = "Create Transaction", description = "Cria nova transação.")
    @ApiResponse(responseCode = "201", description = "Transação criada com sucesso")
    @ApiResponse(responseCode = "401", description = "Credenciais inválidas")
    @ApiResponse(responseCode = "403", description = "Falha ao criar transação")
    @ApiResponse(responseCode = "500", description = "Erro interno no servidor")
    public ResponseEntity<TransactionOutDTO> createTransaction(
            @RequestBody TransactionInDTO inDTO
    ) {
       return ResponseEntity.ok(service.createTransaction(inDTO));
    }

    @GetMapping("/findTransactions")
    @Operation(summary = "Find Transaction By Timestamp",
            description = "Encontra transações por data e hora.")
    @ApiResponse(responseCode = "200", description = "Transação encontrada com sucesso")
    @ApiResponse(responseCode = "401", description = "Credenciais inválidas")
    @ApiResponse(responseCode = "404", description = "Falha ao localizar transações")
    @ApiResponse(responseCode = "500", description = "Erro interno no servidor")
    public ResponseEntity<List<TransactionOutDTO>> findTransactionTimestamp(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime initialDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime finishDate)
    {
        return ResponseEntity.ok(this.service.findTransaction(initialDate, finishDate));
    }
}
