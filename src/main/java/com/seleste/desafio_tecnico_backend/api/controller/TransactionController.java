package com.seleste.desafio_tecnico_backend.api.controller;


import com.seleste.desafio_tecnico_backend.api.business.request.TransactionInDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.TransactionOutDTO;
import com.seleste.desafio_tecnico_backend.service.TransactionService;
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
    public ResponseEntity<TransactionOutDTO> createTransaction(
            @RequestBody TransactionInDTO inDTO
    ) {
       return ResponseEntity.ok(service.createTransaction(inDTO));
    }

    @GetMapping("/findTransactions")
    public ResponseEntity<List<TransactionOutDTO>> findTransactionTimestamp(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime initialDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime finishDate) {
        return ResponseEntity.ok(this.service.findTransaction(initialDate, finishDate));
    }
}
