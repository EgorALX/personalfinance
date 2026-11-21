package com.myfinance.core.storage;

import com.myfinance.core.model.Wallet;

import java.io.IOException;
import java.nio.file.Path;

public interface WalletStorage {

    void save(String login, Wallet wallet) throws IOException;

    Wallet load(String login) throws IOException;

    void exportTo(Path file, Wallet wallet) throws IOException;

    Wallet importFrom(Path file) throws IOException;
}
