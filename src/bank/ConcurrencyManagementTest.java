package bank;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrencyManagementTest {

    public static void main(String[] args) throws Exception {

        Bank bank = new Bank();

        // Создаём 10 основных счетов.
        for (int i = 0; i < 10; i++) {
            bank.createAccount(10000);
        }

        // Создаём отдельный пустой счёт для удаления.
        Account emptyAccount = bank.createAccount(0);
        int emptyAccountId = emptyAccount.getId();

        long initialBalance = bank.getTotalBalance();

        int threadCount = 10;
        int transfersPerThread = 1000;

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount + 1);

        CountDownLatch start = new CountDownLatch(1);

        AtomicInteger successfulTransfers =
                new AtomicInteger();

        try {

            // Запускаем потоки переводов.
            for (int i = 0; i < threadCount; i++) {

                executor.submit(() -> {
                    try {
                        start.await();

                        for (int j = 0; j < transfersPerThread; j++) {

                            int from = ThreadLocalRandom.current()
                                    .nextInt(1, 11);

                            int to;

                            do {
                                to = ThreadLocalRandom.current()
                                        .nextInt(1, 11);
                            } while (to == from);

                            if (bank.transfer(from, to, 1)) {
                                successfulTransfers.incrementAndGet();
                            }
                        }

                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }

            // Запускаем удаление отдельного счёта.
            Future<Boolean> deleteResult = executor.submit(() -> {
                start.await();
                return bank.deleteAccount(emptyAccountId);
            });

            // Одновременный старт всех задач.
            start.countDown();

            executor.shutdown();

            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                throw new RuntimeException("Тест не завершился вовремя");
            }

            // Проверяем результат удаления.
            if (!deleteResult.get()) {
                throw new AssertionError("Счёт не был удалён");
            }

            if (bank.findAccount(emptyAccountId) != null) {
                throw new AssertionError("Удалённый счёт всё ещё существует");
            }

            // Проверяем общую сумму.
            if (bank.getTotalBalance() != initialBalance) {
                throw new AssertionError("Изменилась общая сумма банка");
            }

            // Проверяем отсутствие отрицательных балансов.
            if (bank.hasNegativeBalance()) {
                throw new AssertionError("Обнаружен отрицательный баланс");
            }

            System.out.println("=== РЕЗУЛЬТАТ ТЕСТА ===");
            System.out.println("Успешных переводов: "
                    + successfulTransfers.get());
            System.out.println("Удаление счёта: успешно");
            System.out.println("Общая сумма: "
                    + bank.getTotalBalance());
            System.out.println("Количество счетов: "
                    + bank.getAccountCount());
            System.out.println("Отрицательных балансов нет");
            System.out.println("ТЕСТ ПРОЙДЕН!");

        } finally {
            if (!executor.isTerminated()) {
                executor.shutdownNow();
            }
        }
    }
}