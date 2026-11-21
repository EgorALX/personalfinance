package com.myfinance.core.service;

import com.myfinance.core.model.Period;
import com.myfinance.core.model.Wallet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static com.myfinance.core.service.ReportGenerator.formatAmount;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportGeneratorTest {

    private FinanceManager financeManager;
    private ReportGenerator reportGenerator;
    private Wallet wallet;

    @BeforeEach
    void setUp() {
        financeManager = new FinanceManager();
        reportGenerator = new ReportGenerator(financeManager);
        wallet = new Wallet();
    }

    @Test
    void reportContainsTotalsAndBudgets() {
        financeManager.addIncome(wallet, "Зарплата", 20000);
        financeManager.addExpense(wallet, "Еда", 800);
        financeManager.setBudget(wallet, "Еда", 4000);

        String report = reportGenerator.buildReport(wallet);

        assertTrue(report.contains("Общий доход: " + formatAmount(20000)));
        assertTrue(report.contains("Общие расходы: " + formatAmount(800)));
        assertTrue(report.contains(formatAmount(3200)));
    }

    @Test
    void emptyReport() {
        String report = reportGenerator.buildReport(wallet);

        assertTrue(report.contains("Доходов пока нет"));
        assertTrue(report.contains("Расходов пока нет"));
        assertTrue(report.contains("Бюджеты не установлены"));
    }

    @Test
    void categoriesReportNotifiesAboutUnknownCategory() {
        financeManager.addExpense(wallet, "Еда", 300);

        String report = reportGenerator.buildCategoriesReport(wallet, List.of("Еда", "Бензин"), Period.allTime());

        assertTrue(report.contains("Категория Бензин не найдена"));
        assertTrue(report.contains("Итого"));
    }

    @Test
    void categoriesReportWhenNothingFound() {
        String report = reportGenerator.buildCategoriesReport(wallet, List.of("Бензин"), Period.allTime());

        assertTrue(report.contains("Ни одна из указанных категорий не найдена"));
    }

    @Test
    void categoriesReportWhenNoOperationsInPeriod() {
        financeManager.addExpense(wallet, "Еда", 300);
        Period longAgo = new Period(LocalDate.of(2000, 1, 1), LocalDate.of(2000, 12, 31));

        String report = reportGenerator.buildCategoriesReport(wallet, List.of("Еда"), longAgo);

        assertTrue(report.contains("нет операций за этот период"));
    }

    @Test
    void historyAndCategoryListOfEmptyWallet() {
        assertEquals("Операций пока нет\n", reportGenerator.buildHistory(wallet));
        assertEquals("Категорий пока нет\n", reportGenerator.buildCategoryList(wallet));
    }

    @Test
    void historyContainsOperations() {
        financeManager.addIncome(wallet, "Зарплата", 1000);
        financeManager.addExpense(wallet, "Еда", 250);

        String history = reportGenerator.buildHistory(wallet);

        assertTrue(history.contains("Доход"));
        assertTrue(history.contains("Расход"));
        assertTrue(history.contains(formatAmount(250)));
    }

    @Test
    void categoryListShowsBudgets() {
        financeManager.setBudget(wallet, "Еда", 4000);
        financeManager.addCategory(wallet, "Такси");

        String list = reportGenerator.buildCategoryList(wallet);

        assertTrue(list.contains("Еда"));
        assertTrue(list.contains(formatAmount(4000)));
        assertTrue(list.contains("Такси"));
    }

    @Test
    void categoriesReportForCategoryWithoutOperations() {
        financeManager.addCategory(wallet, "Такси");

        String report = reportGenerator.buildCategoriesReport(wallet, List.of("Такси"), Period.allTime());

        assertTrue(report.contains("По выбранным категориям нет операций"));
    }

    @Test
    void categoriesReportForOpenPeriod() {
        financeManager.addExpense(wallet, "Еда", 300);
        financeManager.setBudget(wallet, "Еда", 1000);
        Period sinceYear2000 = new Period(LocalDate.of(2000, 1, 1), null);

        String report = reportGenerator.buildCategoriesReport(wallet, List.of("Еда"), sinceYear2000);

        assertTrue(report.contains("Период: 01.01.2000 - сегодня"));
        assertTrue(report.contains(formatAmount(300)));
    }
}
