package com.finance.service;

import com.finance.model.User;
import com.finance.model.Budget;
import com.finance.model.Transaction;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class BudgetService {
    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public boolean setBudget(String category, double limit) {
        if (currentUser == null || limit < 0) {
            return false;
        }

        // Проверяем, что категория существует и это категория расходов
        if (!isValidExpenseCategory(category)) {
            return false;
        }

        Budget budget = new Budget(category, limit);
        currentUser.getWallet().getBudgets().put(category, budget);
        return true;
    }

    private boolean isValidExpenseCategory(String category) {
        // Только категории расходов могут иметь бюджет
        String[] expenseCategories = {
                "Еда", "Развлечения", "Коммунальные услуги",
                "Транспорт", "Такси", "Прочие расходы"
        };

        for (String expenseCategory : expenseCategories) {
            if (expenseCategory.equals(category)) {
                return true;
            }
        }
        return false;
    }

    public boolean updateBudget(String category, double newLimit) {
        if (currentUser == null || newLimit < 0 || !currentUser.getWallet().getBudgets().containsKey(category)) {
            return false;
        }

        Budget budget = currentUser.getWallet().getBudgets().get(category);
        budget.setLimit(newLimit);
        return true;
    }

    public boolean removeBudget(String category) {
        if (currentUser == null) {
            return false;
        }
        return currentUser.getWallet().getBudgets().remove(category) != null;
    }

    public Map<String, Budget> getAllBudgets() {
        return currentUser != null ? currentUser.getWallet().getBudgets() : new HashMap<>();
    }

    public Budget getBudget(String category) {
        return currentUser != null ? currentUser.getWallet().getBudgets().get(category) : null;
    }

    public Map<String, Double> getBudgetStatus() {
        Map<String, Double> status = new HashMap<>();
        if (currentUser == null) return status;

        for (Map.Entry<String, Budget> entry : currentUser.getWallet().getBudgets().entrySet()) {
            String category = entry.getKey();
            Budget budget = entry.getValue();
            double spent = getExpensesByCategory(category);
            double remaining = budget.getLimit() - spent;
            status.put(category, remaining);
        }
        return status;
    }

    public Map<String, Map<String, Double>> getDetailedBudgetStatus() {
        Map<String, Map<String, Double>> detailedStatus = new HashMap<>();
        if (currentUser == null) return detailedStatus;

        for (Map.Entry<String, Budget> entry : currentUser.getWallet().getBudgets().entrySet()) {
            String category = entry.getKey();
            Budget budget = entry.getValue();
            double spent = getExpensesByCategory(category);
            double remaining = budget.getLimit() - spent;
            double usagePercentage = budget.getLimit() > 0 ? (spent / budget.getLimit()) * 100 : 0;

            Map<String, Double> categoryStatus = new HashMap<>();
            categoryStatus.put("limit", budget.getLimit());
            categoryStatus.put("spent", spent);
            categoryStatus.put("remaining", remaining);
            categoryStatus.put("usagePercentage", usagePercentage);

            detailedStatus.put(category, categoryStatus);
        }
        return detailedStatus;
    }

    public List<String> getExceededBudgets() {
        return getBudgetStatus().entrySet().stream()
                .filter(entry -> entry.getValue() < 0)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    public List<String> getNearlyExceededBudgets(double thresholdPercentage) {
        Map<String, Map<String, Double>> detailedStatus = getDetailedBudgetStatus();
        return detailedStatus.entrySet().stream()
                .filter(entry -> {
                    double usagePercentage = entry.getValue().get("usagePercentage");
                    return usagePercentage >= thresholdPercentage && usagePercentage < 100;
                })
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    public double getTotalBudgetLimit() {
        if (currentUser == null) return 0.0;
        return currentUser.getWallet().getBudgets().values().stream()
                .mapToDouble(Budget::getLimit)
                .sum();
    }

    public double getTotalBudgetSpent() {
        if (currentUser == null) return 0.0;
        return currentUser.getWallet().getBudgets().keySet().stream()
                .mapToDouble(this::getExpensesByCategory)
                .sum();
    }

    public double getBudgetSpentForCategory(String category) {
        return getExpensesByCategory(category);
    }

    public List<String> getAvailableBudgetCategories() {
        return List.of("Еда", "Развлечения", "Коммунальные услуги", "Транспорт", "Такси", "Прочие расходы");
    }

    public String getBudgetCategoriesInfo() {
        return "Доступные категории для бюджета: Еда, Развлечения, Коммунальные услуги, Транспорт, Такси, Прочие расходы";
    }

    private double getExpensesByCategory(String category) {
        if (currentUser == null) return 0.0;
        return currentUser.getWallet().getTransactions().stream()
                .filter(t -> t.getType() == Transaction.Type.EXPENSE && t.getCategory().equals(category))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public void checkBudgetAlerts() {
        if (currentUser == null) return;

        // Проверка превышенных бюджетов
        List<String> exceededBudgets = getExceededBudgets();
        if (!exceededBudgets.isEmpty()) {
            System.out.println("🚨 ПРЕДУПРЕЖДЕНИЕ: Превышены бюджеты по категориям:");
            for (String category : exceededBudgets) {
                Budget budget = getBudget(category);
                double spent = getExpensesByCategory(category);
                if (budget != null) {
                    System.out.printf("   %s: Лимит %,.2f, Потрачено %,.2f, Превышение %,.2f\n",
                            category, budget.getLimit(), spent, Math.abs(budget.getLimit() - spent));
                }
            }
        }

        // Проверка почти превышенных бюджетов (80%)
        List<String> nearlyExceeded = getNearlyExceededBudgets(80);
        if (!nearlyExceeded.isEmpty()) {
            System.out.println("💡 ВНИМАНИЕ: Бюджеты почти исчерпаны (более 80%):");
            for (String category : nearlyExceeded) {
                Map<String, Double> status = getDetailedBudgetStatus().get(category);
                if (status != null) {
                    System.out.printf("   %s: Использовано %.1f%%, Осталось %,.2f\n",
                            category, status.get("usagePercentage"), status.get("remaining"));
                }
            }
        }
    }
}