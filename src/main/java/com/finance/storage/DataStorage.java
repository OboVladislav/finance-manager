package com.finance.storage;

import com.finance.model.User;
import com.finance.model.Wallet;
import com.finance.model.Transaction;
import com.finance.model.Budget;
import java.io.*;
import java.util.Map;
import java.util.HashMap;
import java.nio.charset.StandardCharsets;

public class DataStorage {
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + "/users.dat";

    public DataStorage() {
        // Создаем директорию для данных, если она не существует
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
    }

    public void saveUsers(Map<String, User> users) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS_FILE))) {
            oos.writeObject(users);
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении пользователей: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, User> loadUsers() {
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            return new HashMap<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USERS_FILE))) {
            return (Map<String, User>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ошибка при загрузке пользователей: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public void saveWalletData(User user) {
        String userDataFile = DATA_DIR + "/" + user.getUsername() + "_wallet.dat";
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(userDataFile))) {
            oos.writeObject(user.getWallet());
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении данных кошелька: " + e.getMessage());
        }
    }

    public void loadWalletData(User user) {
        String userDataFile = DATA_DIR + "/" + user.getUsername() + "_wallet.dat";
        File file = new File(userDataFile);
        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(userDataFile))) {
            Wallet wallet = (Wallet) ois.readObject();
            user.setWallet(wallet);
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ошибка при загрузке данных кошелька: " + e.getMessage());
        }
    }

    public void exportToCSV(User user, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename, StandardCharsets.UTF_8))) {
            // Записываем BOM для корректного отображения в Excel
            writer.write('\uFEFF');

            // Заголовок таблицы
            writer.println("Type,Category,Amount,Description,Date");

            // Данные транзакций
            for (Transaction transaction : user.getWallet().getTransactions()) {
                String type = transaction.getType() == Transaction.Type.INCOME ? "Income" : "Expense";
                String category = transaction.getCategory();
                double amount = transaction.getAmount();
                String description = transaction.getDescription();
                String date = transaction.getDate().toString();

                // Экранируем специальные символы в CSV
                category = escapeCsvField(category);
                description = escapeCsvField(description);

                writer.printf("%s,%s,%.2f,%s,%s%n",
                        type, category, amount, description, date);
            }

            System.out.println("Данные экспортированы в файл: " + filename);
            System.out.println("Кодировка: UTF-8");

        } catch (IOException e) {
            System.out.println("Ошибка при экспорте в CSV: " + e.getMessage());
        }
    }

    // Альтернативный метод экспорта с русскими заголовками (для продвинутых текстовых редакторов)
    public void exportToCSVRussian(User user, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename, StandardCharsets.UTF_8))) {
            // Записываем BOM для корректного отображения в Excel
            writer.write('\uFEFF');

            // Заголовок таблицы на русском
            writer.println("Тип,Категория,Сумма,Описание,Дата");

            // Данные транзакций
            for (Transaction transaction : user.getWallet().getTransactions()) {
                String type = transaction.getType() == Transaction.Type.INCOME ? "Доход" : "Расход";
                String category = transaction.getCategory();
                double amount = transaction.getAmount();
                String description = transaction.getDescription();
                String date = transaction.getDate().toString();

                // Экранируем специальные символы в CSV
                category = escapeCsvField(category);
                description = escapeCsvField(description);
                type = escapeCsvField(type);

                writer.printf("%s,%s,%.2f,%s,%s%n",
                        type, category, amount, description, date);
            }

            System.out.println("Данные экспортированы в файл: " + filename);
            System.out.println("Кодировка: UTF-8 с русскими заголовками");

        } catch (IOException e) {
            System.out.println("Ошибка при экспорте в CSV: " + e.getMessage());
        }
    }

    // Метод для экранирования полей CSV
    private String escapeCsvField(String field) {
        if (field == null) {
            return "";
        }

        // Если поле содержит запятые, кавычки или переносы строк, заключаем в кавычки
        if (field.contains(",") || field.contains("\"") || field.contains("\n") || field.contains("\r")) {
            // Экранируем кавычки путем их удвоения
            field = field.replace("\"", "\"\"");
            // Заключаем в кавычки
            field = "\"" + field + "\"";
        }

        return field;
    }

    // Улучшенный метод экспорта с настройками
    public void exportToCSVAdvanced(User user, String filename, boolean useRussianHeaders) {
        if (useRussianHeaders) {
            exportToCSVRussian(user, filename);
        } else {
            exportToCSV(user, filename);
        }
    }

    // Метод для создания отчета с дополнительной информацией
    public void exportFullReport(User user, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename, StandardCharsets.UTF_8))) {
            // Записываем BOM для корректного отображения в Excel
            writer.write('\uFEFF');

            // Заголовок отчета
            writer.println("Financial Report for User: " + user.getUsername());
            writer.println("Generated on: " + java.time.LocalDateTime.now());
            writer.println();

            // Общая статистика
            double totalIncome = user.getWallet().getTransactions().stream()
                    .filter(t -> t.getType() == Transaction.Type.INCOME)
                    .mapToDouble(Transaction::getAmount)
                    .sum();

            double totalExpenses = user.getWallet().getTransactions().stream()
                    .filter(t -> t.getType() == Transaction.Type.EXPENSE)
                    .mapToDouble(Transaction::getAmount)
                    .sum();

            writer.println("Summary:");
            writer.printf("Total Income: %.2f%n", totalIncome);
            writer.printf("Total Expenses: %.2f%n", totalExpenses);
            writer.printf("Balance: %.2f%n", (totalIncome - totalExpenses));
            writer.println();

            // Детали транзакций
            writer.println("Transaction Details:");
            writer.println("Type,Category,Amount,Description,Date");

            for (Transaction transaction : user.getWallet().getTransactions()) {
                String type = transaction.getType() == Transaction.Type.INCOME ? "Income" : "Expense";
                String category = escapeCsvField(transaction.getCategory());
                double amount = transaction.getAmount();
                String description = escapeCsvField(transaction.getDescription());
                String date = transaction.getDate().toString();

                writer.printf("%s,%s,%.2f,%s,%s%n",
                        type, category, amount, description, date);
            }

            // Статус бюджетов
            writer.println();
            writer.println("Budget Status:");
            if (!user.getWallet().getBudgets().isEmpty()) {
                writer.println("Category,Limit,Spent,Remaining");
                for (Map.Entry<String, Budget> entry : user.getWallet().getBudgets().entrySet()) {
                    String category = entry.getKey();
                    Budget budget = entry.getValue();
                    double spent = user.getWallet().getTransactions().stream()
                            .filter(t -> t.getType() == Transaction.Type.EXPENSE && t.getCategory().equals(category))
                            .mapToDouble(Transaction::getAmount)
                            .sum();
                    double remaining = budget.getLimit() - spent;

                    writer.printf("%s,%.2f,%.2f,%.2f%n",
                            escapeCsvField(category), budget.getLimit(), spent, remaining);
                }
            } else {
                writer.println("No budgets set");
            }

            System.out.println("Полный отчет экспортирован в файл: " + filename);

        } catch (IOException e) {
            System.out.println("Ошибка при экспорте отчета: " + e.getMessage());
        }
    }
}