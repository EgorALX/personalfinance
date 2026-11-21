package com.myfinance.core.service;

import com.myfinance.core.model.Category;
import com.myfinance.core.model.Wallet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NotificationServiceTest {

    private FinanceManager financeManager;
    private NotificationService notificationService;
    private Wallet wallet;
    private Category food;

    @BeforeEach
    void setUp() {
        financeManager = new FinanceManager();
        notificationService = new NotificationService(financeManager);
        wallet = new Wallet();
        financeManager.addIncome(wallet, "Зарплата", 10000);
        food = financeManager.setBudget(wallet, "Еда", 1000);
    }

    @Test
    void noAlertBelowEightyPercent() {
        financeManager.addExpense(wallet, "Еда", 700);

        assertTrue(notificationService.checkCategory(wallet, food).isEmpty());
    }

    @Test
    void alertAtEightyPercent() {
        financeManager.addExpense(wallet, "Еда", 800);

        List<String> alerts = notificationService.checkCategory(wallet, food);

        assertEquals(1, alerts.size());
        assertTrue(alerts.get(0).contains("80%"));
    }

    @Test
    void alertWhenBudgetIsExhausted() {
        financeManager.addExpense(wallet, "Еда", 1000);

        assertTrue(notificationService.checkCategory(wallet, food).get(0).contains("исчерпан"));
    }

    @Test
    void alertWhenBudgetIsExceeded() {
        financeManager.addExpense(wallet, "Еда", 1200);

        String alert = notificationService.checkCategory(wallet, food).get(0);

        assertTrue(alert.contains("Превышен бюджет"));
        assertTrue(alert.contains(ReportGenerator.formatAmount(200)));
    }

    @Test
    void noAlertForCategoryWithoutBudget() {
        Category taxi = financeManager.addCategory(wallet, "Такси");
        financeManager.addExpense(wallet, "Такси", 5000);

        assertTrue(notificationService.checkCategory(wallet, taxi).isEmpty());
    }

    @Test
    void alertWhenExpensesExceedIncome() {
        financeManager.addExpense(wallet, "Такси", 10500);

        List<String> alerts = notificationService.checkBalance(wallet);

        assertEquals(1, alerts.size());
        assertTrue(alerts.get(0).contains("Расходы превысили доходы"));
    }

    @Test
    void alertWhenBalanceIsZero() {
        financeManager.addExpense(wallet, "Такси", 10000);

        assertTrue(notificationService.checkBalance(wallet).get(0).contains("Баланс равен нулю"));
    }

    @Test
    void checkAllCollectsCategoryAndBalanceAlerts() {
        financeManager.addExpense(wallet, "Еда", 11000);

        assertEquals(2, notificationService.checkAll(wallet).size());
    }
}
