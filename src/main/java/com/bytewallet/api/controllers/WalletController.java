package com.bytewallet.api.controllers;

import com.bytewallet.api.services.WalletService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;


@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    record DepositRequest(BigDecimal amount) {}

    @PostMapping("/{id}/deposit")
    @ResponseStatus(HttpStatus.OK)
    public void deposit(@PathVariable Long id, @RequestBody DepositRequest request) {
        walletService.deposit(id, request.amount());
    }
}
