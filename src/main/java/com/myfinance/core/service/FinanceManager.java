package com.myfinance.core.service;

import com.myfinance.core.Messages;
import com.myfinance.core.model.Category;
import com.myfinance.core.model.Expense;
import com.myfinance.core.model.Income;
import com.myfinance.core.model.Period;
import com.myfinance.core.model.Transaction;
import com.myfinance.core.model.Wallet;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class FinanceManager {

    private static final int MAX_CATEGORY_LENGTH = 22;

    public String validateCategoryName(String name) {
        if (name.isEmpty()) {
            return Messages.CATEGORY_EMPTY;
        }
        if (name.length() > MAX_CATEGORY_LENGTH) {
            return Messages.CATEGORY_TOO_LONG.formatted(MAX_CATEGORY_LENGTH);
        }
        if (name.contains(";")) {
            return Messages.CATEGORY_SEMICOLON;
        }
        return null;
    }

    public Income addIncome(Wallet wallet, String category, double amount) {
        Income income = new Income(amount, getOrCreateCategory(wallet, category).getName(), LocalDateTime.now());
        wallet.addTransaction(income);
        return income;
    }

    public Expense addExpense(Wallet wallet, String category, double amount) {
        Expense expense = new Expense(amount, getOrCreateCategory(wallet, category).getName(), LocalDateTime.now());
        wallet.addTransaction(expense);
        return expense;
    }

    public Category addCategory(Wallet wallet, String name) {
        Category category = new Category(name);
        wallet.addCategory(category);
        return category;
    }

    private Category getOrCreateCategory(Wallet wallet, String name) {
        Category category = wallet.getCategory(name);
        return category != null ? category : addCategory(wallet, name);
    }

    public Category setBudget(Wallet wallet, String name, double budget) {
        Category category = getOrCreateCategory(wallet, name);
        category.setBudget(budget);
        return category;
    }

    public String renameCategory(Wallet wallet, Category category, String newName) {
        String error = validateCategoryName(newName);
        if (error != null) {
            return error;
        }
        Category existing = wallet.getCategory(newName);
        if (existing != null && existing != category) {
            return Messages.CATEGORY_EXISTS.formatted(existing.getName());
        }
        if (category.getName().equals(newName)) {
            return Messages.CATEGORY_SAME_NAME;
        }
        wallet.renameCategory(category, newName);
        return null;
    }

    public String deleteCategory(Wallet wallet, Category category) {
        long operations = countTransactions(wallet, category.getName(), Period.allTime());
        if (operations > 0) {
            return Messages.CATEGORY_HAS_OPERATIONS.formatted(category.getName(), operations);
        }
        wallet.removeCategory(category);
        return null;
    }

    public String deleteBudget(Category category) {
        if (!category.hasBudget()) {
            return Messages.NO_BUDGET.formatted(category.getName());
        }
        category.setBudget(null);
        return null;
    }

    public double getTotalIncome(Wallet wallet) {
        return sum(wallet, Income.class, null, Period.allTime());
    }

    public double getTotalExpense(Wallet wallet) {
        return sum(wallet, Expense.class, null, Period.allTime());
    }

    public double getExpense(Wallet wallet, String category) {
        return getExpense(wallet, category, Period.allTime());
    }

    public double getIncome(Wallet wallet, String category, Period period) {
        return sum(wallet, Income.class, category, period);
    }

    public double getExpense(Wallet wallet, String category, Period period) {
        return sum(wallet, Expense.class, category, period);
    }

    public long countTransactions(Wallet wallet, String category, Period period) {
        return wallet.getTransactions().stream()
                .filter(t -> t.category().equalsIgnoreCase(category))
                .filter(t -> period.contains(t.dateTime()))
                .count();
    }

    public double getRemainingBudget(Wallet wallet, Category category) {
        return category.getBudget() - getExpense(wallet, category.getName());
    }

    public Map<String, Double> getIncomeByCategory(Wallet wallet) {
        return sumByCategory(wallet, Income.class);
    }

    public Map<String, Double> getExpenseByCategory(Wallet wallet) {
        return sumByCategory(wallet, Expense.class);
    }

    private double sum(Wallet wallet, Class<? extends Transaction> type, String category, Period period) {
        return wallet.getTransactions().stream()
                .filter(type::isInstance)
                .filter(t -> category == null || t.category().equalsIgnoreCase(category))
                .filter(t -> period.contains(t.dateTime()))
                .mapToDouble(Transaction::amount)
                .sum();
    }

    private Map<String, Double> sumByCategory(Wallet wallet, Class<? extends Transaction> type) {
        return wallet.getTransactions().stream()
                .filter(type::isInstance)
                .collect(Collectors.groupingBy(Transaction::category, LinkedHashMap::new,
                        Collectors.summingDouble(Transaction::amount)));
    }
}
