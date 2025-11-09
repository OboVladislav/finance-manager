package com.finance.service;

import com.finance.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import java.io.File;

public class IntegrationTest {
    private AuthService authService;
    private WalletService walletService;
    private BudgetService budgetService;
    private TransactionService transactionService;
    private static final String TEST_DATA_DIR = "data";

    @BeforeEach
    void setUp() {
        cleanupTestData();
        authService = new AuthService();
        walletService = new WalletService();
        budgetService = new BudgetService();
        transactionService = new TransactionService();
    }

    @AfterEach
    void tearDown() {
        cleanupTestData();
    }

    private void cleanupTestData() {
        File dataDir = new File(TEST_DATA_DIR);
        if (dataDir.exists()) {
            File[] files = dataDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.getName().endsWith(".dat")) {
                        file.delete();
                    }
                }
            }
        }
    }

    @Test
    void testCompleteWorkflow() {
        // 1. Регистрация и вход
        authService.register("integrationuser", "password");
        assertTrue(authService.login("integrationuser", "password"));

        User user = authService.getCurrentUser();

        // 2. Настройка сервисов
        walletService.setCurrentUser(user);
        budgetService.setCurrentUser(user);
        transactionService.setCurrentUser(user);

        // 3. Добавление доходов
        walletService.addIncome("Зарплата", 50000.0, "Основная зарплата");
        walletService.addIncome("Бонус", 10000.0, "Квартальный бонус");

        // 4. Установка бюджетов
        budgetService.setBudget("Еда", 15000.0);
        budgetService.setBudget("Развлечения", 5000.0);

        // 5. Добавление расходов
        walletService.addExpense("Еда", 8000.0, "Продукты на месяц");
        walletService.addExpense("Еда", 3000.0, "Рестораны");
        walletService.addExpense("Развлечения", 2000.0, "Кино");

        // 6. Проверка баланса
        assertEquals(60000.0, transactionService.getTotalIncome());
        assertEquals(13000.0, transactionService.getTotalExpenses());
        assertEquals(47000.0, transactionService.getBalance());

        // 7. Проверка статуса бюджетов
        Map<String, Double> budgetStatus = budgetService.getBudgetStatus();
        assertEquals(4000.0, budgetStatus.get("Еда")); // 15000 - 11000
        assertEquals(3000.0, budgetStatus.get("Развлечения")); // 5000 - 2000

        // 8. Проверка что нет превышенных бюджетов
        assertTrue(budgetService.getExceededBudgets().isEmpty());
    }

    @Test
    void testBudgetExceedanceScenario() {
        authService.register("budgetuser", "password");
        authService.login("budgetuser", "password");

        User user = authService.getCurrentUser();
        walletService.setCurrentUser(user);
        budgetService.setCurrentUser(user);

        // Устанавливаем маленький бюджет
        budgetService.setBudget("Еда", 1000.0);

        // Добавляем расходы, превышающие бюджет
        walletService.addExpense("Еда", 1200.0, "Дорогой ужин");

        // Проверяем что бюджет превышен
        assertFalse(budgetService.getExceededBudgets().isEmpty());
        assertEquals("Еда", budgetService.getExceededBudgets().get(0));
    }
}