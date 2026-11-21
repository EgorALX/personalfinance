package com.myfinance.core.service;

import com.myfinance.core.Messages;
import com.myfinance.core.model.Category;
import com.myfinance.core.model.Wallet;

import java.util.ArrayList;
import java.util.List;

import static com.myfinance.core.service.ReportGenerator.formatAmount;

public class NotificationService {

    private static final double WARNING_PERCENT = 80;

    private final FinanceManager financeManager;

    public NotificationService(FinanceManager financeManager) {
        this.financeManager = financeManager;
    }

    public List<String> checkCategory(Wallet wallet, Category category) {
        List<String> alerts = new ArrayList<>();
        if (!category.hasBudget()) {
            return alerts;
        }
        double budget = category.getBudget();
        double spent = financeManager.getExpense(wallet, category.getName());
        double percent = spent / budget * 100;

        if (spent - budget >= 0.01) {
            alerts.add(Messages.BUDGET_EXCEEDED.formatted(category.getName(), formatAmount(spent),
                    formatAmount(budget), formatAmount(spent - budget)));
        } else if (spent - budget > -0.01) {
            alerts.add(Messages.BUDGET_EXHAUSTED.formatted(category.getName(), formatAmount(budget)));
        } else if (percent >= WARNING_PERCENT) {
            alerts.add(Messages.BUDGET_WARNING.formatted(Math.round(percent), category.getName(),
                    formatAmount(budget - spent)));
        }
        return alerts;
    }

    public List<String> checkBalance(Wallet wallet) {
        List<String> alerts = new ArrayList<>();
        double income = financeManager.getTotalIncome(wallet);
        double expense = financeManager.getTotalExpense(wallet);
        if (expense - income >= 0.01) {
            alerts.add(Messages.EXPENSES_EXCEED_INCOME.formatted(formatAmount(expense - income)));
        } else if (expense > 0 && income - expense < 0.01) {
            alerts.add(Messages.ZERO_BALANCE);
        }
        return alerts;
    }

    public List<String> checkAll(Wallet wallet) {
        List<String> alerts = new ArrayList<>();
        for (Category category : wallet.getCategories()) {
            alerts.addAll(checkCategory(wallet, category));
        }
        alerts.addAll(checkBalance(wallet));
        return alerts;
    }
}
