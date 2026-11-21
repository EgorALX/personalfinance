package com.myfinance.core.service;

public enum Column {
    DATE("Дата"),
    TYPE("Тип"),
    CATEGORY("Категория"),
    AMOUNT("Сумма"),
    INCOME("Доходы"),
    EXPENSE("Расходы"),
    BUDGET("Бюджет"),
    SPENT("Потрачено"),
    REMAINING("Остаток"),
    TOTAL("Итого");

    private final String title;

    Column(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}
