package com.finance.service;

import com.finance.model.User;
import com.finance.model.Transaction;
import com.finance.model.Budget;

public class WalletService {
    private User currentUser;
    private BudgetService budgetService;

    public WalletService() {
        this.budgetService = new BudgetService();
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        this.budgetService.setCurrentUser(user);
    }

    public boolean addIncome(String category, double amount, String description) {
        if (currentUser == null || amount <= 0) return false;

        Transaction transaction = new Transaction(Transaction.Type.INCOME, category, amount, description);
        currentUser.getWallet().getTransactions().add(transaction);
        currentUser.getWallet().setBalance(currentUser.getWallet().getBalance() + amount);
        return true;
    }

    public boolean addExpense(String category, double amount, String description) {
        if (currentUser == null || amount <= 0) return false;

        Transaction transaction = new Transaction(Transaction.Type.EXPENSE, category, amount, description);
        currentUser.getWallet().getTransactions().add(transaction);
        currentUser.getWallet().setBalance(currentUser.getWallet().getBalance() - amount);

        // Проверка превышения бюджета
        budgetService.checkBudgetAlerts();
        checkExpensesExceedIncome();

        return true;
    }

    private void checkExpensesExceedIncome() {
        double totalIncome = getTotalIncome();
        double totalExpenses = getTotalExpenses();
        if (totalExpenses > totalIncome) {
            System.out.println("⚠️  ВНИМАНИЕ: Расходы превышают доходы!");
            System.out.println("   Доходы: " + totalIncome + ", Расходы: " + totalExpenses);
        }
    }

    public double getTotalIncome() {
        return currentUser.getWallet().getTransactions().stream()
                .filter(t -> t.getType() == Transaction.Type.INCOME)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getTotalExpenses() {
        return currentUser.getWallet().getTransactions().stream()
                .filter(t -> t.getType() == Transaction.Type.EXPENSE)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getIncomeByCategory(String category) {
        return currentUser.getWallet().getTransactions().stream()
                .filter(t -> t.getType() == Transaction.Type.INCOME && t.getCategory().equals(category))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getExpensesByCategory(String category) {
        return currentUser.getWallet().getTransactions().stream()
                .filter(t -> t.getType() == Transaction.Type.EXPENSE && t.getCategory().equals(category))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public BudgetService getBudgetService() {
        return budgetService;
    }
}