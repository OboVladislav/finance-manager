package com.finance.service;

import com.finance.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class WalletServiceTest {
    private WalletService walletService;
    private User testUser;

    @BeforeEach
    void setUp() {
        walletService = new WalletService();
        testUser = new User("testuser", "password");
        walletService.setCurrentUser(testUser);
    }

    @Test
    void testAddIncome() {
        boolean result = walletService.addIncome("Зарплата", 1000.0, "Тестовый доход");
        assertTrue(result);
        assertEquals(1000.0, walletService.getTotalIncome());
        assertEquals(1000.0, testUser.getWallet().getBalance());
    }

    @Test
    void testAddExpense() {
        walletService.addIncome("Зарплата", 1000.0, "Тестовый доход");
        boolean result = walletService.addExpense("Еда", 200.0, "Тестовый расход");
        assertTrue(result);
        assertEquals(200.0, walletService.getTotalExpenses());
        assertEquals(800.0, testUser.getWallet().getBalance());
    }

    @Test
    void testInvalidAmount() {
        boolean result = walletService.addIncome("Зарплата", -100.0, "Неверная сумма");
        assertFalse(result);
    }

    @Test
    void testBudgetServiceIntegration() {
        // Проверяем, что BudgetService доступен через WalletService
        BudgetService budgetService = walletService.getBudgetService();
        assertNotNull(budgetService);

        budgetService.setCurrentUser(testUser);
        boolean result = budgetService.setBudget("Еда", 500.0);
        assertTrue(result);
    }
}