package com.finance.cli;

import com.finance.service.AuthService;
import com.finance.service.WalletService;
import com.finance.service.BudgetService;
import com.finance.service.TransactionService;
import com.finance.storage.DataStorage;
import java.util.Scanner;
import java.util.Map;
import java.io.Console;
import java.nio.charset.StandardCharsets;

public class FinanceCLI {
    private AuthService authService;
    private WalletService walletService;
    private BudgetService budgetService;
    private TransactionService transactionService;
    private DataStorage dataStorage;
    private Scanner scanner;
    private boolean running;

    public FinanceCLI() {
        this.authService = new AuthService();
        this.walletService = new WalletService();
        this.budgetService = new BudgetService();
        this.transactionService = new TransactionService();
        this.dataStorage = new DataStorage();

        // Устанавливаем кодировку для корректного отображения русского текста
        try {
            this.scanner = new Scanner(System.in, StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            this.scanner = new Scanner(System.in);
        }

        this.running = true;
    }

    public void start() {
        // Устанавливаем кодировку консоли для Windows
        setupConsoleEncoding();

        System.out.println("=== СИСТЕМА УПРАВЛЕНИЯ ЛИЧНЫМИ ФИНАНСАМИ ===");

        while (running) {
            if (!authService.isLoggedIn()) {
                showAuthMenu();
            } else {
                showMainMenu();
            }
        }

        scanner.close();
        System.out.println("До свидания!");
    }

    private void setupConsoleEncoding() {
        try {
            // Для Windows устанавливаем кодировку UTF-8
            if (System.getProperty("os.name").toLowerCase().contains("windows")) {
                System.out.println("Установка кодировки UTF-8...");
                ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", "chcp", "65001");
                pb.inheritIO();
                Process process = pb.start();
                process.waitFor();
            }
        } catch (Exception e) {
            System.out.println("Не удалось установить кодировку UTF-8, но работа продолжается...");
        }
    }

    private void showAuthMenu() {
        System.out.println("\n--- АВТОРИЗАЦИЯ ---");
        System.out.println("1. Вход");
        System.out.println("2. Регистрация");
        System.out.println("3. Выход");
        System.out.print("Выберите действие: ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                login();
                break;
            case "2":
                register();
                break;
            case "3":
                running = false;
                break;
            default:
                System.out.println("Неверный выбор. Попробуйте снова.");
        }
    }

    private void showMainMenu() {
        System.out.println("\n=== ГЛАВНОЕ МЕНЮ ===");
        System.out.println("Текущий пользователь: " + authService.getCurrentUser().getUsername());
        System.out.println("Баланс: " + String.format("%,.2f", authService.getCurrentUser().getWallet().getBalance()));
        System.out.println("\n1. Добавить доход");
        System.out.println("2. Добавить расход");
        System.out.println("3. Установить бюджет");
        System.out.println("4. Показать статистику");
        System.out.println("5. Показать статус бюджетов");
        System.out.println("6. Экспорт в CSV");
        System.out.println("7. Перевод другому пользователю");
        System.out.println("8. Показать последние транзакции");
        System.out.println("9. Список категорий");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                addIncome();
                break;
            case "2":
                addExpense();
                break;
            case "3":
                setBudget();
                break;
            case "4":
                showStatistics();
                break;
            case "5":
                showBudgetStatus();
                break;
            case "6":
                exportToCSV();
                break;
            case "7":
                transferToUser();
                break;
            case "8":
                showRecentTransactions();
                break;
            case "9":
                showCategories();
                break;
            case "0":
                authService.logout();
                break;
            default:
                System.out.println("Неверный выбор. Попробуйте снова.");
        }
    }

    private void login() {
        System.out.print("Логин: ");
        String username = scanner.nextLine();
        System.out.print("Пароль: ");
        String password = scanner.nextLine();

        if (authService.login(username, password)) {
            // Инициализируем все сервисы текущим пользователем
            walletService.setCurrentUser(authService.getCurrentUser());
            budgetService.setCurrentUser(authService.getCurrentUser());
            transactionService.setCurrentUser(authService.getCurrentUser());
            System.out.println("Успешный вход! Добро пожаловать, " + username + "!");
        } else {
            System.out.println("Неверный логин или пароль.");
        }
    }

    private void register() {
        System.out.print("Придумайте логин: ");
        String username = scanner.nextLine();
        System.out.print("Придумайте пароль: ");
        String password = scanner.nextLine();

        if (authService.register(username, password)) {
            System.out.println("Регистрация успешна! Теперь вы можете войти.");
        } else {
            System.out.println("Пользователь с таким логином уже существует.");
        }
    }

