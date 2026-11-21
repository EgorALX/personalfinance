package com.myfinance.cli;

import com.myfinance.core.Messages;
import com.myfinance.core.model.Category;
import com.myfinance.core.model.Period;
import com.myfinance.core.model.Transaction;
import com.myfinance.core.model.Wallet;
import com.myfinance.core.service.AuthService;
import com.myfinance.core.service.ExportService;
import com.myfinance.core.service.FinanceManager;
import com.myfinance.core.service.NotificationService;
import com.myfinance.core.service.ReportGenerator;
import com.myfinance.core.service.TransferService;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static com.myfinance.core.service.ReportGenerator.formatAmount;

public class FinanceCommands {

    private final AuthService authService;
    private final FinanceManager financeManager;
    private final ReportGenerator reportGenerator;
    private final NotificationService notificationService;
    private final ExportService exportService;
    private final TransferService transferService;
    private final InputReader input;

    public FinanceCommands(AuthService authService, FinanceManager financeManager, ReportGenerator reportGenerator,
                           NotificationService notificationService, ExportService exportService,
                           TransferService transferService, InputReader input) {
        this.authService = authService;
        this.financeManager = financeManager;
        this.reportGenerator = reportGenerator;
        this.notificationService = notificationService;
        this.exportService = exportService;
        this.transferService = transferService;
        this.input = input;
    }

    public void showLoginSummary() {
        System.out.println("Баланс: " + formatAmount(wallet().getBalance()));
        printAlerts(notificationService.checkAll(wallet()));
    }

    public void addIncome() {
        Category category = readCategoryOrCreate();
        if (category == null) {
            return;
        }
        Double amount = input.readAmount("Сумма: ");
        if (amount == null) {
            return;
        }
        Transaction income = financeManager.addIncome(wallet(), category.getName(), amount);
        printAdded("Доход", income);
    }

    public void addExpense() {
        Category category = readCategoryOrCreate();
        if (category == null) {
            return;
        }
        Double amount = input.readAmount("Сумма: ");
        if (amount == null) {
            return;
        }
        Wallet wallet = wallet();
        Transaction expense = financeManager.addExpense(wallet, category.getName(), amount);
        printAdded("Расход", expense);
        if (category.hasBudget()) {
            System.out.println("Остаток бюджета по " + category.getName() + ": "
                    + formatAmount(financeManager.getRemainingBudget(wallet, category)));
        }
        printAlerts(notificationService.checkCategory(wallet, category));
        printAlerts(notificationService.checkBalance(wallet));
    }

    public void transfer() {
        String recipient = input.readValid("Получатель: ", login -> login.isEmpty() ? Messages.LOGIN_EMPTY : null);
        if (recipient == null) {
            return;
        }
        Double amount = input.readAmount("Сумма: ");
        if (amount == null) {
            return;
        }
        try {
            String error = transferService.transfer(authService.getCurrentUser(), recipient, amount);
            if (error != null) {
                System.out.println(error);
                return;
            }
            System.out.println("Перевод " + formatAmount(amount) + " пользователю " + recipient + " выполнен");
            System.out.println("Баланс: " + formatAmount(wallet().getBalance()));
            printAlerts(notificationService.checkBalance(wallet()));
        } catch (IOException e) {
            System.out.println("Не удалось выполнить перевод: " + e.getMessage());
        }
    }

    public void showBalance() {
        Wallet wallet = wallet();
        System.out.println("Баланс:         " + formatAmount(wallet.getBalance()));
        System.out.println("Общий доход:    " + formatAmount(financeManager.getTotalIncome(wallet)));
        System.out.println("Общие расходы:  " + formatAmount(financeManager.getTotalExpense(wallet)));
    }

    public void category(String action) {
        switch (action) {
            case "", "list" -> showCategories();
            case "add" -> addCategory();
            case "rename" -> renameCategory();
            case "delete" -> deleteCategory();
            default -> System.out.println(Messages.UNKNOWN_ACTION.formatted(action, "category"));
        }
    }

    public void budget(String action) {
        switch (action) {
            case "", "set" -> setBudget();
            case "delete" -> deleteBudget();
            default -> System.out.println(Messages.UNKNOWN_ACTION.formatted(action, "budget"));
        }
    }

    public void showHistory() {
        System.out.print(reportGenerator.buildHistory(wallet()));
    }

    private void showCategories() {
        System.out.print(reportGenerator.buildCategoryList(wallet()));
    }

    private void addCategory() {
        while (true) {
            String name = readCategoryName();
            if (name == null) {
                return;
            }
            if (wallet().getCategory(name) != null) {
                System.out.println(Messages.CATEGORY_EXISTS.formatted(name));
            } else {
                financeManager.addCategory(wallet(), name);
                System.out.println("Категория " + name + " создана");
                return;
            }
        }
    }

    private void setBudget() {
        Category category = readCategoryOrCreate();
        if (category == null) {
            return;
        }
        Double amount = input.readAmount("Бюджет: ");
        if (amount == null) {
            return;
        }
        Wallet wallet = wallet();
        financeManager.setBudget(wallet, category.getName(), amount);
        System.out.println("Бюджет для " + category.getName() + " установлен: " + formatAmount(amount)
                + ". Остаток: " + formatAmount(financeManager.getRemainingBudget(wallet, category)));
        printAlerts(notificationService.checkCategory(wallet, category));
    }

