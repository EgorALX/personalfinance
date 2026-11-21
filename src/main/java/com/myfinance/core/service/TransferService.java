package com.myfinance.core.service;

import com.myfinance.core.Messages;
import com.myfinance.core.model.User;
import com.myfinance.core.model.Wallet;
import com.myfinance.core.storage.UserStorage;
import com.myfinance.core.storage.WalletStorage;

import java.io.IOException;

public class TransferService {

    public static final String TRANSFER_CATEGORY = "Переводы";

    private final UserStorage userStorage;
    private final WalletStorage walletStorage;
    private final FinanceManager financeManager;

    public TransferService(UserStorage userStorage, WalletStorage walletStorage, FinanceManager financeManager) {
        this.userStorage = userStorage;
        this.walletStorage = walletStorage;
        this.financeManager = financeManager;
    }

    public String transfer(User sender, String recipientLogin, double amount) throws IOException {
        User recipient = userStorage.getUser(recipientLogin);
        if (recipient == null) {
            return Messages.USER_NOT_FOUND.formatted(recipientLogin);
        }
        if (recipient.getLogin().equals(sender.getLogin())) {
            return Messages.TRANSFER_TO_SELF;
        }
        if (amount > sender.getWallet().getBalance()) {
            return Messages.NOT_ENOUGH_MONEY;
        }
        Wallet recipientWallet = walletStorage.load(recipient.getLogin());
        financeManager.addIncome(recipientWallet, TRANSFER_CATEGORY, amount);
        walletStorage.save(recipient.getLogin(), recipientWallet);
        financeManager.addExpense(sender.getWallet(), TRANSFER_CATEGORY, amount);
        return null;
    }
}
