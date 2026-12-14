package bank;

import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class Bank {

    private final ConcurrentHashMap<Integer, Account> accounts =
            new ConcurrentHashMap<>();

    private final AtomicInteger nextId = new AtomicInteger(1);

    private final TransactionLogger logger =
            new TransactionLogger();

    private final ReentrantReadWriteLock accountsLock =
            new ReentrantReadWriteLock();

    // Создание банковского счёта
    public Account createAccount(long initialBalance) {
        accountsLock.writeLock().lock();

        try {
            int id = nextId.getAndIncrement();
            Account account = new Account(id, initialBalance);

            accounts.put(id, account);

            logger.log(new Transaction(
                    "СОЗДАНИЕ СЧЁТА",
                    0,
                    id,
                    initialBalance,
                    "УСПЕШНО"
            ));

            return account;

        } finally {
            accountsLock.writeLock().unlock();
        }
    }

    // Пополнение счёта
    public void deposit(int accountId, long amount) {
        accountsLock.readLock().lock();

        try {
            Account account = accounts.get(accountId);

            if (account == null) {
                throw new IllegalArgumentException("Счёт не найден");
            }

            account.deposit(amount);

            logger.log(new Transaction(
                    "ПОПОЛНЕНИЕ", 0, accountId, amount, "УСПЕШНО"
            ));

        } finally {
            accountsLock.readLock().unlock();
        }
    }

    // Снятие денег
    public boolean withdraw(int accountId, long amount) {
        accountsLock.readLock().lock();

        try {
            Account account = accounts.get(accountId);

            if (account == null) {
                throw new IllegalArgumentException("Счёт не найден");
            }

            boolean success = account.withdraw(amount);

            logger.log(new Transaction(
                    "СНЯТИЕ",
                    accountId,
                    0,
                    amount,
                    success ? "УСПЕШНО" : "ОТКАЗ"
            ));

            return success;

        } finally {
            accountsLock.readLock().unlock();
        }
    }

    // Перевод между счетами
    public boolean transfer(int fromId, int toId, long amount) {
        accountsLock.readLock().lock();

        try {
            if (amount <= 0 || fromId == toId) {
                logger.log(new Transaction(
                        "ПЕРЕВОД", fromId, toId, amount, "ОТКАЗ"
                ));
                return false;
            }

            Account from = accounts.get(fromId);
            Account to = accounts.get(toId);

            if (from == null || to == null) {
                logger.log(new Transaction(
                        "ПЕРЕВОД", fromId, toId, amount, "ОТКАЗ"
                ));
                return false;
            }

            // Блокируем счета в порядке возрастания ID.
            Account first = fromId < toId ? from : to;
            Account second = fromId < toId ? to : from;

            synchronized (first) {
                synchronized (second) {

                    if (from.getBalance() < amount) {
                        logger.log(new Transaction(
                                "ПЕРЕВОД", fromId, toId,
                                amount, "ОТКАЗ"
                        ));
                        return false;
                    }

                    // Проверяем переполнение до изменения балансов.
                    Math.addExact(to.getBalance(), amount);

                    if (!from.withdraw(amount)) {
                        logger.log(new Transaction(
                                "ПЕРЕВОД", fromId, toId,
                                amount, "ОТКАЗ"
                        ));
                        return false;
                    }

                    to.deposit(amount);

                    logger.log(new Transaction(
                            "ПЕРЕВОД", fromId, toId,
                            amount, "УСПЕШНО"
                    ));

                    return true;
                }
            }

        } catch (ArithmeticException e) {
            logger.log(new Transaction(
                    "ПЕРЕВОД", fromId, toId, amount, "ОТКАЗ"
            ));
            return false;

        } finally {
            accountsLock.readLock().unlock();
        }
    }

    // Получение общей суммы денег
    public long getTotalBalance() {
        accountsLock.writeLock().lock();

        try {
            long total = 0;

            for (Account account : accounts.values()) {
                total = Math.addExact(total, account.getBalance());
            }

            return total;

        } finally {
            accountsLock.writeLock().unlock();
        }
    }

    // Получение журнала операций
    public TransactionLogger getLogger() {
        return logger;
    }

    // Количество счетов
    public int getAccountCount() {
        return accounts.size();
    }
    public boolean hasNegativeBalance() {
        for (Account account : accounts.values()) {
            if (account.getBalance() < 0) {
                return true;
            }
        }

        return false;
    }
    // Вывод балансов всех счетов
    public void printAccounts() {
        System.out.println("\n===== БАНКОВСКИЕ СЧЕТА =====");

        for (Account account : accounts.values()) {
            System.out.println(
                    "Счёт №" + account.getId()
                            + " | Баланс: " + account.getBalance()
            );
        }

        System.out.println("============================");
    }
    public synchronized void saveAccounts(String fileName)
            throws IOException {

        List<String> lines = new ArrayList<>();

        for (Account account : accounts.values()) {
            lines.add(account.getId() + ";" + account.getBalance());
        }

        Files.write(Path.of(fileName), lines);

        System.out.println("Счета успешно сохранены в " + fileName);
    }

    public synchronized boolean loadAccounts(String fileName)
            throws IOException {

        Path path = Path.of(fileName);

        if (!Files.exists(path) || Files.size(path) == 0) {
            return false;
        }

        List<String> lines = Files.readAllLines(path);
        ConcurrentHashMap<Integer, Account> loadedAccounts =
                new ConcurrentHashMap<>();

        int maxId = 0;

        try {
            for (String line : lines) {
                String[] parts = line.split(";");

                if (parts.length != 2) {
                    throw new IOException("Неверный формат файла счетов");
                }

                int id = Integer.parseInt(parts[0]);
                long balance = Long.parseLong(parts[1]);

                if (id <= 0 || balance < 0) {
                    throw new IOException("Некорректные данные счёта");
                }

                Account account = new Account(id, balance);

                if (loadedAccounts.putIfAbsent(id, account) != null) {
                    throw new IOException("Повторяется номер счёта: " + id);
                }

                maxId = Math.max(maxId, id);
            }

            accounts.clear();
            accounts.putAll(loadedAccounts);
            nextId.set(Math.addExact(maxId, 1));

        } catch (NumberFormatException | ArithmeticException e) {
            throw new IOException("Ошибка чтения данных счетов", e);
        }

        System.out.println("Загружено счетов: " + loadedAccounts.size());
        return true;
    }
    public Account findAccount(int accountId) {
        return accounts.get(accountId);
    }
    public boolean deleteAccount(int accountId) {
        accountsLock.writeLock().lock();

        try {
            Account account = accounts.get(accountId);

            if (account == null) {
                return false;
            }

            synchronized (account) {
                if (account.getBalance() != 0) {
                    return false;
                }

                return accounts.remove(accountId, account);
            }

        } finally {
            accountsLock.writeLock().unlock();
        }
    }
}
