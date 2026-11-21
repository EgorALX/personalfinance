package com.myfinance.core.service;

import com.myfinance.core.model.Wallet;
import com.myfinance.core.storage.WalletStorage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

public class ExportService {

    private final WalletStorage walletStorage;

    public ExportService(WalletStorage walletStorage) {
        this.walletStorage = walletStorage;
    }

    public void exportWallet(Wallet wallet, Path file) throws IOException {
        walletStorage.exportTo(file, wallet);
    }

    public Wallet importWallet(Path file) throws IOException {
        if (!Files.isRegularFile(file)) {
            throw new NoSuchFileException(file.toString());
        }
        return walletStorage.importFrom(file);
    }

    public void saveReport(String report, Path file) throws IOException {
        Files.writeString(file, report);
    }
}
