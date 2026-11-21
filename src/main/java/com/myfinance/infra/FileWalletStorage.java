package com.myfinance.infra;

import com.myfinance.core.model.Category;
import com.myfinance.core.model.Expense;
import com.myfinance.core.model.Income;
import com.myfinance.core.model.Transaction;
import com.myfinance.core.model.Wallet;
import com.myfinance.core.storage.WalletStorage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FileWalletStorage implements WalletStorage {

    private final Path directory;

    public FileWalletStorage(Path directory) {
        this.directory = directory;
    }

    @Override
    public void save(String login, Wallet wallet) throws IOException {
        Files.createDirectories(directory);
        exportTo(getFile(login), wallet);
    }

    @Override
    public Wallet load(String login) throws IOException {
        Path file = getFile(login);
        if (!Files.exists(file)) {
            return new Wallet();
        }
        return importFrom(file);
    }

    @Override
    public void exportTo(Path file, Wallet wallet) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Category category : wallet.getCategories()) {
            lines.add("CATEGORY;" + category.getName() + ";" + (category.hasBudget() ? category.getBudget() : ""));
        }
        for (Transaction transaction : wallet.getTransactions()) {
            String type = switch (transaction) {
                case Income income -> "INCOME";
                case Expense expense -> "EXPENSE";
            };
            lines.add(type + ";" + transaction.dateTime() + ";" + transaction.category() + ";" + transaction.amount());
        }
        Files.write(file, lines);
    }

    @Override
    public Wallet importFrom(Path file) throws IOException {
        Wallet wallet = new Wallet();
        List<String> lines = Files.readAllLines(file);
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(";", -1);
            try {
                switch (parts[0]) {
                    case "CATEGORY" -> {
                        Category category = new Category(parts[1]);
                        if (!parts[2].isEmpty()) {
                            category.setBudget(Double.parseDouble(parts[2]));
                        }
                        wallet.addCategory(category);
                    }
                    case "INCOME" -> addTransaction(wallet, new Income(Double.parseDouble(parts[3]), parts[2],
                            LocalDateTime.parse(parts[1])));
                    case "EXPENSE" -> addTransaction(wallet, new Expense(Double.parseDouble(parts[3]), parts[2],
                            LocalDateTime.parse(parts[1])));
                    default -> throw new IllegalArgumentException(parts[0]);
                }
            } catch (RuntimeException e) {
                System.out.println("Пропущена повреждённая строка " + (i + 1) + " в файле " + file);
            }
        }
        return wallet;
    }

    private void addTransaction(Wallet wallet, Transaction transaction) {
        if (wallet.getCategory(transaction.category()) == null) {
            wallet.addCategory(new Category(transaction.category()));
        }
        wallet.addTransaction(transaction);
    }

    private Path getFile(String login) {
        return directory.resolve(login + ".txt");
    }
}
