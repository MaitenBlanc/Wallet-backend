package com.portfolio.wallet.controllers;

import com.portfolio.wallet.dto.TransactionRequest;
import com.portfolio.wallet.models.Transaction;
import com.portfolio.wallet.models.User;
import com.portfolio.wallet.services.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;

    // GET /api/transactions - Obtener transacciones del usuario logueado
    @GetMapping
    public ResponseEntity<List<Transaction>> getAllUserTransactions(@AuthenticationPrincipal User user) {
        List<Transaction> transactions = transactionService.getTransactionsByUser(user);
        return ResponseEntity.ok(transactions);
    }

    // POST /api/transactions - Crear una nueva transacción
    @PostMapping
    public ResponseEntity<Transaction> createTransaction(@RequestBody TransactionRequest request, @AuthenticationPrincipal User user) {
        Transaction transaction = transactionService.createTransaction(request, user);
        return ResponseEntity.ok(transaction);
    }
}
