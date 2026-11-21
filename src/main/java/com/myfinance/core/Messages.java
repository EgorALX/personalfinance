package com.myfinance.core;

public final class Messages {

    public static final String UNKNOWN_COMMAND = "Неизвестная команда: %s. Введите help для списка команд";
    public static final String UNKNOWN_ACTION = "Неизвестное действие: %s. Подробнее: help %s";
    public static final String LOGIN_REQUIRED = "Сначала войдите в аккаунт (login)";

    public static final String LOGIN_EMPTY = "Логин не может быть пустым";
    public static final String LOGIN_TOO_LONG = "Логин должен быть не длиннее %d символов";
    public static final String LOGIN_INVALID = "Логин может содержать только латинские буквы, цифры и _";
    public static final String USER_EXISTS = "Пользователь %s уже существует";
    public static final String PASSWORD_INVALID = "Пароль должен быть не короче %d символов и без пробелов";
    public static final String USER_NOT_FOUND = "Пользователь %s не найден";
    public static final String TRANSFER_TO_SELF = "Нельзя перевести деньги самому себе";
    public static final String NOT_ENOUGH_MONEY = "Недостаточно средств для перевода";
    public static final String LOGIN_OR_PASSWORD_EMPTY = "Логин и пароль не могут быть пустыми";
    public static final String WRONG_CREDENTIALS = "Неверный логин или пароль. Попробуйте снова или введите cancel";

    public static final String CATEGORIES_EMPTY = "Категорий пока нет";
    public static final String CATEGORY_EMPTY ="Категория не может быть пустой";
    public static final String CATEGORY_TOO_LONG = "Название категории должно быть не длиннее %d символов";
    public static final String CATEGORY_SEMICOLON = "Категория не должна содержать символ ;";
    public static final String CATEGORY_EXISTS = "Категория %s уже существует";
    public static final String CATEGORY_NOT_FOUND = "Категория %s не найдена";
    public static final String CATEGORY_SAME_NAME = "Новое название совпадает с текущим";
    public static final String CATEGORY_HAS_OPERATIONS =
            "Нельзя удалить категорию %s: по ней есть операции (%d). Можно переименовать её командой category rename";
    public static final String NO_BUDGET = "У категории %s нет бюджета";
    public static final String NO_CATEGORIES_FOUND = "Ни одна из указанных категорий не найдена";
    public static final String NO_OPERATIONS = "По выбранным категориям нет операций";
    public static final String NO_OPERATIONS_IN_PERIOD = "По выбранным категориям нет операций за этот период";
    public static final String CATEGORIES_REQUIRED = "Укажите хотя бы одну категорию, например: Еда, Такси";

    public static final String AMOUNT_FORMAT =
            "Введите положительное число, не больше 2 знаков после запятой, например 1500 или 99.90";
    public static final String AMOUNT_ZERO = "Сумма должна быть больше нуля";
    public static final String AMOUNT_TOO_BIG = "Сумма не должна превышать 1 000 000 000";
    public static final String PERIOD_FORMAT = "Введите период в формате 01.11.2026-30.11.2026";
    public static final String PERIOD_ORDER = "Начало периода не может быть позже конца";
    public static final String DATE_INVALID = "Неверная дата. Формат: дд.мм.гггг, например 01.11.2026";
    public static final String ANSWER_YES_NO = "Ответьте да или нет";
    public static final String FILE_NAME_EMPTY = "Имя файла не может быть пустым";

    public static final String BUDGET_EXCEEDED = "Превышен бюджет по категории %s: потрачено %s из %s, перерасход %s";
    public static final String BUDGET_EXHAUSTED = "Бюджет по категории %s исчерпан: %s";
    public static final String BUDGET_WARNING = "Израсходовано %d%% бюджета по категории %s, осталось %s";
    public static final String EXPENSES_EXCEED_INCOME = "Расходы превысили доходы на %s";
    public static final String ZERO_BALANCE = "Баланс равен нулю: все доходы израсходованы";

    private Messages() {
    }
}
