package com.myfinance.core.model;

import java.time.LocalDateTime;

public sealed interface Transaction permits Income, Expense {

    double amount();

    String category();

    LocalDateTime dateTime();
}
