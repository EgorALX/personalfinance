package com.myfinance.core.service;

import com.myfinance.core.Messages;
import com.myfinance.core.model.User;
import com.myfinance.core.storage.UserStorage;
import com.myfinance.core.storage.WalletStorage;

import java.io.IOException;

public class AuthService {

    private static final int MAX_LOGIN_LENGTH = 20;
    private static final int MIN_PASSWORD_LENGTH = 4;

    private final UserStorage userStorage;
    private final WalletStorage walletStorage;
    private User currentUser;

    public AuthService(UserStorage userStorage, WalletStorage walletStorage) {
        this.userStorage = userStorage;
        this.walletStorage = walletStorage;
    }

    public void loadUsers() throws IOException {
        userStorage.load();
    }

    public String validateLogin(String login) {
        if (login.isEmpty()) {
            return Messages.LOGIN_EMPTY;
        }
        if (login.length() > MAX_LOGIN_LENGTH) {
            return Messages.LOGIN_TOO_LONG.formatted(MAX_LOGIN_LENGTH);
        }
        if (!login.matches("[A-Za-z0-9_]+")) {
            return Messages.LOGIN_INVALID;
        }
        if (userStorage.userExists(login)) {
            return Messages.USER_EXISTS.formatted(login);
        }
        return null;
    }

    public String validatePassword(String password) {
        if (password.length() < MIN_PASSWORD_LENGTH || password.contains(" ")) {
            return Messages.PASSWORD_INVALID.formatted(MIN_PASSWORD_LENGTH);
        }
        return null;
    }

    public User register(String login, String password) throws IOException {
        User user = new User();
        user.setLogin(login);
        user.setPassword(password);
        userStorage.addUser(user);
        userStorage.save();
        return user;
    }

    public User login(String login, String password) throws IOException {
        if (!userStorage.checkUser(login, password)) {
            return null;
        }
        User user = userStorage.getUser(login);
        user.setWallet(walletStorage.load(user.getLogin()));
        currentUser = user;
        return user;
    }

    public void logout() throws IOException {
        User user = currentUser;
        currentUser = null;
        walletStorage.save(user.getLogin(), user.getWallet());
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
