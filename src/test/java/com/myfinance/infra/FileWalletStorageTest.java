package com.myfinance.infra;

import com.myfinance.core.model.Category;
import com.myfinance.core.model.Wallet;
import com.myfinance.core.service.FinanceManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileWalletStorageTest {

    @TempDir
    Path tempDir;

    private Wallet createWallet() {
        FinanceManager financeManager = new FinanceManager();
        Wallet wallet = new Wallet();
        financeManager.addIncome(wallet, "Зарплата", 20000);
        financeManager.addExpense(wallet, "Еда", 300.5);
        financeManager.setBudget(wallet, "Еда", 4000);
        financeManager.addCategory(wallet, "Такси");
        return wallet;
    }

    @Test
    void savedWalletIsLoadedBack() throws Exception {
        FileWalletStorage storage = new FileWalletStorage(tempDir.resolve("wallets"));

        storage.save("Egor1", createWallet());
        Wallet loaded = storage.load("Egor1");

        assertEquals(2, loaded.getTransactions().size());
        assertEquals(3, loaded.getCategories().size());
        assertEquals(19699.5, loaded.getBalance());
        assertEquals(4000, loaded.getCategory("Еда").getBudget());
        assertFalse(loaded.getCategory("Такси").hasBudget());
    }

    @Test
    void missingFileGivesEmptyWallet() throws Exception {
        FileWalletStorage storage = new FileWalletStorage(tempDir.resolve("wallets"));

        Wallet wallet = storage.load("nobody");

        assertTrue(wallet.getTransactions().isEmpty());
        assertTrue(wallet.getCategories().isEmpty());
    }

    @Test
    void corruptedLinesAreSkipped() throws Exception {
        FileWalletStorage storage = new FileWalletStorage(tempDir.resolve("wallets"));
        storage.save("Egor1", createWallet());
        Path file = tempDir.resolve("wallets").resolve("Egor1.txt");
        Files.write(file, List.of("мусор", "EXPENSE;not-a-date;Еда;100"), StandardOpenOption.APPEND);

        Wallet loaded = storage.load("Egor1");

        assertEquals(2, loaded.getTransactions().size());
    }

    @Test
    void transactionWithoutCategoryLineCreatesCategory() throws Exception {
        Path file = tempDir.resolve("wallet.csv");
        Files.write(file, List.of("EXPENSE;2026-11-01T10:00;Бензин;1500.0"));

        Wallet wallet = new FileWalletStorage(tempDir).importFrom(file);

        Category gas = wallet.getCategory("Бензин");
        assertEquals("Бензин", gas.getName());
        assertEquals(-1500, wallet.getBalance());
    }

    @Test
    void exportAndImport() throws Exception {
        FileWalletStorage storage = new FileWalletStorage(tempDir.resolve("wallets"));
        Path file = tempDir.resolve("export.csv");

        storage.exportTo(file, createWallet());
        Wallet imported = storage.importFrom(file);

        assertEquals(19699.5, imported.getBalance());
    }
}
