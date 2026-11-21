package com.myfinance;

import com.myfinance.cli.AuthCommands;
import com.myfinance.cli.ConsoleInputHandler;
import com.myfinance.cli.FinanceCommands;
import com.myfinance.cli.InputReader;
import com.myfinance.core.service.AuthService;
import com.myfinance.core.service.ExportService;
import com.myfinance.core.service.FinanceManager;
import com.myfinance.core.service.NotificationService;
import com.myfinance.core.service.ReportGenerator;
import com.myfinance.core.service.TransferService;
import com.myfinance.core.storage.UserStorage;
import com.myfinance.core.storage.WalletStorage;
import com.myfinance.infra.FileUserStorage;
import com.myfinance.infra.FileWalletStorage;

import java.nio.file.Path;
import java.util.Scanner;

public class Main {

    static void main() {
        createApp(Path.of("data"), new Scanner(System.in)).readInput();
    }

    public static ConsoleInputHandler createApp(Path dataDirectory, Scanner scanner) {
        UserStorage userStorage = new FileUserStorage(dataDirectory.resolve("users.txt"));
        WalletStorage walletStorage = new FileWalletStorage(dataDirectory.resolve("wallets"));

        AuthService authService = new AuthService(userStorage, walletStorage);
        FinanceManager financeManager = new FinanceManager();
        ReportGenerator reportGenerator = new ReportGenerator(financeManager);
        NotificationService notificationService = new NotificationService(financeManager);
        ExportService exportService = new ExportService(walletStorage);
        TransferService transferService = new TransferService(userStorage, walletStorage, financeManager);

        InputReader input = new InputReader(scanner);
        AuthCommands authCommands = new AuthCommands(authService, input);
        FinanceCommands financeCommands = new FinanceCommands(authService, financeManager, reportGenerator,
                notificationService, exportService, transferService, input);

        return new ConsoleInputHandler(input, authService, authCommands, financeCommands);
    }
}
