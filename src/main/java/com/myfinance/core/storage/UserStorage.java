package com.myfinance.core.storage;

import com.myfinance.core.model.User;

import java.io.IOException;

public interface UserStorage {

    boolean userExists(String login);

    boolean checkUser(String login, String password);

    User getUser(String login);

    User addUser(User user);

    void load() throws IOException;

    void save() throws IOException;
}
