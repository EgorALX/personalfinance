package com.myfinance.core.service;

import com.myfinance.core.model.User;
import com.myfinance.core.model.Wallet;
import com.myfinance.core.storage.UserStorage;
import com.myfinance.core.storage.WalletStorage;
import com.myfinance.infra.FileUserStorage;
import com.myfinance.infra.FileWalletStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    private InMemoryWalletStorage walletStorage;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        walletStorage = new InMemoryWalletStorage();
        authService = new AuthService(new InMemoryUserStorage(), walletStorage);
    }

    @Test
    void validateLogin() throws Exception {
        authService.register("Egor1", "1234");

        assertNotNull(authService.validateLogin(""));
        assertNotNull(authService.validateLogin("al ice"));
        assertNotNull(authService.validateLogin("алиса"));
        assertNotNull(authService.validateLogin("a_very_long_login_name_123"));
        assertNotNull(authService.validateLogin("Egor1"));
        assertNull(authService.validateLogin("Egor2_2"));
    }

    @Test
    void validatePassword() {
        assertNotNull(authService.validatePassword("123"));
        assertNotNull(authService.validatePassword("12 34"));
        assertNull(authService.validatePassword("1234"));
    }

    @Test
    void loginWithCorrectPassword() throws Exception {
        authService.register("Egor1", "1234");

        User user = authService.login("Egor1", "1234");

        assertNotNull(user);
        assertTrue(authService.isLoggedIn());
        assertSame(user, authService.getCurrentUser());
    }

    @Test
    void loginWithWrongPasswordOrUnknownUserFails() throws Exception {
        authService.register("Egor1", "1234");

        assertNull(authService.login("Egor1", "wrong"));
        assertNull(authService.login("Egor2", "1234"));
        assertFalse(authService.isLoggedIn());
    }

    @Test
    void logoutSavesWalletAndLoginLoadsIt() throws Exception {
        authService.register("Egor1", "1234");
        User user = authService.login("Egor1", "1234");
        new FinanceManager().addIncome(user.getWallet(), "Зарплата", 5000);

        authService.logout();

        assertFalse(authService.isLoggedIn());
        assertEquals(5000, walletStorage.wallets.get("Egor1").getBalance());
        assertEquals(5000, authService.login("Egor1", "1234").getWallet().getBalance());
    }

    @Test
    void usersHaveSeparateWallets() throws Exception {
        authService.register("Egor1", "1234");
        authService.register("Egor2", "1234");
        new FinanceManager().addIncome(authService.login("Egor1", "1234").getWallet(), "Зарплата", 5000);
        authService.logout();

        assertEquals(0, authService.login("Egor2", "1234").getWallet().getBalance());
    }

    @Test
    void userAndWalletSurviveRestart(@TempDir Path tempDir) throws Exception {
        AuthService first = new AuthService(new FileUserStorage(tempDir.resolve("users.txt")),
                new FileWalletStorage(tempDir.resolve("wallets")));
        first.register("Egor1", "1234");
        new FinanceManager().addIncome(first.login("Egor1", "1234").getWallet(), "Зарплата", 3000);
        first.logout();

        AuthService second = new AuthService(new FileUserStorage(tempDir.resolve("users.txt")),
                new FileWalletStorage(tempDir.resolve("wallets")));
        second.loadUsers();

        assertEquals(3000, second.login("Egor1", "1234").getWallet().getBalance());
    }

    private static class InMemoryUserStorage implements UserStorage {

        private final Map<String, User> users = new HashMap<>();

        @Override
        public boolean userExists(String login) {
            return users.containsKey(login);
        }

        @Override
        public boolean checkUser(String login, String password) {
            return users.containsKey(login) && users.get(login).getPassword().equals(password);
        }

        @Override
        public User getUser(String login) {
            return users.get(login);
        }

        @Override
        public User addUser(User user) {
            users.put(user.getLogin(), user);
            return user;
        }

        @Override
        public void load() {
        }

        @Override
        public void save() {
        }
    }

    private static class InMemoryWalletStorage implements WalletStorage {

        private final Map<String, Wallet> wallets = new HashMap<>();

        @Override
        public void save(String login, Wallet wallet) {
            wallets.put(login, wallet);
        }

        @Override
        public Wallet load(String login) {
            return wallets.getOrDefault(login, new Wallet());
        }

        @Override
        public void exportTo(Path file, Wallet wallet) {
        }

        @Override
        public Wallet importFrom(Path file) {
            return new Wallet();
        }
    }
}
