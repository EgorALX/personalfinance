package com.myfinance.cli;

public enum Command {
    REGISTER("register", Group.ACCOUNT, false, "регистрация нового пользователя",
            "register", "Логин: Egor1", "Пароль: 1234"),
    LOGIN("login", Group.ACCOUNT, false, "вход в аккаунт, кошелёк загружается из файла",
            "login", "Логин: Egor1", "Пароль: 1234"),
    LOGOUT("logout", Group.ACCOUNT, true, "выход из аккаунта, кошелёк сохраняется в файл"),

    INCOME("income", Group.OPERATIONS, true, "добавить доход",
            "income", "Категория: Зарплата", "Сумма: 20000"),
    EXPENSE("expense", Group.OPERATIONS, true, "добавить расход",
            "expense", "Категория: Еда", "Сумма: 350,50"),
    BALANCE("balance", Group.OPERATIONS, true, "баланс, общий доход и общие расходы"),
    HISTORY("history", Group.OPERATIONS, true, "таблица всех операций"),
    TRANSFER("transfer", Group.OPERATIONS, true, "перевод другому пользователю по логину",
            "transfer", "Получатель: Egor2", "Сумма: 500"),

    CATEGORY("category", Group.CATEGORIES, true, "работа с категориями",
            "category           список категорий и их бюджетов",
            "category add       создать категорию",
            "category rename    переименовать категорию",
            "category delete    удалить категорию, по которой нет операций"),
    BUDGET("budget", Group.CATEGORIES, true, "бюджеты категорий",
            "budget             задать или изменить бюджет категории",
            "budget delete      убрать бюджет категории"),

    REPORT("report", Group.REPORTS, true, "полный отчёт в терминал или в файл",
            "report", "Имя файла (Enter - вывод в терминал): report.txt"),
    STATS("stats", Group.REPORTS, true, "подсчёт по нескольким категориям и за период",
            "stats", "Категории через запятую: Еда, Такси",
            "Период, например 01.11.2026-30.11.2026 (Enter - за всё время): 01.11.2026-30.11.2026"),
    EXPORT("export", Group.REPORTS, true, "сохранить кошелёк в CSV-файл",
            "export", "Файл для экспорта, например wallet.csv: wallet.csv"),
    IMPORT("import", Group.REPORTS, true, "загрузить кошелёк из CSV-файла",
            "import", "Файл для импорта: wallet.csv"),

    HELP("help", Group.OTHER, false, "список команд или справка по одной команде",
            "help", "help stats"),
    EXIT("exit", Group.OTHER, false, "выход из программы, кошелёк сохраняется");

    public enum Group {
        ACCOUNT("Аккаунт"),
        OPERATIONS("Операции"),
        CATEGORIES("Категории и бюджеты"),
        REPORTS("Отчёты и файлы"),
        OTHER("Прочее");

        private final String title;

        Group(String title) {
            this.title = title;
        }

        @Override
        public String toString() {
            return title;
        }
    }

    private final String name;
    private final Group group;
    private final boolean requiresLogin;
    private final String description;
    private final String[] details;

    Command(String name, Group group, boolean requiresLogin, String description, String... details) {
        this.name = name;
        this.group = group;
        this.requiresLogin = requiresLogin;
        this.description = description;
        this.details = details;
    }

    public static Command find(String name) {
        for (Command command : values()) {
            if (command.name.equalsIgnoreCase(name)) {
                return command;
            }
        }
        return null;
    }

    public String getName() {
        return name;
    }

    public Group getGroup() {
        return group;
    }

    public boolean requiresLogin() {
        return requiresLogin;
    }

    public String getDescription() {
        return description;
    }

    public String[] getDetails() {
        return details;
    }
}
