package com.finance.service;

import com.finance.model.User;
import com.finance.storage.DataStorage;
import java.util.Map;
import java.util.HashMap;

public class AuthService {
    private Map<String, User> users;
    private User currentUser;
    private DataStorage dataStorage;

    public AuthService() {
        this.users = new HashMap<>();
        this.currentUser = null; // Явно инициализируем как null
        this.dataStorage = new DataStorage();
        loadUsers();
    }

    private void loadUsers() {
        // Загрузка пользователей из файла
        Map<String, User> loadedUsers = dataStorage.loadUsers();
        if (loadedUsers != null) {
            users = loadedUsers;
        }
    }

    public boolean register(String username, String password) {
        if (username == null || username.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
            return false;
        }

        if (users.containsKey(username)) {
            return false;
        }
        User user = new User(username, password);
        users.put(username, user);
        dataStorage.saveUsers(users);
        return true;
    }

    public boolean login(String username, String password) {
        if (username == null || password == null) {
            return false;
        }

        User user = users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            currentUser = user;
            // Загрузка данных кошелька пользователя
            dataStorage.loadWalletData(currentUser);
            return true;
        }
        return false;
    }

    public void logout() {
        if (currentUser != null) {
            dataStorage.saveWalletData(currentUser);
            currentUser = null; // Явно устанавливаем в null
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}