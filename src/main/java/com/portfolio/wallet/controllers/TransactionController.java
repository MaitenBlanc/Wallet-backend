package com.portfolio.wallet.controllers;

import com.portfolio.wallet.dto.DashboardResponse;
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

    // GET /api/transactions/dashboard - Obtener transacciones del usuario logueado para el dashboard
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> getDashboardStatus(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(transactionService.getDashboardStatus(user));
    }

    // PUT /api/transactions/{id} - Actualizar una transacción específica por ID
    @PutMapping("/{id}")
    public ResponseEntity<Transaction> updateTransaction(@PathVariable Long id, @RequestBody TransactionRequest request, @AuthenticationPrincipal User user) {
        Transaction transaction = transactionService.updateTransaction(id, request, user);
        return ResponseEntity.ok(transaction);
    }

    // DELETE /api/transactions/{id} - Eliminar una transacción específica por ID
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTransaction(@PathVariable Long id, @AuthenticationPrincipal User user) {
        transactionService.deleteTransaction(id, user);
        return ResponseEntity.noContent().build();
    }
}
