package com.myfinance.core.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Wallet {

    private final List<Transaction> transactions = new ArrayList<>();
    private final Map<String, Category> categories = new LinkedHashMap<>();

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public void addCategory(Category category) {
        categories.put(category.getName().toLowerCase(), category);
    }

    public Category getCategory(String name) {
        return categories.get(name.toLowerCase());
    }

    public void renameCategory(Category category, String newName) {
        String oldName = category.getName();
        categories.remove(oldName.toLowerCase());
        category.setName(newName);
        categories.put(newName.toLowerCase(), category);
        for (int i = 0; i < transactions.size(); i++) {
            Transaction transaction = transactions.get(i);
            if (!transaction.category().equals(oldName)) {
                continue;
            }
            Transaction renamed = switch (transaction) {
                case Income income -> new Income(income.amount(), newName, income.dateTime());
                case Expense expense -> new Expense(expense.amount(), newName, expense.dateTime());
            };
            transactions.set(i, renamed);
        }
    }

    public void removeCategory(Category category) {
        categories.remove(category.getName().toLowerCase());
    }

    public Collection<Category> getCategories() {
        return Collections.unmodifiableCollection(categories.values());
    }

    public double getBalance() {
        double balance = 0;
        for (Transaction transaction : transactions) {
            balance += switch (transaction) {
                case Income income -> income.amount();
                case Expense expense -> -expense.amount();
            };
        }
        return balance;
    }
}
