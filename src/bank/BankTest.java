package bank;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class BankTest {

    public static void main(String[] args) throws Exception {

        Bank bank = new Bank();

        // Создаём 10 счетов
        for (int i = 0; i < 10; i++) {
            bank.createAccount(10000);
        }

        long initialBalance = bank.getTotalBalance();

        int threadCount = 10;
        int transfersPerThread = 1000;

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        List<Future<?>> tasks = new ArrayList<>();
        AtomicInteger successfulTransfers = new AtomicInteger();

        System.out.println("Начало многопоточного тестирования...");

        try {
            for (int i = 0; i < threadCount; i++) {

                Future<?> task = executor.submit(() -> {

                    for (int j = 0; j < transfersPerThread; j++) {

                        int from = ThreadLocalRandom.current()
                                .nextInt(1, 11);

                        int to = ThreadLocalRandom.current()
                                .nextInt(1, 11);

                        long amount = ThreadLocalRandom.current()
                                .nextLong(1, 101);

                        if (bank.transfer(from, to, amount)) {
                            successfulTransfers.incrementAndGet();
                        }
                    }
                });

                tasks.add(task);
            }

            for (Future<?> task : tasks) {
                task.get();
            }

        } finally {
            executor.shutdown();

            if (!executor.awaitTermination(1, TimeUnit.MINUTES)) {
                executor.shutdownNow();
                throw new IllegalStateException(
                        "Потоки не завершились вовремя"
                );
            }
        }

        long finalBalance = bank.getTotalBalance();

        System.out.println("\n===== РЕЗУЛЬТАТЫ ТЕСТА =====");

        System.out.println("Количество счетов: "
                + bank.getAccountCount());

        System.out.println("Всего попыток переводов: "
                + (threadCount * transfersPerThread));

        System.out.println("Успешных переводов: "
                + successfulTransfers.get());

        System.out.println("Начальная сумма: " + initialBalance);

        System.out.println("Конечная сумма: " + finalBalance);

        System.out.println("Сумма сохранена: "
                + (initialBalance == finalBalance));

        System.out.println("Есть отрицательные балансы: "
                + bank.hasNegativeBalance());

        System.out.println("============================");

        check(bank.getAccountCount() == 10,
                "Количество счетов изменилось");

        check(initialBalance == finalBalance,
                "Общая сумма денег изменилась");

        check(!bank.hasNegativeBalance(),
                "Обнаружен отрицательный баланс");

        check(!bank.transfer(1, 1, 100),
                "Самоперевод не был отклонён");

        check(!bank.transfer(1, 2, -100),
                "Отрицательная сумма не была отклонена");

        System.out.println("\nВСЕ ТЕСТЫ ПРОЙДЕНЫ УСПЕШНО!");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}