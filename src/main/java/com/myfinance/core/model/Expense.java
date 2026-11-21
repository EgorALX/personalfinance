package com.myfinance.core.model;

import java.time.LocalDateTime;

public record Expense(double amount, String category, LocalDateTime dateTime) implements Transaction {
}
