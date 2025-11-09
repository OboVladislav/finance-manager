package com.finance.service;

import com.finance.model.User;
import com.finance.model.Transaction;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.HashMap;

public class TransactionService {
    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public List<Transaction> getAllTransactions() {
        return currentUser != null ? currentUser.getWallet().getTransactions() : List.of();
    }

    public List<Transaction> getTransactionsByType(Transaction.Type type) {
        return currentUser.getWallet().getTransactions().stream()
                .filter(t -> t.getType() == type)
                .collect(Collectors.toList());
    }

    public List<Transaction> getTransactionsByCategory(String category) {
        return currentUser.getWallet().getTransactions().stream()
                .filter(t -> t.getCategory().equals(category))
                .collect(Collectors.toList());
    }

    public List<Transaction> getTransactionsByCategories(List<String> categories) {
        return currentUser.getWallet().getTransactions().stream()
                .filter(t -> categories.contains(t.getCategory()))
                .collect(Collectors.toList());
    }

    public List<Transaction> getTransactionsByDateRange(LocalDate startDate, LocalDate endDate) {
        return currentUser.getWallet().getTransactions().stream()
                .filter(t -> {
                    LocalDate transactionDate = t.getDate().toLocalDate();
                    return !transactionDate.isBefore(startDate) && !transactionDate.isAfter(endDate);
                })
                .collect(Collectors.toList());
    }

    public List<Transaction> getRecentTransactions(int count) {
        return currentUser.getWallet().getTransactions().stream()
                .sorted((t1, t2) -> t2.getDate().compareTo(t1.getDate()))
                .limit(count)
                .collect(Collectors.toList());
    }

    public Map<String, Double> getIncomeByCategories() {
        return getTransactionsByType(Transaction.Type.INCOME).stream()
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }

    public Map<String, Double> getExpensesByCategories() {
        return getTransactionsByType(Transaction.Type.EXPENSE).stream()
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }

    public double getTotalIncome() {
        return getTransactionsByType(Transaction.Type.INCOME).stream()
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getTotalExpenses() {
        return getTransactionsByType(Transaction.Type.EXPENSE).stream()
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getBalance() {
        return getTotalIncome() - getTotalExpenses();
    }

    public double getTotalByCategories(List<String> categories) {
        return getTransactionsByCategories(categories).stream()
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public Map<String, Object> getCategorySummary(String category) {
        Map<String, Object> summary = new HashMap<>();

        List<Transaction> categoryTransactions = getTransactionsByCategory(category);
        double totalAmount = categoryTransactions.stream()
                .mapToDouble(Transaction::getAmount)
                .sum();

        long transactionCount = categoryTransactions.size();
        double averageAmount = transactionCount > 0 ? totalAmount / transactionCount : 0;

        Transaction lastTransaction = categoryTransactions.stream()
                .max((t1, t2) -> t1.getDate().compareTo(t2.getDate()))
                .orElse(null);

        summary.put("totalAmount", totalAmount);
        summary.put("transactionCount", transactionCount);
        summary.put("averageAmount", averageAmount);
        summary.put("lastTransaction", lastTransaction);
        summary.put("transactions", categoryTransactions);

        return summary;
    }

    public Map<String, Map<String, Double>> getMonthlySummary() {
        return currentUser.getWallet().getTransactions().stream()
                .collect(Collectors.groupingBy(
                        t -> t.getDate().getMonth().toString() + " " + t.getDate().getYear(),
                        Collectors.groupingBy(
                                t -> t.getType().toString(),
                                Collectors.summingDouble(Transaction::getAmount)
                        )
                ));
    }

    public boolean hasTransactionsForCategory(String category) {
        return !getTransactionsByCategory(category).isEmpty();
    }

    public List<String> getAllCategories() {
        return currentUser.getWallet().getTransactions().stream()
                .map(Transaction::getCategory)
                .distinct()
                .collect(Collectors.toList());
    }

    public Transaction findTransactionById(String id) {
        return currentUser.getWallet().getTransactions().stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}