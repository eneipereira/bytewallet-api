package com.bytewallet.api.controllers;

import com.bytewallet.api.dtos.TransactionRequestDTO;
import com.bytewallet.api.dtos.TransactionResponseDTO;
import com.bytewallet.api.models.Transaction;
import com.bytewallet.api.services.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponseDTO createTransaction(@Valid @RequestBody TransactionRequestDTO dto) {
        Transaction transaction = transactionService.performTransaction(dto);
        return new TransactionResponseDTO(transaction);
    }
}
