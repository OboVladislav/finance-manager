package com.finance.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;

public class AuthServiceTest {
    private AuthService authService;
    private static final String TEST_DATA_DIR = "data";

    @BeforeEach
    void setUp() {
        // Очищаем данные перед каждым тестом
        cleanupTestData();
        authService = new AuthService();
    }

    @AfterEach
    void tearDown() {
        // Очищаем данные после каждого теста
        cleanupTestData();
    }

    private void cleanupTestData() {
        // Удаляем тестовые файлы данных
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
    void testSuccessfulRegistration() {
        boolean result = authService.register("newuser", "password123");
        assertTrue(result);
        assertTrue(authService.login("newuser", "password123"));
    }

    @Test
    void testDuplicateRegistration() {
        authService.register("user1", "pass1");
        boolean result = authService.register("user1", "pass2");
        assertFalse(result);
    }

    @Test
    void testSuccessfulLogin() {
        authService.register("testuser", "testpass");
        boolean result = authService.login("testuser", "testpass");
        assertTrue(result);
        assertNotNull(authService.getCurrentUser());
        assertEquals("testuser", authService.getCurrentUser().getUsername());
    }

    @Test
    void testFailedLoginWrongPassword() {
        authService.register("user", "correctpass");
        boolean result = authService.login("user", "wrongpass");
        assertFalse(result);
        assertNull(authService.getCurrentUser());
    }

    @Test
    void testFailedLoginNonExistentUser() {
        boolean result = authService.login("nonexistent", "password");
        assertFalse(result);
    }

    @Test
    void testLogout() {
        authService.register("user", "pass");
        authService.login("user", "pass");

        // Проверяем, что пользователь вошел
        assertTrue(authService.isLoggedIn());
        assertNotNull(authService.getCurrentUser());

        // Выполняем выход
        authService.logout();

        // Проверяем, что пользователь вышел
        assertFalse(authService.isLoggedIn());
        assertNull(authService.getCurrentUser());
    }

    @Test
    void testIsLoggedIn() {
        // Изначально пользователь не должен быть авторизован
        assertFalse(authService.isLoggedIn());

        // Регистрируем и входим
        authService.register("user", "pass");
        authService.login("user", "pass");

        // Теперь должен быть авторизован
        assertTrue(authService.isLoggedIn());

        // После выхода - снова не авторизован
        authService.logout();
        assertFalse(authService.isLoggedIn());
    }

    @Test
    void testMultipleUsers() {
        // Регистрируем нескольких пользователей
        assertTrue(authService.register("user1", "pass1"));
        assertTrue(authService.register("user2", "pass2"));
        assertTrue(authService.register("user3", "pass3"));

        // Проверяем вход для каждого
        assertTrue(authService.login("user1", "pass1"));
        assertEquals("user1", authService.getCurrentUser().getUsername());
        authService.logout();

        assertTrue(authService.login("user2", "pass2"));
        assertEquals("user2", authService.getCurrentUser().getUsername());
        authService.logout();

        assertTrue(authService.login("user3", "pass3"));
        assertEquals("user3", authService.getCurrentUser().getUsername());
    }

    @Test
    void testCaseSensitiveLogin() {
        authService.register("User", "pass");

        // Логин должен быть чувствителен к регистру
        assertFalse(authService.login("user", "pass")); // разный регистр
        assertTrue(authService.login("User", "pass"));  // одинаковый регистр
    }

    @Test
    void testEmptyCredentials() {
        // Пустые логин/пароль не должны приниматься
        assertFalse(authService.register("", "pass"));
        assertFalse(authService.register("user", ""));
        assertFalse(authService.register("", ""));

        // Пустой вход должен возвращать false
        assertFalse(authService.login("", "pass"));
        assertFalse(authService.login("user", ""));
        assertFalse(authService.login("", ""));
    }
}