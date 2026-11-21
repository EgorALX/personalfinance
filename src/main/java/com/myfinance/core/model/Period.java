package com.myfinance.core.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Period(LocalDate from, LocalDate to) {

    public static Period allTime() {
        return new Period(null, null);
    }

    public boolean isAllTime() {
        return from == null && to == null;
    }

    public boolean contains(LocalDateTime dateTime) {
        LocalDate date = dateTime.toLocalDate();
        return (from == null || !date.isBefore(from)) && (to == null || !date.isAfter(to));
    }
}
