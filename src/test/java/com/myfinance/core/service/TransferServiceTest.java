package com.myfinance.core.service;

import com.myfinance.core.model.User;
import com.myfinance.infra.FileUserStorage;
import com.myfinance.infra.FileWalletStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class TransferServiceTest {

    @TempDir
    Path tempDir;

    private FileWalletStorage walletStorage;
    private TransferService transferService;
    private User sender;

    @BeforeEach
    void setUp() throws Exception {
        FileUserStorage userStorage = new FileUserStorage(tempDir.resolve("users.txt"));
        walletStorage = new FileWalletStorage(tempDir.resolve("wallets"));
        FinanceManager financeManager = new FinanceManager();
        transferService = new TransferService(userStorage, walletStorage, financeManager);

        AuthService authService = new AuthService(userStorage, walletStorage);
        authService.register("Egor1", "1234");
        authService.register("Egor2", "1234");
        sender = authService.login("Egor1", "1234");
        financeManager.addIncome(sender.getWallet(), "Зарплата", 1000);
    }

    @Test
    void transferCreatesExpenseForSenderAndIncomeForRecipient() throws Exception {
        assertNull(transferService.transfer(sender, "Egor2", 300));

        assertEquals(700, sender.getWallet().getBalance());
        assertEquals(300, walletStorage.load("Egor2").getBalance());
    }

    @Test
    void transferToUnknownUserFails() throws Exception {
        assertNotNull(transferService.transfer(sender, "Egor3", 300));
        assertEquals(1000, sender.getWallet().getBalance());
    }

    @Test
    void transferToYourselfFails() throws Exception {
        assertNotNull(transferService.transfer(sender, "egor1", 300));
    }

    @Test
    void transferMoreThanBalanceFails() throws Exception {
        assertNotNull(transferService.transfer(sender, "Egor2", 5000));
        assertEquals(0, walletStorage.load("Egor2").getBalance());
    }
}
