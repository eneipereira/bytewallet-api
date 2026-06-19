package com.bytewallet.api.services;

import com.bytewallet.api.dtos.TransactionRequestDTO;
import com.bytewallet.api.exceptions.BusinessException;
import com.bytewallet.api.exceptions.InsufficientBalanceException;
import com.bytewallet.api.exceptions.UnauthorizedTransferException;
import com.bytewallet.api.models.Transaction;
import com.bytewallet.api.models.User;
import com.bytewallet.api.models.UserType;
import com.bytewallet.api.models.Wallet;
import com.bytewallet.api.repositories.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private WalletService walletService;

    @Mock
    private AuthorizationService authorizationService;

    @InjectMocks
    private TransactionService transactionService;

    private User commonUser;
    private User sellerUser;
    private Wallet senderWallet;
    private Wallet receiverWallet;

    @BeforeEach
    void setUp() {
        commonUser = new User("John Doe", "12345678900", "john@example.com", "password", UserType.COMMON);
        commonUser.setId(1L);
        senderWallet = new Wallet(new BigDecimal("100.00"), commonUser);
        senderWallet.setId(1L);
        
        sellerUser = new User("Jane Store", "00000000000100", "jane@store.com", "password", UserType.SELLER);
        sellerUser.setId(2L);
        receiverWallet = new Wallet(new BigDecimal("50.00"), sellerUser);
        receiverWallet.setId(2L);
    }

    @Test
    void shouldPerformTransactionSuccessfully() {
        TransactionRequestDTO dto = new TransactionRequestDTO();
        dto.setAmount(new BigDecimal("50.00"));
        dto.setSenderId(1L);
        dto.setReceiverId(2L);

        when(walletService.findByIdForUpdate(1L)).thenReturn(senderWallet);
        when(walletService.findByIdForUpdate(2L)).thenReturn(receiverWallet);
        when(authorizationService.authorize()).thenReturn(true);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(i -> i.getArguments()[0]);

        Transaction transaction = transactionService.performTransaction(dto);

        assertNotNull(transaction);
        assertEquals(new BigDecimal("50.00"), senderWallet.getBalance());
        assertEquals(new BigDecimal("100.00"), receiverWallet.getBalance());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void shouldThrowExceptionWhenSellerTriesToSend() {
        TransactionRequestDTO dto = new TransactionRequestDTO();
        dto.setAmount(new BigDecimal("50.00"));
        dto.setSenderId(2L); // Seller as sender
        dto.setReceiverId(1L);

        when(walletService.findByIdForUpdate(2L)).thenReturn(receiverWallet);
        when(walletService.findByIdForUpdate(1L)).thenReturn(senderWallet);

        assertThrows(UnauthorizedTransferException.class, () -> transactionService.performTransaction(dto));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldThrowExceptionWhenInsufficientBalance() {
        TransactionRequestDTO dto = new TransactionRequestDTO();
        dto.setAmount(new BigDecimal("150.00")); // More than 100.00
        dto.setSenderId(1L);
        dto.setReceiverId(2L);

        when(walletService.findByIdForUpdate(1L)).thenReturn(senderWallet);
        when(walletService.findByIdForUpdate(2L)).thenReturn(receiverWallet);

        assertThrows(InsufficientBalanceException.class, () -> transactionService.performTransaction(dto));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldThrowExceptionWhenNotAuthorized() {
        TransactionRequestDTO dto = new TransactionRequestDTO();
        dto.setAmount(new BigDecimal("50.00"));
        dto.setSenderId(1L);
        dto.setReceiverId(2L);

        when(walletService.findByIdForUpdate(1L)).thenReturn(senderWallet);
        when(walletService.findByIdForUpdate(2L)).thenReturn(receiverWallet);
        when(authorizationService.authorize()).thenReturn(false);

        assertThrows(BusinessException.class, () -> transactionService.performTransaction(dto));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }
}
