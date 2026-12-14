package bank;


import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class TransactionLogger {

    private final List<Transaction> transactions =
            new ArrayList<>();

    // Добавление транзакции
    public synchronized void log(Transaction transaction) {
        transactions.add(transaction);
    }

    // Вывод журнала в консоль
    public synchronized void printAll() {
        System.out.println("\n===== ЖУРНАЛ ТРАНЗАКЦИЙ =====");

        for (Transaction transaction : transactions) {
            System.out.println(transaction);
        }

        System.out.println("=============================");
    }

    // Количество транзакций
    public synchronized int getTransactionCount() {
        return transactions.size();
    }

    // Сохранение журнала в файл
    public synchronized void saveToFile(String fileName)
            throws IOException {

        List<String> lines = new ArrayList<>();

        lines.add("===== ЖУРНАЛ БАНКОВСКИХ ТРАНЗАКЦИЙ =====");

        for (Transaction transaction : transactions) {
            lines.add(transaction.toString());
        }

        lines.add("Всего операций: " + transactions.size());

        Files.write(
                Path.of(fileName),
                lines,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );

        System.out.println(
                "Журнал успешно сохранён в файл: " + fileName
        );
    }
    // Вывод статистики операций
    public synchronized void printStatistics() {

        int transfersSuccess = 0;
        int transfersFailed = 0;
        int deposits = 0;
        int withdrawals = 0;

        for (Transaction transaction : transactions) {

            String type = transaction.getType();
            String status = transaction.getStatus();

            if (type.equals("ПЕРЕВОД")) {
                if (status.equals("УСПЕШНО")) {
                    transfersSuccess++;
                } else {
                    transfersFailed++;
                }
            }

            if (type.equals("ПОПОЛНЕНИЕ")) {
                deposits++;
            }

            if (type.equals("СНЯТИЕ")) {
                withdrawals++;
            }
        }

        System.out.println("\n===== СТАТИСТИКА БАНКА =====");

        System.out.println("Успешные переводы: "
                + transfersSuccess);

        System.out.println("Отклонённые переводы: "
                + transfersFailed);

        System.out.println("Пополнения: " + deposits);

        System.out.println("Снятия: " + withdrawals);

        System.out.println("Всего операций: "
                + transactions.size());

        System.out.println("============================");
    }
    public synchronized void loadFromFile(String fileName)
            throws IOException {

        Path path = Path.of(fileName);

        if (!Files.exists(path)) {
            return;
        }

        List<String> lines = Files.readAllLines(path);

        for (String line : lines) {
            if (line.split(";", -1).length == 6) {
                try {
                    transactions.add(Transaction.fromString(line));
                } catch (RuntimeException e) {
                    throw new IOException(
                            "Ошибка чтения транзакции: " + line, e
                    );
                }
            }
        }

        System.out.println(
                "Загружено транзакций: " + transactions.size()
        );
    }
    public synchronized void printAccountHistory(int accountId) {
        System.out.println("\n===== ИСТОРИЯ СЧЁТА №"
                + accountId + " =====");

        int count = 0;

        for (Transaction transaction : transactions) {
            if (transaction.getFromAccount() == accountId
                    || transaction.getToAccount() == accountId) {

                System.out.println(transaction);
                count++;
            }
        }

        if (count == 0) {
            System.out.println("Операций по этому счёту нет.");
        }

        System.out.println("Всего операций: " + count);
        System.out.println("==============================");
    }
    public synchronized void exportReport(String fileName)
            throws IOException {

        int successful = 0;
        int failed = 0;
        int deposits = 0;
        int withdrawals = 0;
        int transfers = 0;

        for (Transaction transaction : transactions) {

            if (transaction.getStatus().equals("УСПЕШНО")) {
                successful++;
            } else {
                failed++;
            }

            switch (transaction.getType()) {
                case "ПОПОЛНЕНИЕ" -> deposits++;
                case "СНЯТИЕ" -> withdrawals++;
                case "ПЕРЕВОД" -> transfers++;
            }
        }

        List<String> report = new ArrayList<>();

        report.add("========== ОТЧЁТ БАНКА ==========");
        report.add("Всего операций: " + transactions.size());
        report.add("Успешные операции: " + successful);
        report.add("Отклонённые операции: " + failed);
        report.add("Пополнения: " + deposits);
        report.add("Снятия: " + withdrawals);
        report.add("Переводы: " + transfers);
        report.add("=================================");

        Files.write(
                Path.of(fileName),
                report,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );

        System.out.println("Отчёт сохранён: " + fileName);
    }
}