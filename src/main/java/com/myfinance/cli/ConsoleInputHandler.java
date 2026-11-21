package com.myfinance.cli;

import com.myfinance.core.Messages;
import com.myfinance.core.service.AuthService;

import java.io.IOException;

public class ConsoleInputHandler {

    private final InputReader input;
    private final AuthService authService;
    private final AuthCommands authCommands;
    private final FinanceCommands financeCommands;
    private final HelpPrinter helpPrinter = new HelpPrinter();

    public ConsoleInputHandler(InputReader input, AuthService authService, AuthCommands authCommands,
                               FinanceCommands financeCommands) {
        this.input = input;
        this.authService = authService;
        this.authCommands = authCommands;
        this.financeCommands = financeCommands;
    }

    public void readInput() {
        try {
            authService.loadUsers();
        } catch (IOException e) {
            System.out.println("Не удалось загрузить пользователей: " + e.getMessage());
        }
        System.out.println("Управление личными финансами. Введите help для списка команд");
        while (true) {
            String line = input.readLine();
            if (line == null) {
                exit();
                return;
            }
            if (line.isEmpty()) {
                continue;
            }
            String[] words = line.split("\\s+", 2);
            String argument = words.length > 1 ? words[1].toLowerCase() : "";
            Command command = Command.find(words[0]);
            if (command == null) {
                System.out.println(Messages.UNKNOWN_COMMAND.formatted(words[0]));
                continue;
            }
            if (command.requiresLogin() && !authService.isLoggedIn()) {
                System.out.println(Messages.LOGIN_REQUIRED);
                continue;
            }
            switch (command) {
                case HELP -> helpPrinter.print(argument);
                case REGISTER -> authCommands.register();
                case LOGIN -> {
                    if (authCommands.login()) {
                        financeCommands.showLoginSummary();
                    }
                }
                case LOGOUT -> authCommands.logout();
                case INCOME -> financeCommands.addIncome();
                case EXPENSE -> financeCommands.addExpense();
                case BALANCE -> financeCommands.showBalance();
                case HISTORY -> financeCommands.showHistory();
                case TRANSFER -> financeCommands.transfer();
                case CATEGORY -> financeCommands.category(argument);
                case BUDGET -> financeCommands.budget(argument);
                case REPORT -> financeCommands.showReport();
                case STATS -> financeCommands.showStats();
                case EXPORT -> financeCommands.exportWallet();
                case IMPORT -> financeCommands.importWallet();
                case EXIT -> {
                    exit();
                    return;
                }
            }
        }
    }

    private void exit() {
        if (authService.isLoggedIn()) {
            authCommands.logout();
        }
        System.out.println("Выход из приложения");
    }
}
