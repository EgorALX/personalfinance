package com.myfinance.cli;

import com.myfinance.core.Messages;
import com.myfinance.core.model.User;
import com.myfinance.core.service.AuthService;

import java.io.IOException;

public class AuthCommands {

    private final AuthService authService;
    private final InputReader input;

    public AuthCommands(AuthService authService, InputReader input) {
        this.authService = authService;
        this.input = input;
    }

    public void register() {
        if (authService.isLoggedIn()) {
            System.out.println("Сначала выйдите из аккаунта (logout)");
            return;
        }
        String login = input.readValid("Логин: ", authService::validateLogin);
        if (login == null) {
            return;
        }
        String password = input.readValid("Пароль: ", authService::validatePassword);
        if (password == null) {
            return;
        }
        try {
            authService.register(login, password);
            System.out.println("Пользователь " + login + " зарегистрирован. Войдите командой login");
        } catch (IOException e) {
            System.out.println("Не удалось сохранить пользователя в файл: " + e.getMessage());
        }
    }

    public boolean login() {
        if (authService.isLoggedIn()) {
            System.out.println("Вы уже вошли как " + authService.getCurrentUser().getLogin()
                    + ". Сначала выполните logout");
            return false;
        }
        while (true) {
            String login = input.readText("Логин: ");
            if (login == null) {
                return false;
            }
            String password = input.readText("Пароль: ");
            if (password == null) {
                return false;
            }
            if (login.isEmpty() || password.isEmpty()) {
                System.out.println(Messages.LOGIN_OR_PASSWORD_EMPTY);
                continue;
            }
            try {
                User user = authService.login(login, password);
                if (user == null) {
                    System.out.println(Messages.WRONG_CREDENTIALS);
                    continue;
                }
                System.out.println("Добро пожаловать, " + user.getLogin());
                return true;
            } catch (IOException e) {
                System.out.println("Не удалось загрузить кошелёк: " + e.getMessage());
                return false;
            }
        }
    }

    public void logout() {
        if (!authService.isLoggedIn()) {
            System.out.println("Вы не вошли в аккаунт");
            return;
        }
        String login = authService.getCurrentUser().getLogin();
        try {
            authService.logout();
            System.out.println("Кошелёк сохранён");
        } catch (IOException e) {
            System.out.println("Не удалось сохранить кошелёк: " + e.getMessage());
        }
        System.out.println("Вы вышли из аккаунта " + login);
    }
}
