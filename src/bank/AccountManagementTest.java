package bank;

public class AccountManagementTest {

    public static void main(String[] args) {

        Bank bank = new Bank();

        Account account1 = bank.createAccount(10000);
        Account account2 = bank.createAccount(0);

        System.out.println("===== ТЕСТ УПРАВЛЕНИЯ СЧЕТАМИ =====");

        // Проверяем поиск
        check(bank.findAccount(account1.getId()) != null,
                "Поиск существующего счёта не работает");

        check(bank.findAccount(9999) == null,
                "Несуществующий счёт найден");

        System.out.println("Поиск счетов: OK");

        // Нельзя удалить счёт с деньгами
        check(!bank.deleteAccount(account1.getId()),
                "Удалён счёт с ненулевым балансом");

        System.out.println("Защита баланса: OK");

        // Можно удалить пустой счёт
        check(bank.deleteAccount(account2.getId()),
                "Пустой счёт не удалён");

        check(bank.findAccount(account2.getId()) == null,
                "Удалённый счёт всё ещё существует");

        System.out.println("Удаление пустого счёта: OK");

        // История операций должна сохраниться
        check(bank.getLogger().getTransactionCount() == 2,
                "История операций потеряна");

        System.out.println("Сохранение истории: OK");

        // Проверка общей суммы
        check(bank.getTotalBalance() == 10000,
                "Общая сумма банка изменилась");

        System.out.println("Сохранность денег: OK");

        System.out.println("\nВСЕ ТЕСТЫ ПРОЙДЕНЫ УСПЕШНО!");
    }

    private static void check(
            boolean condition, String message) {

        if (!condition) {
            throw new AssertionError(message);
        }
    }
}