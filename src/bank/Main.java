package bank;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Bank bank = new Bank();
        Scanner scanner = new Scanner(System.in);

        try {
            boolean loaded = bank.loadAccounts("accounts.txt");

            if (!loaded) {
                System.out.println("Файл счетов не найден. Создаём 10 счетов.");

                for (int i = 0; i < 10; i++) {
                    bank.createAccount(10000);
                }
            }
            bank.getLogger().loadFromFile("transactions.txt");
        } catch (java.io.IOException e) {
            System.out.println("Ошибка загрузки счетов: " + e.getMessage());
            scanner.close();
            return;
        }

        boolean running = true;

        while (running) {
            System.out.println("\n========== БАНКОВСКАЯ СИСТЕМА ==========");
            System.out.println("1. Создать счёт");
            System.out.println("2. Посмотреть все счета");
            System.out.println("3. Пополнить счёт");
            System.out.println("4. Снять деньги");
            System.out.println("5. Перевести деньги");
            System.out.println("6. Посмотреть журнал транзакций");
            System.out.println("7. Посмотреть статистику");
            System.out.println("8. Проверить общую сумму банка");
            System.out.println("9. Найти счёт по номеру");
            System.out.println("10. История операций счёта");
            System.out.println("11. Удалить счёт");
            System.out.println("12. Экспорт отчёта банка");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            int choice;

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите число.");
                continue;
            }

            try {
                switch (choice) {

                    case 1 -> {
                        System.out.print("Начальный баланс: ");
                        long balance = Long.parseLong(scanner.nextLine());

                        Account account = bank.createAccount(balance);

                        System.out.println(
                                "Счёт создан. Номер: " + account.getId()
                        );
                    }

                    case 2 -> bank.printAccounts();

                    case 3 -> {
                        System.out.print("Номер счёта: ");
                        int id = Integer.parseInt(scanner.nextLine());

                        System.out.print("Сумма пополнения: ");
                        long amount = Long.parseLong(scanner.nextLine());

                        bank.deposit(id, amount);
                        System.out.println("Счёт успешно пополнен.");
                    }

                    case 4 -> {
                        System.out.print("Номер счёта: ");
                        int id = Integer.parseInt(scanner.nextLine());

                        System.out.print("Сумма снятия: ");
                        long amount = Long.parseLong(scanner.nextLine());

                        boolean success = bank.withdraw(id, amount);

                        System.out.println(
                                success
                                        ? "Деньги успешно сняты."
                                        : "Операция отклонена."
                        );
                    }

                    case 5 -> {
                        System.out.print("Счёт отправителя: ");
                        int from = Integer.parseInt(scanner.nextLine());

                        System.out.print("Счёт получателя: ");
                        int to = Integer.parseInt(scanner.nextLine());

                        System.out.print("Сумма перевода: ");
                        long amount = Long.parseLong(scanner.nextLine());

                        boolean success = bank.transfer(from, to, amount);

                        System.out.println(
                                success
                                        ? "Перевод успешно выполнен."
                                        : "Перевод отклонён."
                        );
                    }

                    case 6 -> bank.getLogger().printAll();

                    case 7 -> bank.getLogger().printStatistics();

                    case 8 -> {
                        System.out.println(
                                "Общая сумма банка: "
                                        + bank.getTotalBalance()
                        );

                        System.out.println(
                                "Отрицательные балансы: "
                                        + bank.hasNegativeBalance()
                        );
                    }

                    case 9 -> {
                        System.out.print("Введите номер счёта: ");
                        int id = Integer.parseInt(scanner.nextLine());

                        Account account = bank.findAccount(id);

                        if (account == null) {
                            System.out.println("Счёт не найден.");
                        } else {
                            System.out.println("Найден счёт:");
                            System.out.println(account);
                        }
                    }

                    case 10 -> {
                        System.out.print("Введите номер счёта: ");
                        int id = Integer.parseInt(scanner.nextLine());

                        if (bank.findAccount(id) == null) {
                            System.out.println("Счёт не найден.");
                        } else {
                            bank.getLogger().printAccountHistory(id);
                        }
                    }

                    case 11 -> {
                        System.out.print("Введите номер счёта: ");
                        int id = Integer.parseInt(scanner.nextLine());

                        boolean deleted = bank.deleteAccount(id);

                        if (deleted) {
                            System.out.println("Счёт успешно удалён.");
                        } else {
                            System.out.println(
                                    "Удаление невозможно: счёт не найден "
                                            + "или его баланс не равен нулю."
                            );
                        }
                    }

                    case 12 -> {
                        try {
                            bank.getLogger().exportReport("bank_report.txt");
                        } catch (java.io.IOException e) {
                            System.out.println(
                                    "Ошибка создания отчёта: " + e.getMessage()
                            );
                        }
                    }

                    case 0 -> {
                        bank.saveAccounts("accounts.txt");

                        bank.getLogger().printAll();
                        bank.getLogger().saveToFile("transactions.txt");

                        System.out.println("Работа программы завершена.");
                        running = false;
                    }

                    default -> System.out.println("Неизвестная команда.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Ошибка: неверный формат числа.");
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (ArithmeticException e) {
                System.out.println("Ошибка: переполнение числового значения.");
            } catch (java.io.IOException e) {
                System.out.println("Ошибка сохранения журнала: "
                        + e.getMessage());
            }
        }

        scanner.close();
    }
}