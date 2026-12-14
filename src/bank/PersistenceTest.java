package bank;

import java.nio.file.Files;
import java.nio.file.Path;

public class PersistenceTest {

    public static void main(String[] args) throws Exception {

        Path testDirectory =
                Files.createTempDirectory("bank-test-");

        String accountsFile =
                testDirectory.resolve("accounts.txt").toString();

        String transactionsFile =
                testDirectory.resolve("transactions.txt").toString();

        System.out.println("===== ТЕСТ СОХРАНЕНИЯ ДАННЫХ =====");

        // Создаём первый банк
        Bank bank1 = new Bank();

        Account account1 = bank1.createAccount(10000);
        Account account2 = bank1.createAccount(20000);

        bank1.deposit(account1.getId(), 500);
        bank1.transfer(account1.getId(), account2.getId(), 1000);

        long balance1 = account1.getBalance();
        long balance2 = account2.getBalance();

        int transactionCount =
                bank1.getLogger().getTransactionCount();

        // Сохраняем данные
        bank1.saveAccounts(accountsFile);
        bank1.getLogger().saveToFile(transactionsFile);

        System.out.println("\nДанные сохранены.");

        // Создаём новый банк — имитируем перезапуск
        Bank bank2 = new Bank();

        bank2.loadAccounts(accountsFile);
        bank2.getLogger().loadFromFile(transactionsFile);

        Account restored1 =
                bank2.findAccount(account1.getId());

        Account restored2 =
                bank2.findAccount(account2.getId());

        // Проверяем восстановленные балансы
        check(restored1 != null,
                "Первый счёт не восстановлен");

        check(restored2 != null,
                "Второй счёт не восстановлен");

        check(restored1.getBalance() == balance1,
                "Баланс первого счёта изменился");

        check(restored2.getBalance() == balance2,
                "Баланс второго счёта изменился");

        // Проверяем журнал
        check(
                bank2.getLogger().getTransactionCount()
                        == transactionCount,
                "Количество транзакций изменилось"
        );

        // Проверяем продолжение нумерации
        Account newAccount = bank2.createAccount(5000);

        check(newAccount.getId() > account2.getId(),
                "Нумерация счетов восстановлена неправильно");

        System.out.println("\n===== РЕЗУЛЬТАТЫ =====");

        System.out.println("Первый баланс восстановлен: "
                + restored1.getBalance());

        System.out.println("Второй баланс восстановлен: "
                + restored2.getBalance());

        System.out.println("Транзакций восстановлено: "
                + bank2.getLogger().getTransactionCount());

        System.out.println("Номер нового счёта: "
                + newAccount.getId());

        System.out.println("Сохранность данных: true");

        System.out.println("======================");

        System.out.println("\nВСЕ ТЕСТЫ ПРОЙДЕНЫ УСПЕШНО!");

    }

    private static void check(
            boolean condition, String message) {

        if (!condition) {
            throw new AssertionError(message);
        }
    }
}