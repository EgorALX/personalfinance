package com.myfinance.cli;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandTest {

    @Test
    void commandIsFoundIgnoringCase() {
        assertEquals(Command.EXPENSE, Command.find("expense"));
        assertEquals(Command.EXPENSE, Command.find("EXPENSE"));
        assertNull(Command.find("unknown"));
    }

    @Test
    void financeCommandsRequireLogin() {
        assertTrue(Command.INCOME.requiresLogin());
        assertTrue(Command.CATEGORY.requiresLogin());
        assertFalse(Command.REGISTER.requiresLogin());
        assertFalse(Command.HELP.requiresLogin());
    }
}
