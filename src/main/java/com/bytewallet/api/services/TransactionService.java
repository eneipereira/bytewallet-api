package com.bytewallet.api.services;

import com.bytewallet.api.dtos.TransactionRequestDTO;
import com.bytewallet.api.exceptions.BusinessException;
import com.bytewallet.api.exceptions.InsufficientBalanceException;
import com.bytewallet.api.exceptions.UnauthorizedTransferException;
import com.bytewallet.api.models.Transaction;
import com.bytewallet.api.models.UserType;
import com.bytewallet.api.models.Wallet;
import com.bytewallet.api.repositories.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final WalletService walletService;
    private final AuthorizationService authorizationService;

    public TransactionService(TransactionRepository transactionRepository,
            WalletService walletService,
            AuthorizationService authorizationService) {
        this.transactionRepository = transactionRepository;
        this.walletService = walletService;
        this.authorizationService = authorizationService;
    }

    @Transactional
    public Transaction performTransaction(TransactionRequestDTO dto) {
        Wallet senderWallet = walletService.findByIdForUpdate(dto.getSenderId());
        Wallet receiverWallet = walletService.findByIdForUpdate(dto.getReceiverId());

        if (senderWallet.getUser().getUserType() == UserType.SELLER) {
            throw new UnauthorizedTransferException("Sellers are not allowed to send transfers");
        }

        if (senderWallet.getBalance().compareTo(dto.getAmount()) < 0) {
            throw new InsufficientBalanceException("Sender has insufficient balance");
        }
        if (!authorizationService.authorize()) {
            throw new BusinessException("Transfer not authorized by external service");
        }
        senderWallet.setBalance(senderWallet.getBalance().subtract(dto.getAmount()));
        receiverWallet.setBalance(receiverWallet.getBalance().add(dto.getAmount()));

        Transaction transaction = new Transaction(
                dto.getAmount(),
                senderWallet,
                receiverWallet,
                LocalDateTime.now());

        return transactionRepository.save(transaction);
    }
}
