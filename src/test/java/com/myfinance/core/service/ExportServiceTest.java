package com.myfinance.core.service;

import com.myfinance.core.model.Wallet;
import com.myfinance.infra.FileWalletStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExportServiceTest {

    @TempDir
    Path tempDir;

    private ExportService exportService;

    @BeforeEach
    void setUp() {
        exportService = new ExportService(new FileWalletStorage(tempDir));
    }

    @Test
    void exportedWalletIsImportedBack() throws Exception {
        FinanceManager financeManager = new FinanceManager();
        Wallet wallet = new Wallet();
        financeManager.addIncome(wallet, "Зарплата", 1000);
        financeManager.addExpense(wallet, "Еда", 250);
        Path file = tempDir.resolve("wallet.csv");

        exportService.exportWallet(wallet, file);
        Wallet imported = exportService.importWallet(file);

        assertEquals(750, imported.getBalance());
        assertEquals(2, imported.getCategories().size());
    }

    @Test
    void importOfMissingFileFails() {
        assertThrows(NoSuchFileException.class, () -> exportService.importWallet(tempDir.resolve("nope.csv")));
    }

    @Test
    void reportIsSavedToFile() throws Exception {
        Path file = tempDir.resolve("report.txt");

        exportService.saveReport("Общий доход: 0,00", file);

        assertEquals("Общий доход: 0,00", Files.readString(file));
    }
}