    private void renameCategory() {
        Category category = readExistingCategory();
        if (category == null) {
            return;
        }
        String oldName = category.getName();
        while (true) {
            String newName = input.readText("Новое название: ");
            if (newName == null) {
                return;
            }
            String error = financeManager.renameCategory(wallet(), category, newName);
            if (error == null) {
                System.out.println("Категория " + oldName + " переименована в " + newName);
                return;
            }
            System.out.println(error);
        }
    }

    private void deleteCategory() {
        Category category = readExistingCategory();
        if (category == null) {
            return;
        }
        Boolean confirm = input.askYesNo("Удалить категорию " + category.getName() + "? (да/нет): ");
        if (confirm == null || !confirm) {
            return;
        }
        String error = financeManager.deleteCategory(wallet(), category);
        System.out.println(error == null ? "Категория " + category.getName() + " удалена" : error);
    }

    private void deleteBudget() {
        Category category = readExistingCategory();
        if (category == null) {
            return;
        }
        String error = financeManager.deleteBudget(category);
        System.out.println(error == null ? "Бюджет категории " + category.getName() + " удалён" : error);
    }

    public void showReport() {
        String report = reportGenerator.buildReport(wallet());
        String fileName = input.readText("Имя файла (Enter - вывод в терминал): ");
        if (fileName == null) {
            return;
        }
        if (fileName.isEmpty()) {
            System.out.print(report);
            return;
        }
        try {
            Path file = Path.of(fileName);
            exportService.saveReport(report, file);
            System.out.println("Отчёт сохранён в файл " + file.toAbsolutePath());
        } catch (IOException | InvalidPathException e) {
            System.out.println("Не удалось сохранить отчёт в файл " + fileName + ": " + e.getMessage());
        }
    }

    public void exportWallet() {
        String fileName = readFileName("Файл для экспорта, например wallet.csv: ");
        if (fileName == null) {
            return;
        }
        try {
            Path file = Path.of(fileName);
            exportService.exportWallet(wallet(), file);
            System.out.println("Кошелёк экспортирован в файл " + file.toAbsolutePath());
        } catch (IOException | InvalidPathException e) {
            System.out.println("Не удалось экспортировать кошелёк в файл " + fileName + ": " + e.getMessage());
        }
    }

    public void importWallet() {
        Wallet imported = null;
        while (imported == null) {
            String fileName = readFileName("Файл для импорта: ");
            if (fileName == null) {
                return;
            }
            try {
                imported = exportService.importWallet(Path.of(fileName));
            } catch (NoSuchFileException e) {
                System.out.println("Файл " + fileName + " не найден");
            } catch (IOException | InvalidPathException e) {
                System.out.println("Не удалось прочитать файл " + fileName + ": " + e.getMessage());
            }
        }
        if (imported.getCategories().isEmpty() && imported.getTransactions().isEmpty()) {
            System.out.println("В файле нет данных кошелька, импорт отменён");
            return;
        }
        Boolean confirm = input.askYesNo("Текущие данные кошелька будут заменены данными из файла (операций: "
                + imported.getTransactions().size() + ", категорий: " + imported.getCategories().size()
                + "). Продолжить? (да/нет): ");
        if (confirm == null || !confirm) {
            return;
        }
        authService.getCurrentUser().setWallet(imported);
        System.out.println("Кошелёк импортирован");
        showLoginSummary();
    }

    public void showStats() {
        while (true) {
            String line = input.readText("Категории через запятую: ");
            if (line == null) {
                return;
            }
            List<String> names = Arrays.stream(line.split(","))
                    .map(String::trim)
                    .filter(name -> !name.isEmpty())
                    .toList();
            if (names.isEmpty()) {
                System.out.println(Messages.CATEGORIES_REQUIRED);
                continue;
            }
            Period period = input.readPeriod("Период, например 01.11.2026-30.11.2026 (Enter - за всё время): ");
            if (period != null) {
                System.out.print(reportGenerator.buildCategoriesReport(wallet(), names, period));
            }
            return;
        }
    }

    private void printAdded(String type, Transaction transaction) {
        System.out.println(type + " добавлен: " + transaction.category() + " " + formatAmount(transaction.amount()));
        System.out.println("Баланс: " + formatAmount(wallet().getBalance()));
    }

    private String readCategoryName() {
        return input.readValid("Категория: ", financeManager::validateCategoryName);
    }

    private String readFileName(String prompt) {
        return input.readValid(prompt, name -> name.isEmpty() ? Messages.FILE_NAME_EMPTY : null);
    }

    private Category readExistingCategory() {
        if (wallet().getCategories().isEmpty()) {
            System.out.println(Messages.CATEGORIES_EMPTY);
            return null;
        }
        String name = input.readValid("Категория: ", value -> wallet().getCategory(value) == null
                ? Messages.CATEGORY_NOT_FOUND.formatted(value) + ". Список категорий: category list"
                : null);
        return name == null ? null : wallet().getCategory(name);
    }

    private Category readCategoryOrCreate() {
        while (true) {
            String name = readCategoryName();
            if (name == null) {
                return null;
            }
            Category category = wallet().getCategory(name);
            if (category != null) {
                return category;
            }
            Boolean create = input.askYesNo("Категория " + name + " не найдена. Создать её? (да/нет): ");
            if (create == null) {
                return null;
            }
            if (create) {
                System.out.println("Категория " + name + " создана");
                return financeManager.addCategory(wallet(), name);
            }
        }
    }

    private void printAlerts(List<String> alerts) {
        for (String alert : alerts) {
            System.out.println("ВНИМАНИЕ: " + alert);
        }
    }

    private Wallet wallet() {
        return authService.getCurrentUser().getWallet();
    }
}
