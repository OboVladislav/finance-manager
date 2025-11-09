package com.finance.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type { INCOME, EXPENSE }

    private String id;
    private Type type;
    private String category;
    private double amount;
    private String description;
    private LocalDateTime date;

    public Transaction(Type type, String category, double amount, String description) {
        this.id = java.util.UUID.randomUUID().toString();
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.description = description;
        this.date = LocalDateTime.now();
    }

    // Getters
    public String getId() { return id; }
    public Type getType() { return type; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }
    public LocalDateTime getDate() { return date; }
}