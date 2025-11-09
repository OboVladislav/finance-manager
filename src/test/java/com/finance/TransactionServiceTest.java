package com.finance.service;

import com.finance.model.User;
import com.finance.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;

public class TransactionServiceTest {
    private TransactionService transactionService;
    private User testUser;

    @BeforeEach
    void setUp() {
        transactionService = new TransactionService();
        testUser = new User("testuser", "password");
        transactionService.setCurrentUser(testUser);

        // Добавим тестовые транзакции
        testUser.getWallet().getTransactions().add(
                new Transaction(Transaction.Type.INCOME, "Зарплата", 50000.0, "Основная зарплата")
        );
        testUser.getWallet().getTransactions().add(
                new Transaction(Transaction.Type.INCOME, "Бонус", 10000.0, "Годовой бонус")
        );
        testUser.getWallet().getTransactions().add(
                new Transaction(Transaction.Type.EXPENSE, "Еда", 3000.0, "Продукты")
        );
        testUser.getWallet().getTransactions().add(
                new Transaction(Transaction.Type.EXPENSE, "Еда", 2000.0, "Ресторан")
        );
        testUser.getWallet().getTransactions().add(
                new Transaction(Transaction.Type.EXPENSE, "Развлечения", 5000.0, "Кино")
        );
    }

    @Test
    void testGetAllTransactions() {
        List<Transaction> transactions = transactionService.getAllTransactions();
        assertEquals(5, transactions.size());
    }

    @Test
    void testGetTransactionsByType() {
        List<Transaction> incomeTransactions = transactionService.getTransactionsByType(Transaction.Type.INCOME);
        assertEquals(2, incomeTransactions.size());

        List<Transaction> expenseTransactions = transactionService.getTransactionsByType(Transaction.Type.EXPENSE);
        assertEquals(3, expenseTransactions.size());
    }

    @Test
    void testGetTransactionsByCategory() {
        List<Transaction> foodTransactions = transactionService.getTransactionsByCategory("Еда");
        assertEquals(2, foodTransactions.size());

        List<Transaction> salaryTransactions = transactionService.getTransactionsByCategory("Зарплата");
        assertEquals(1, salaryTransactions.size());
    }

    @Test
    void testGetTotalIncome() {
        double totalIncome = transactionService.getTotalIncome();
        assertEquals(60000.0, totalIncome);
    }

    @Test
    void testGetTotalExpenses() {
        double totalExpenses = transactionService.getTotalExpenses();
        assertEquals(10000.0, totalExpenses);
    }

    @Test
    void testGetBalance() {
        double balance = transactionService.getBalance();
        assertEquals(50000.0, balance); // 60000 - 10000
    }

    @Test
    void testGetIncomeByCategories() {
        Map<String, Double> incomeByCategory = transactionService.getIncomeByCategories();
        assertEquals(2, incomeByCategory.size());
        assertEquals(50000.0, incomeByCategory.get("Зарплата"));
        assertEquals(10000.0, incomeByCategory.get("Бонус"));
    }

    @Test
    void testGetExpensesByCategories() {
        Map<String, Double> expensesByCategory = transactionService.getExpensesByCategories();
        assertEquals(2, expensesByCategory.size());
        assertEquals(5000.0, expensesByCategory.get("Еда"));
        assertEquals(5000.0, expensesByCategory.get("Развлечения"));
    }

    @Test
    void testGetCategorySummary() {
        Map<String, Object> summary = transactionService.getCategorySummary("Еда");

        assertEquals(5000.0, summary.get("totalAmount"));
        assertEquals(2L, summary.get("transactionCount"));
        assertEquals(2500.0, summary.get("averageAmount"));
        assertNotNull(summary.get("lastTransaction"));

        @SuppressWarnings("unchecked")
        List<Transaction> transactions = (List<Transaction>) summary.get("transactions");
        assertEquals(2, transactions.size());
    }

    @Test
    void testHasTransactionsForCategory() {
        assertTrue(transactionService.hasTransactionsForCategory("Еда"));
        assertFalse(transactionService.hasTransactionsForCategory("Несуществующая"));
    }

    @Test
    void testGetAllCategories() {
        List<String> categories = transactionService.getAllCategories();
        assertEquals(4, categories.size()); // Зарплата, Бонус, Еда, Развлечения
        assertTrue(categories.contains("Еда"));
        assertTrue(categories.contains("Зарплата"));
    }

    @Test
    void testFindTransactionById() {
        Transaction firstTransaction = testUser.getWallet().getTransactions().get(0);
        Transaction found = transactionService.findTransactionById(firstTransaction.getId());

        assertNotNull(found);
        assertEquals(firstTransaction.getId(), found.getId());
        assertEquals(firstTransaction.getAmount(), found.getAmount());
    }

    @Test
    void testFindNonExistentTransactionById() {
        Transaction found = transactionService.findTransactionById("non-existent-id");
        assertNull(found);
    }

    @Test
    void testGetRecentTransactions() {
        List<Transaction> recent = transactionService.getRecentTransactions(2);
        assertEquals(2, recent.size());
    }
}