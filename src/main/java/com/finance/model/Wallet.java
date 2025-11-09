package com.finance.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class Wallet implements Serializable {
    private static final long serialVersionUID = 1L;

    private double balance;
    private List<Transaction> transactions;
    private Map<String, Category> categories;
    private Map<String, Budget> budgets;

    public Wallet() {
        this.balance = 0.0;
        this.transactions = new ArrayList<>();
        this.categories = new HashMap<>();
        this.budgets = new HashMap<>();
        initializeDefaultCategories();
    }

    private void initializeDefaultCategories() {
        // Категории доходов
        addCategory("Зарплата", "Основная зарплата");
        addCategory("Бонус", "Премии и бонусы");
        addCategory("Инвестиции", "Доход от инвестиций");
        addCategory("Прочие доходы", "Прочие доходы");

        // Категории расходов
        addCategory("Еда", "Расходы на питание");
        addCategory("Развлечения", "Расходы на развлечения");
        addCategory("Коммунальные услуги", "Коммунальные платежи");
        addCategory("Транспорт", "Транспортные расходы");
        addCategory("Такси", "Расходы на такси");
        addCategory("Прочие расходы", "Прочие расходы");
        addCategory("Перевод", "Денежные переводы");
    }

    public void addCategory(String name, String description) {
        categories.put(name, new Category(name, description));
    }

    public boolean setBudget(String category, double limit) {
        if (limit < 0 || !categories.containsKey(category)) {
            return false;
        }
        Budget budget = new Budget(category, limit);
        budgets.put(category, budget);
        return true;
    }

    // Getters and setters
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    public List<Transaction> getTransactions() { return transactions; }
    public Map<String, Category> getCategories() { return categories; }
    public Map<String, Budget> getBudgets() { return budgets; }
}