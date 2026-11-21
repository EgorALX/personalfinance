package com.myfinance.infra;

import com.myfinance.core.model.User;
import com.myfinance.core.storage.UserStorage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FileUserStorage implements UserStorage {

    private final Path file;
    private final Map<String, User> users = new HashMap<>();

    public FileUserStorage(Path file) {
        this.file = file;
    }

    @Override
    public boolean userExists(String login) {
        return users.containsKey(login.toLowerCase());
    }

    @Override
    public boolean checkUser(String login, String password) {
        User user = getUser(login);
        if (user == null) {
            return false;
        }
        return user.getPassword().equals(password);
    }

    @Override
    public User getUser(String login) {
        return users.get(login.toLowerCase());
    }

    @Override
    public User addUser(User user) {
        UUID newId = UUID.randomUUID();
        user.setId(newId);
        users.put(user.getLogin().toLowerCase(), user);
        return user;
    }

    @Override
    public void load() throws IOException {
        if (!Files.exists(file)) {
            return;
        }
        List<String> lines = Files.readAllLines(file);
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(";", 3);
            try {
                User user = new User();
                user.setId(UUID.fromString(parts[0]));
                user.setLogin(parts[1]);
                user.setPassword(parts[2]);
                users.put(user.getLogin().toLowerCase(), user);
            } catch (RuntimeException e) {
                System.out.println("Пропущена повреждённая строка " + (i + 1) + " в файле " + file);
            }
        }
    }

    @Override
    public void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (User user : users.values()) {
            lines.add(user.getId() + ";" + user.getLogin() + ";" + user.getPassword());
        }
        Files.createDirectories(file.toAbsolutePath().getParent());
        Files.write(file, lines);
    }
}
