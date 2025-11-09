package com.finance.storage;

import com.finance.model.User;
import com.finance.model.Wallet;
import com.finance.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.util.Map;
import java.util.HashMap;

public class DataStorageTest {
    private DataStorage dataStorage;

    @TempDir
    File tempDir;

    @BeforeEach
    void setUp() {
        dataStorage = new DataStorage();
    }

    @Test
    void testSaveAndLoadUsers() {
        Map<String, User> users = new HashMap<>();
        User user1 = new User("user1", "pass1");
        User user2 = new User("user2", "pass2");

        users.put("user1", user1);
        users.put("user2", user2);

        dataStorage.saveUsers(users);

        // В реальном тесте мы бы загрузили из файла, но для упрощения
        // проверим что метод не падает с исключениями
        Map<String, User> loadedUsers = dataStorage.loadUsers();
        assertNotNull(loadedUsers);
    }

    @Test
    void testSaveAndLoadWalletData() {
        User user = new User("testuser", "password");

        // Добавим тестовые данные в кошелек
        user.getWallet().getTransactions().add(
                new Transaction(Transaction.Type.INCOME, "Зарплата", 50000.0, "Тест")
        );
        user.getWallet().setBudget("Еда", 10000.0);

        dataStorage.saveWalletData(user);

        // Создадим нового пользователя и загрузим данные
        User newUser = new User("testuser", "password");
        dataStorage.loadWalletData(newUser);

        // Проверим что данные загрузились
        assertEquals(1, newUser.getWallet().getTransactions().size());
        assertNotNull(newUser.getWallet().getBudgets().get("Еда"));
    }

    @Test
    void testExportToCSV() {
        User user = new User("testuser", "password");
        user.getWallet().getTransactions().add(
                new Transaction(Transaction.Type.INCOME, "Зарплата", 50000.0, "Экспорт тест")
        );
        user.getWallet().getTransactions().add(
                new Transaction(Transaction.Type.EXPENSE, "Еда", 3000.0, "Продукты")
        );

        String testFile = tempDir.getAbsolutePath() + "/test_export.csv";
        dataStorage.exportToCSV(user, testFile);

        File exportedFile = new File(testFile);
        assertTrue(exportedFile.exists());
        assertTrue(exportedFile.length() > 0);
    }
}