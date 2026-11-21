package com.myfinance.core.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class WalletTest {

    private final LocalDateTime now = LocalDateTime.now();

    @Test
    void balanceIsIncomesMinusExpenses() {
        Wallet wallet = new Wallet();
        wallet.addTransaction(new Income(1000, "Зарплата", now));
        wallet.addTransaction(new Expense(300, "Еда", now));
        wallet.addTransaction(new Expense(200, "Такси", now));

        assertEquals(500, wallet.getBalance());
    }

    @Test
    void emptyWalletHasZeroBalance() {
        assertEquals(0, new Wallet().getBalance());
    }

    @Test
    void categoryIsFoundIgnoringCase() {
        Wallet wallet = new Wallet();
        Category food = new Category("Еда");
        wallet.addCategory(food);

        assertSame(food, wallet.getCategory("еда"));
        assertSame(food, wallet.getCategory("ЕДА"));
        assertNull(wallet.getCategory("Такси"));
    }

    @Test
    void renameCategoryAlsoRenamesItsTransactions() {
        Wallet wallet = new Wallet();
        Category taxi = new Category("Такси");
        wallet.addCategory(taxi);
        wallet.addTransaction(new Expense(500, "Такси", now));
        wallet.addTransaction(new Income(100, "Зарплата", now));

        wallet.renameCategory(taxi, "Транспорт");

        assertNull(wallet.getCategory("Такси"));
        assertSame(taxi, wallet.getCategory("Транспорт"));
        assertEquals("Транспорт", wallet.getTransactions().get(0).category());
        assertEquals("Зарплата", wallet.getTransactions().get(1).category());
        assertEquals(500, wallet.getTransactions().get(0).amount());
    }

    @Test
    void removeCategory() {
        Wallet wallet = new Wallet();
        Category taxi = new Category("Такси");
        wallet.addCategory(taxi);

        wallet.removeCategory(taxi);

        assertNull(wallet.getCategory("Такси"));
        assertEquals(0, wallet.getCategories().size());
    }

    @Test
    void categoriesWithSameNameAndBudgetAreEqual() {
        Category first = new Category("Еда");
        Category second = new Category("Еда");
        first.setBudget(4000.0);
        second.setBudget(4000.0);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
