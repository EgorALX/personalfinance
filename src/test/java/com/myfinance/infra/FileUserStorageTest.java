package com.myfinance.infra;

import com.myfinance.core.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileUserStorageTest {

    @TempDir
    Path tempDir;

    private User user(String login, String password) {
        User user = new User();
        user.setLogin(login);
        user.setPassword(password);
        return user;
    }

    @Test
    void checkUserPassword() {
        FileUserStorage storage = new FileUserStorage(tempDir.resolve("users.txt"));
        storage.addUser(user("Egor1", "1234"));

        assertTrue(storage.checkUser("Egor1", "1234"));
        assertFalse(storage.checkUser("Egor1", "4321"));
        assertFalse(storage.checkUser("Egor2", "1234"));
    }

    @Test
    void loginIgnoresCase() {
        FileUserStorage storage = new FileUserStorage(tempDir.resolve("users.txt"));
        storage.addUser(user("Egor1", "1234"));

        assertTrue(storage.userExists("egor1"));
        assertTrue(storage.checkUser("EGOR1", "1234"));
        assertEquals("Egor1", storage.getUser("egor1").getLogin());
    }

    @Test
    void usersAreSavedAndLoaded() throws Exception {
        Path file = tempDir.resolve("data").resolve("users.txt");
        FileUserStorage storage = new FileUserStorage(file);
        User first = storage.addUser(user("Egor1", "1234"));
        storage.addUser(user("Egor2", "qwerty"));
        storage.save();

        FileUserStorage loaded = new FileUserStorage(file);
        loaded.load();

        assertTrue(loaded.userExists("Egor1"));
        assertTrue(loaded.checkUser("Egor2", "qwerty"));
        assertEquals(first.getId(), loaded.getUser("Egor1").getId());
    }

    @Test
    void corruptedLineIsSkipped() throws Exception {
        Path file = tempDir.resolve("users.txt");
        Files.write(file, List.of("broken line", "4f9c1c2e-6d3a-4c55-9a3b-2a1e7f0c8d11;Egor1;1234"));

        FileUserStorage storage = new FileUserStorage(file);
        storage.load();

        assertTrue(storage.userExists("Egor1"));
        assertFalse(storage.userExists("broken line"));
    }

    @Test
    void missingFileMeansNoUsers() throws Exception {
        FileUserStorage storage = new FileUserStorage(tempDir.resolve("users.txt"));

        storage.load();

        assertFalse(storage.userExists("Egor1"));
    }
}
