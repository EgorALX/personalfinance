package com.myfinance.core.service;

import com.myfinance.core.model.Category;
import com.myfinance.core.model.Expense;
import com.myfinance.core.model.Income;
import com.myfinance.core.model.Period;
import com.myfinance.core.model.Wallet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class FinanceManagerTest {

    private FinanceManager financeManager;
    private Wallet wallet;

    @BeforeEach
    void setUp() {
        financeManager = new FinanceManager();
        wallet = new Wallet();
    }

    private void fillWithExampleFromTask() {
        financeManager.addExpense(wallet, "Еда", 300);
        financeManager.addExpense(wallet, "Еда", 500);
        financeManager.addExpense(wallet, "Развлечения", 3000);
        financeManager.addExpense(wallet, "Коммунальные услуги", 3000);
        financeManager.addExpense(wallet, "Такси", 1500);
        financeManager.addIncome(wallet, "Зарплата", 20000);
        financeManager.addIncome(wallet, "Зарплата", 40000);
        financeManager.addIncome(wallet, "Бонус", 3000);
        financeManager.setBudget(wallet, "Еда", 4000);
        financeManager.setBudget(wallet, "Развлечения", 3000);
        financeManager.setBudget(wallet, "Коммунальные услуги", 2500);
    }

    @Test
    void totalsMatchExampleFromTask() {
        fillWithExampleFromTask();

        assertEquals(63000, financeManager.getTotalIncome(wallet));
        assertEquals(8300, financeManager.getTotalExpense(wallet));
        assertEquals(54700, wallet.getBalance());
    }

    @Test
    void sumsByCategory() {
        fillWithExampleFromTask();

        Map<String, Double> incomes = financeManager.getIncomeByCategory(wallet);
        Map<String, Double> expenses = financeManager.getExpenseByCategory(wallet);

        assertEquals(60000, incomes.get("Зарплата"));
        assertEquals(3000, incomes.get("Бонус"));
        assertEquals(800, expenses.get("Еда"));
        assertEquals(1500, financeManager.getExpense(wallet, "Такси"));
    }

    @Test
    void remainingBudgetMatchesExampleFromTask() {
        fillWithExampleFromTask();

        assertEquals(3200, financeManager.getRemainingBudget(wallet, wallet.getCategory("Еда")));
        assertEquals(0, financeManager.getRemainingBudget(wallet, wallet.getCategory("Развлечения")));
        assertEquals(-500, financeManager.getRemainingBudget(wallet, wallet.getCategory("Коммунальные услуги")));
    }

    @Test
    void operationWithDifferentCaseGoesToExistingCategory() {
        financeManager.addExpense(wallet, "Еда", 100);
        Expense expense = financeManager.addExpense(wallet, "еда", 50);

        assertEquals("Еда", expense.category());
        assertEquals(1, wallet.getCategories().size());
        assertEquals(150, financeManager.getExpense(wallet, "Еда"));
    }

    @Test
    void sumsAreFilteredByPeriod() {
        wallet.addCategory(new Category("Еда"));
        wallet.addTransaction(new Expense(100, "Еда", LocalDateTime.of(2026, 10, 15, 12, 0)));
        wallet.addTransaction(new Expense(200, "Еда", LocalDateTime.of(2026, 11, 5, 12, 0)));
        wallet.addTransaction(new Income(1000, "Еда", LocalDateTime.of(2026, 11, 30, 23, 59)));
        Period november = new Period(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

        assertEquals(200, financeManager.getExpense(wallet, "Еда", november));
        assertEquals(1000, financeManager.getIncome(wallet, "Еда", november));
        assertEquals(2, financeManager.countTransactions(wallet, "Еда", november));
        assertEquals(300, financeManager.getExpense(wallet, "Еда"));
    }

    @Test
    void validateCategoryName() {
        assertNotNull(financeManager.validateCategoryName(""));
        assertNotNull(financeManager.validateCategoryName("Очень длинное название категории"));
        assertNotNull(financeManager.validateCategoryName("Еда;Такси"));
        assertNull(financeManager.validateCategoryName("Коммунальные услуги"));
    }

    @Test
    void renameCategory() {
        Category taxi = financeManager.addCategory(wallet, "Такси");
        financeManager.addCategory(wallet, "Еда");

        assertNotNull(financeManager.renameCategory(wallet, taxi, ""));
        assertNotNull(financeManager.renameCategory(wallet, taxi, "еда"));
        assertNotNull(financeManager.renameCategory(wallet, taxi, "Такси"));
        assertNull(financeManager.renameCategory(wallet, taxi, "Транспорт"));
        assertSame(taxi, wallet.getCategory("Транспорт"));
    }

    @Test
    void categoryWithOperationsCannotBeDeleted() {
        financeManager.addExpense(wallet, "Еда", 100);
        Category taxi = financeManager.addCategory(wallet, "Такси");

        assertNotNull(financeManager.deleteCategory(wallet, wallet.getCategory("Еда")));
        assertNotNull(wallet.getCategory("Еда"));

        assertNull(financeManager.deleteCategory(wallet, taxi));
        assertNull(wallet.getCategory("Такси"));
    }

    @Test
    void deleteBudget() {
        Category food = financeManager.setBudget(wallet, "Еда", 4000);

        assertNull(financeManager.deleteBudget(food));
        assertFalse(food.hasBudget());
        assertNotNull(financeManager.deleteBudget(food));
    }
}
