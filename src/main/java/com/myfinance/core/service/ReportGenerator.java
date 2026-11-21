package com.myfinance.core.service;

import com.myfinance.core.Messages;
import com.myfinance.core.model.Category;
import com.myfinance.core.model.Expense;
import com.myfinance.core.model.Income;
import com.myfinance.core.model.Period;
import com.myfinance.core.model.Transaction;
import com.myfinance.core.model.Wallet;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static com.myfinance.core.service.Column.AMOUNT;
import static com.myfinance.core.service.Column.BUDGET;
import static com.myfinance.core.service.Column.CATEGORY;
import static com.myfinance.core.service.Column.DATE;
import static com.myfinance.core.service.Column.EXPENSE;
import static com.myfinance.core.service.Column.INCOME;
import static com.myfinance.core.service.Column.REMAINING;
import static com.myfinance.core.service.Column.SPENT;
import static com.myfinance.core.service.Column.TOTAL;
import static com.myfinance.core.service.Column.TYPE;

public class ReportGenerator {

    private static final Locale LOCALE = Locale.forLanguageTag("ru-RU");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final String AMOUNT_ROW = "%-22s %14s%n";
    private static final String BUDGET_ROW = "%-22s %14s %14s %14s%n";
    private static final String STATS_ROW = "%-22s %14s %14s %14s %14s%n";
    private static final String HISTORY_ROW = "%-16s  %-6s  %-22s %14s%n";

    private final FinanceManager financeManager;

    public ReportGenerator(FinanceManager financeManager) {
        this.financeManager = financeManager;
    }

    public static String formatAmount(double amount) {
        return String.format(LOCALE, "%,.2f", amount);
    }

    public String buildHistory(Wallet wallet) {
        List<Transaction> transactions = wallet.getTransactions();
        if (transactions.isEmpty()) {
            return "Операций пока нет\n";
        }
        StringBuilder history = new StringBuilder(String.format(HISTORY_ROW, DATE, TYPE, CATEGORY, AMOUNT));
        for (Transaction transaction : transactions) {
            String type = switch (transaction) {
                case Income income -> "Доход";
                case Expense expense -> "Расход";
            };
            history.append(String.format(HISTORY_ROW, transaction.dateTime().format(DATE_TIME_FORMAT), type,
                    transaction.category(), formatAmount(transaction.amount())));
        }
        return history.toString();
    }

    public String buildCategoryList(Wallet wallet) {
        if (wallet.getCategories().isEmpty()) {
            return Messages.CATEGORIES_EMPTY + "\n";
        }
        StringBuilder list = new StringBuilder(String.format(AMOUNT_ROW, CATEGORY, BUDGET));
        for (Category category : wallet.getCategories()) {
            list.append(String.format(AMOUNT_ROW, category.getName(),
                    category.hasBudget() ? formatAmount(category.getBudget()) : "-"));
        }
        return list.toString();
    }

    public String buildReport(Wallet wallet) {
        StringBuilder report = new StringBuilder();
        report.append("Общий доход: ").append(formatAmount(financeManager.getTotalIncome(wallet))).append("\n");
        report.append("Общие расходы: ").append(formatAmount(financeManager.getTotalExpense(wallet))).append("\n");
        report.append("Баланс: ").append(formatAmount(wallet.getBalance())).append("\n");

        report.append("\nДоходы по категориям:\n");
        appendAmounts(report, financeManager.getIncomeByCategory(wallet), "Доходов пока нет");

        report.append("\nРасходы по категориям:\n");
        appendAmounts(report, financeManager.getExpenseByCategory(wallet), "Расходов пока нет");

        report.append("\nБюджет по категориям:\n");
        List<Category> withBudget = wallet.getCategories().stream().filter(Category::hasBudget).toList();
        if (withBudget.isEmpty()) {
            report.append("Бюджеты не установлены\n");
        } else {
            report.append(String.format(BUDGET_ROW, CATEGORY, BUDGET, SPENT, REMAINING));
            for (Category category : withBudget) {
                report.append(String.format(BUDGET_ROW, category.getName(),
                        formatAmount(category.getBudget()),
                        formatAmount(financeManager.getExpense(wallet, category.getName())),
                        formatAmount(financeManager.getRemainingBudget(wallet, category))));
            }
        }
        return report.toString();
    }

    public String buildCategoriesReport(Wallet wallet, List<String> names, Period period) {
        StringBuilder report = new StringBuilder();
        List<Category> found = new ArrayList<>();
        for (String name : names) {
            Category category = wallet.getCategory(name);
            if (category == null) {
                report.append(Messages.CATEGORY_NOT_FOUND.formatted(name)).append("\n");
            } else if (!found.contains(category)) {
                found.add(category);
            }
        }
        if (found.isEmpty()) {
            report.append(Messages.NO_CATEGORIES_FOUND).append("\n");
            return report.toString();
        }

        if (!period.isAllTime()) {
            report.append("Период: ").append(formatPeriod(period)).append("\n");
        }
        long operations = found.stream()
                .mapToLong(category -> financeManager.countTransactions(wallet, category.getName(), period))
                .sum();
        if (operations == 0) {
            report.append(period.isAllTime() ? Messages.NO_OPERATIONS : Messages.NO_OPERATIONS_IN_PERIOD).append("\n");
            return report.toString();
        }

        report.append(String.format(STATS_ROW, CATEGORY, INCOME, EXPENSE, BUDGET, REMAINING));
        double totalIncome = 0;
        double totalExpense = 0;
        for (Category category : found) {
            double income = financeManager.getIncome(wallet, category.getName(), period);
            double expense = financeManager.getExpense(wallet, category.getName(), period);
            totalIncome += income;
            totalExpense += expense;
            boolean showBudget = category.hasBudget() && period.isAllTime();
            report.append(String.format(STATS_ROW, category.getName(), formatAmount(income), formatAmount(expense),
                    showBudget ? formatAmount(category.getBudget()) : "-",
                    showBudget ? formatAmount(financeManager.getRemainingBudget(wallet, category)) : "-"));
        }
        report.append(String.format(STATS_ROW, TOTAL, formatAmount(totalIncome), formatAmount(totalExpense), "", ""));
        return report.toString();
    }

    private String formatPeriod(Period period) {
        String from = period.from() == null ? "начала" : period.from().format(DATE_FORMAT);
        String to = period.to() == null ? "сегодня" : period.to().format(DATE_FORMAT);
        return from + " - " + to;
    }

    private void appendAmounts(StringBuilder report, Map<String, Double> amounts, String emptyMessage) {
        if (amounts.isEmpty()) {
            report.append(emptyMessage).append("\n");
            return;
        }
        report.append(String.format(AMOUNT_ROW, CATEGORY, AMOUNT));
        amounts.forEach((category, amount) -> report.append(String.format(AMOUNT_ROW, category, formatAmount(amount))));
    }
}
