package com.myfinance.cli;

import com.myfinance.core.Messages;
import com.myfinance.core.model.Period;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;
import java.util.function.Function;

public class InputReader {

    private static final double MAX_AMOUNT = 1_000_000_000;
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final Scanner scanner;

    public InputReader(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine() {
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    public String readText(String prompt) {
        System.out.print(prompt);
        String input = readLine();
        if (input == null) {
            return null;
        }
        if (input.equalsIgnoreCase("cancel")) {
            System.out.println("Отменено");
            return null;
        }
        return input;
    }

    public String readValid(String prompt, Function<String, String> validator) {
        while (true) {
            String input = readText(prompt);
            if (input == null) {
                return null;
            }
            String error = validator.apply(input);
            if (error == null) {
                return input;
            }
            System.out.println(error);
        }
    }

    public Double readAmount(String prompt) {
        while (true) {
            String input = readText(prompt);
            if (input == null) {
                return null;
            }
            if (!input.matches("\\d+([.,]\\d{1,2})?")) {
                System.out.println(Messages.AMOUNT_FORMAT);
                continue;
            }
            double amount = Double.parseDouble(input.replace(',', '.'));
            if (amount == 0) {
                System.out.println(Messages.AMOUNT_ZERO);
            } else if (amount > MAX_AMOUNT) {
                System.out.println(Messages.AMOUNT_TOO_BIG);
            } else {
                return amount;
            }
        }
    }

    public Period readPeriod(String prompt) {
        while (true) {
            String input = readText(prompt);
            if (input == null) {
                return null;
            }
            if (input.isEmpty()) {
                return Period.allTime();
            }
            String[] parts = input.split("-", -1);
            if (parts.length != 2) {
                System.out.println(Messages.PERIOD_FORMAT);
                continue;
            }
            try {
                LocalDate from = parts[0].isBlank() ? null : LocalDate.parse(parts[0].trim(), DATE_FORMAT);
                LocalDate to = parts[1].isBlank() ? null : LocalDate.parse(parts[1].trim(), DATE_FORMAT);
                if (from != null && to != null && from.isAfter(to)) {
                    System.out.println(Messages.PERIOD_ORDER);
                } else {
                    return new Period(from, to);
                }
            } catch (DateTimeParseException e) {
                System.out.println(Messages.DATE_INVALID);
            }
        }
    }

    public Boolean askYesNo(String question) {
        while (true) {
            String answer = readText(question);
            if (answer == null) {
                return null;
            }
            switch (answer.toLowerCase()) {
                case "да", "д", "yes", "y" -> {
                    return true;
                }
                case "нет", "н", "no", "n" -> {
                    return false;
                }
                default -> System.out.println(Messages.ANSWER_YES_NO);
            }
        }
    }
}
