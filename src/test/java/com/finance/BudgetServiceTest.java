package com.finance.service;

import com.finance.model.User;
import com.finance.model.Budget;
import com.finance.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;

public class BudgetServiceTest {
    private BudgetService budgetService;
    private User testUser;

    @BeforeEach
    void setUp() {
        budgetService = new BudgetService();
        testUser = new User("testuser", "password");
        budgetService.setCurrentUser(testUser);
    }

    @Test
    void testSetBudget() {
        boolean result = budgetService.setBudget("Еда", 5000.0);
        assertTrue(result);

        Budget budget = budgetService.getBudget("Еда");
        assertNotNull(budget);
        assertEquals(5000.0, budget.getLimit());
        assertEquals("Еда", budget.getCategory());
    }

    @Test
    void testSetBudgetInvalidCategory() {
        boolean result = budgetService.setBudget("InvalidCategory", 1000.0);
        assertFalse(result);
    }

    @Test
    void testSetBudgetNegativeLimit() {
        boolean result = budgetService.setBudget("Еда", -100.0);
        assertFalse(result);
    }

    @Test
    void testUpdateBudget() {
        budgetService.setBudget("Еда", 3000.0);
        boolean result = budgetService.updateBudget("Еда", 4000.0);
        assertTrue(result);
        assertEquals(4000.0, budgetService.getBudget("Еда").getLimit());
    }

    @Test
    void testUpdateNonExistentBudget() {
        boolean result = budgetService.updateBudget("Несуществующая", 1000.0);
        assertFalse(result);
    }

    @Test
    void testRemoveBudget() {
        budgetService.setBudget("Еда", 1000.0);
        boolean result = budgetService.removeBudget("Еда");
        assertTrue(result);
        assertNull(budgetService.getBudget("Еда"));
    }

    @Test
    void testRemoveNonExistentBudget() {
        boolean result = budgetService.removeBudget("Несуществующая");
        assertFalse(result);
    }

    @Test
    void testGetAllBudgets() {
        budgetService.setBudget("Еда", 1000.0);
        budgetService.setBudget("Развлечения", 2000.0);

        Map<String, Budget> budgets = budgetService.getAllBudgets();
        assertEquals(2, budgets.size());
        assertTrue(budgets.containsKey("Еда"));
        assertTrue(budgets.containsKey("Развлечения"));
    }

    @Test
    void testGetBudgetStatus() {
        budgetService.setBudget("Еда", 1000.0);

        // Добавим расходы
        testUser.getWallet().getTransactions().add(
                new Transaction(Transaction.Type.EXPENSE, "Еда", 300.0, "Обед")
        );

        Map<String, Double> status = budgetService.getBudgetStatus();
        assertTrue(status.containsKey("Еда"));
        assertEquals(700.0, status.get("Еда"));
    }

    @Test
    void testGetExceededBudgets() {
        budgetService.setBudget("Еда", 500.0);

        // Добавим расходы, превышающие бюджет
        testUser.getWallet().getTransactions().add(
                new Transaction(Transaction.Type.EXPENSE, "Еда", 600.0, "Дорогой ужин")
        );

        List<String> exceeded = budgetService.getExceededBudgets();
        assertEquals(1, exceeded.size());
        assertEquals("Еда", exceeded.get(0));
    }

    @Test
    void testGetNearlyExceededBudgets() {
        budgetService.setBudget("Еда", 1000.0);

        // Добавим расходы на 850 (85% от бюджета)
        testUser.getWallet().getTransactions().add(
                new Transaction(Transaction.Type.EXPENSE, "Еда", 850.0, "Продукты")
        );

        List<String> nearlyExceeded = budgetService.getNearlyExceededBudgets(80);
        assertEquals(1, nearlyExceeded.size());
        assertEquals("Еда", nearlyExceeded.get(0));
    }

    @Test
    void testGetTotalBudgetLimit() {
        budgetService.setBudget("Еда", 1000.0);
        budgetService.setBudget("Развлечения", 2000.0);

        double totalLimit = budgetService.getTotalBudgetLimit();
        assertEquals(3000.0, totalLimit);
    }

    @Test
    void testGetTotalBudgetSpent() {
        budgetService.setBudget("Еда", 1000.0);

        testUser.getWallet().getTransactions().add(
                new Transaction(Transaction.Type.EXPENSE, "Еда", 300.0, "Обед")
        );
        testUser.getWallet().getTransactions().add(
                new Transaction(Transaction.Type.EXPENSE, "Еда", 200.0, "Ужин")
        );

        double totalSpent = budgetService.getTotalBudgetSpent();
        assertEquals(500.0, totalSpent);
    }

    @Test
    void testGetDetailedBudgetStatus() {
        budgetService.setBudget("Еда", 1000.0);
        testUser.getWallet().getTransactions().add(
                new Transaction(Transaction.Type.EXPENSE, "Еда", 750.0, "Продукты")
        );

        Map<String, Map<String, Double>> detailedStatus = budgetService.getDetailedBudgetStatus();
        assertTrue(detailedStatus.containsKey("Еда"));

        Map<String, Double> foodStatus = detailedStatus.get("Еда");
        assertEquals(1000.0, foodStatus.get("limit"));
        assertEquals(750.0, foodStatus.get("spent"));
        assertEquals(250.0, foodStatus.get("remaining"));
        assertEquals(75.0, foodStatus.get("usagePercentage"));
    }

    @Test
    void testGetAvailableBudgetCategories() {
        List<String> categories = budgetService.getAvailableBudgetCategories();
        assertFalse(categories.isEmpty());
        assertTrue(categories.contains("Еда"));
        assertTrue(categories.contains("Развлечения"));
    }
}