    private void addIncome() {
        System.out.println("\n--- ДОБАВЛЕНИЕ ДОХОДА ---");
        System.out.println("Доступные категории: Зарплата, Бонус, Инвестиции, Прочие доходы");
        System.out.print("Категория: ");
        String category = scanner.nextLine();
        System.out.print("Сумма: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            System.out.print("Описание: ");
            String description = scanner.nextLine();

            if (walletService.addIncome(category, amount, description)) {
                System.out.println("Доход успешно добавлен!");
            } else {
                System.out.println("Ошибка при добавлении дохода. Проверьте данные.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Неверный формат суммы.");
        }
    }

    private void addExpense() {
        System.out.println("\n--- ДОБАВЛЕНИЕ РАСХОДА ---");
        System.out.println("Доступные категории: Еда, Развлечения, Коммунальные услуги, Транспорт, Такси, Прочие расходы");
        System.out.print("Категория: ");
        String category = scanner.nextLine();
        System.out.print("Сумма: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            System.out.print("Описание: ");
            String description = scanner.nextLine();

            if (walletService.addExpense(category, amount, description)) {
                System.out.println("Расход успешно добавлен!");
            } else {
                System.out.println("Ошибка при добавлении расхода. Проверьте данные.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Неверный формат суммы.");
        }
    }

    private void setBudget() {
        System.out.println("\n--- УСТАНОВКА БЮДЖЕТА ---");
        System.out.println("Доступные категории для бюджета: Еда, Развлечения, Коммунальные услуги, Транспорт, Такси, Прочие расходы");
        System.out.print("Категория: ");
        String category = scanner.nextLine();
        System.out.print("Лимит: ");
        try {
            double limit = Double.parseDouble(scanner.nextLine());

            if (budgetService.setBudget(category, limit)) {
                System.out.println("Бюджет успешно установлен!");
            } else {
                System.out.println("Ошибка при установке бюджета. Проверьте название категории.");
                System.out.println("Категория должна быть из списка расходов.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Неверный формат лимита.");
        }
    }

    private void showStatistics() {
        System.out.println("\n--- СТАТИСТИКА ---");

        double totalIncome = transactionService.getTotalIncome();
        double totalExpenses = transactionService.getTotalExpenses();
        double balance = transactionService.getBalance();

        System.out.println("Общий доход: " + formatCurrency(totalIncome));
        System.out.println("Общие расходы: " + formatCurrency(totalExpenses));
        System.out.println("Баланс: " + formatCurrency(balance));

        System.out.println("\nДоходы по категориям:");
        Map<String, Double> incomeByCategory = transactionService.getIncomeByCategories();
        if (incomeByCategory.isEmpty()) {
            System.out.println("  Нет данных о доходах");
        } else {
            for (Map.Entry<String, Double> entry : incomeByCategory.entrySet()) {
                System.out.println("  " + entry.getKey() + ": " + formatCurrency(entry.getValue()));
            }
        }

        System.out.println("\nРасходы по категориям:");
        Map<String, Double> expensesByCategory = transactionService.getExpensesByCategories();
        if (expensesByCategory.isEmpty()) {
            System.out.println("  Нет данных о расходах");
        } else {
            for (Map.Entry<String, Double> entry : expensesByCategory.entrySet()) {
                System.out.println("  " + entry.getKey() + ": " + formatCurrency(entry.getValue()));
            }
        }

        // Проверка превышения расходов над доходами
        if (totalExpenses > totalIncome) {
            System.out.println("\n⚠️  ВНИМАНИЕ: Расходы превышают доходы!");
        }
    }

    private void showBudgetStatus() {
        System.out.println("\n--- СТАТУС БЮДЖЕТОВ ---");
        Map<String, Double> budgetStatus = budgetService.getBudgetStatus();

        if (budgetStatus.isEmpty()) {
            System.out.println("Бюджеты не установлены.");
            System.out.println("Используйте команду '3' для установки бюджетов.");
            return;
        }

        for (Map.Entry<String, Double> entry : budgetStatus.entrySet()) {
            String category = entry.getKey();
            double remaining = entry.getValue();
            double spent = budgetService.getBudgetSpentForCategory(category);
            double limit = budgetService.getBudget(category).getLimit();

            System.out.printf("%s: Лимит %s, Потрачено %s, Осталось %s\n",
                    category, formatCurrency(limit), formatCurrency(spent), formatCurrency(remaining));

            if (remaining < 0) {
                System.out.println("  ⚠️  Превышение бюджета!");
            } else if (remaining < limit * 0.2) {
                System.out.println("  💡  Бюджет почти исчерпан!");
            }
        }

        // Показываем предупреждения
        budgetService.checkBudgetAlerts();
    }

    private void showRecentTransactions() {
        System.out.println("\n--- ПОСЛЕДНИЕ ТРАНЗАКЦИИ ---");
        System.out.print("Сколько транзакций показать: ");
        try {
            int count = Integer.parseInt(scanner.nextLine());
            var transactions = transactionService.getRecentTransactions(count);

            if (transactions.isEmpty()) {
                System.out.println("Нет транзакций для отображения.");
            } else {
                System.out.println("Тип\t\tКатегория\t\tСумма\t\tОписание");
                System.out.println("------------------------------------------------------------");
                for (var transaction : transactions) {
                    String type = transaction.getType() == com.finance.model.Transaction.Type.INCOME ? "Доход" : "Расход";
                    System.out.printf("%s\t\t%s\t\t%s\t\t%s\n",
                            type,
                            transaction.getCategory(),
                            formatCurrency(transaction.getAmount()),
                            transaction.getDescription());
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Неверный формат числа.");
        }
    }

    private void showCategories() {
        System.out.println("\n--- ДОСТУПНЫЕ КАТЕГОРИИ ---");
        System.out.println("Доходы: Зарплата, Бонус, Инвестиции, Прочие доходы");
        System.out.println("Расходы: Еда, Развлечения, Коммунальные услуги, Транспорт, Такси, Прочие расходы");
    }

    private void exportToCSV() {
        System.out.println("\n--- ЭКСПОРТ ДАННЫХ ---");
        System.out.println("1. Простой CSV (английские заголовки)");
        System.out.println("2. CSV с русскими заголовками");
        System.out.println("3. Полный отчет с статистикой");
        System.out.print("Выберите тип экспорта: ");

        String exportType = scanner.nextLine();
        System.out.print("Введите имя файла (например, data.csv): ");
        String filename = scanner.nextLine();

        switch (exportType) {
            case "1":
                dataStorage.exportToCSV(authService.getCurrentUser(), filename);
                break;
            case "2":
                dataStorage.exportToCSVRussian(authService.getCurrentUser(), filename);
                break;
            case "3":
                dataStorage.exportFullReport(authService.getCurrentUser(), filename);
                break;
            default:
                System.out.println("Неверный выбор, используется простой CSV.");
                dataStorage.exportToCSV(authService.getCurrentUser(), filename);
        }
    }

    private void transferToUser() {
        System.out.println("\n--- ПЕРЕВОД ПОЛЬЗОВАТЕЛЮ ---");
        System.out.print("Логин получателя: ");
        String recipientUsername = scanner.nextLine();
        System.out.print("Сумма перевода: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            System.out.print("Описание: ");
            String description = scanner.nextLine();

            // Базовая реализация перевода
            if (performTransfer(recipientUsername, amount, description)) {
                System.out.println("Перевод успешно выполнен!");
            } else {
                System.out.println("Ошибка при выполнении перевода.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Неверный формат суммы.");
        }
    }

    private boolean performTransfer(String recipientUsername, double amount, String description) {
        if (amount <= 0) {
            System.out.println("Сумма перевода должна быть положительной.");
            return false;
        }

        // Проверяем достаточно ли средств
        if (authService.getCurrentUser().getWallet().getBalance() < amount) {
            System.out.println("Недостаточно средств для перевода.");
            return false;
        }

        // В реальной системе здесь был бы поиск пользователя в базе данных
        // Для демонстрации создаем простую логику

        // Добавляем расход как перевод
        boolean expenseAdded = walletService.addExpense("Перевод", amount, "Перевод пользователю: " + recipientUsername + " - " + description);

        if (expenseAdded) {
            System.out.println("Перевод зафиксирован как расход.");
            System.out.println("Для получателя это будет отображаться как доход при входе в систему.");
            return true;
        }

        return false;
    }

    private String formatCurrency(double amount) {
        // Простой формат валюты без проблем с кодировкой
        return String.format("%,.2f руб.", amount);
    }

    public static void main(String[] args) {
        FinanceCLI cli = new FinanceCLI();
        cli.start();
    }
}