package com.portfolio.wallet.services;

import com.portfolio.wallet.dto.DashboardResponse;
import com.portfolio.wallet.dto.TransactionRequest;
import com.portfolio.wallet.models.Category;
import com.portfolio.wallet.models.Transaction;
import com.portfolio.wallet.models.User;
import com.portfolio.wallet.repositories.CategoryRepository;
import com.portfolio.wallet.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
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

    // Calcular dashboard
    public DashboardResponse getDashboardStatus(User user) {
        List<Transaction> transactions = transactionRepository.findByUserId(user.getId());

        // Filtrar y sumar ingresos y gastos
        BigDecimal totalIncome = transactions.stream()
                .map(Transaction::getAmount)
                .filter(amount -> amount.compareTo(BigDecimal.ZERO) > 0) // ingresos
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Filtrar y sumar gastos
        BigDecimal totalExpense = transactions.stream()
                .map(Transaction::getAmount)
                .filter(amount -> amount.compareTo(BigDecimal.ZERO) < 0) // gastos
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .abs(); // Convertir a positivo
        
        // Calcular balance total
        BigDecimal totalBalance = transactions.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardResponse(totalBalance, totalIncome, totalExpense);
    }

    // Actualizar transacción existente
    public Transaction updateTransaction(Long transactionId, TransactionRequest request, User user) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        // Verificación de seguridad: Asegurarse de que la transacción es del usuario logueado
        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized to update this transaction");
        }

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        // Actualizar los campos de la transacción
        transaction.setAmount(request.amount());
        transaction.setDescription(request.description());
        transaction.setDate(request.date());
        transaction.setCategory(category);

        return transactionRepository.save(transaction);
    }

    // Eliminar transacción existente
    public void deleteTransaction(Long transactionId, User user) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        // Verificación de seguridad: Asegurarse de que la transacción es del usuario logueado
        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized to delete this transaction");
        }

        transactionRepository.delete(transaction);
    }
}
