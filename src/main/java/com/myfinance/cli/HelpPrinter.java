package com.myfinance.cli;

import com.myfinance.core.Messages;

import java.util.Arrays;
import java.util.stream.Collectors;

public class HelpPrinter {

    public void print(String commandName) {
        if (commandName.isEmpty()) {
            printAll();
        } else {
            printCommand(commandName);
        }
    }

    private void printAll() {
        System.out.println("Команды:");
        for (Command.Group group : Command.Group.values()) {
            String names = Arrays.stream(Command.values())
                    .filter(command -> command.getGroup() == group)
                    .map(Command::getName)
                    .collect(Collectors.joining(", "));
            System.out.printf("%-21s %s%n", group + ":", names);
        }
        System.out.println();
        System.out.println("Подробнее о команде: help <команда>, например help category");
        System.out.println("Отменить ввод на любом шаге: cancel");
    }

    private void printCommand(String commandName) {
        Command command = Command.find(commandName);
        if (command == null) {
            System.out.println(Messages.UNKNOWN_COMMAND.formatted(commandName));
            return;
        }
        System.out.println(command.getName() + " - " + command.getDescription());
        if (command.getDetails().length > 0) {
            System.out.println();
            for (String line : command.getDetails()) {
                System.out.println(line);
            }
        }
    }
}
