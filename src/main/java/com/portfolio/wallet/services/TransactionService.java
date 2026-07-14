package com.portfolio.wallet.services;

import com.portfolio.wallet.dto.TransactionRequest;
import com.portfolio.wallet.models.Category;
import com.portfolio.wallet.models.Transaction;
import com.portfolio.wallet.models.User;
import com.portfolio.wallet.repositories.CategoryRepository;
import com.portfolio.wallet.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    // Obtener transacciones del usuario logueado
    public List<Transaction> getTransactionsByUser(User user) {
        return transactionRepository.findByUserId(user.getId());
    }

    // Crear una nueva transacción
    public Transaction createTransaction(TransactionRequest request, User user) {
        // Verificar que la categoría exista
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        // Crear la transacción
        Transaction transaction = new Transaction();
        transaction.setAmount(request.amount());
        transaction.setDescription(request.description());
        transaction.setDate(request.date());
        transaction.setCategory(category);
        transaction.setUser(user);

        return transactionRepository.save(transaction);
    }

}
