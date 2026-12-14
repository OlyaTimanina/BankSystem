package bank;

import java.time.LocalDateTime;

public class Transaction {

    private final String type;
    private final int fromAccount;
    private final int toAccount;
    private final long amount;
    private final LocalDateTime time;
    private final String status;

    public Transaction(String type, int fromAccount,
                       int toAccount, long amount,
                       String status) {

        this.type = type;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.status = status;
        this.time = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return time + ";" +
                type + ";" +
                fromAccount + ";" +
                toAccount + ";" +
                amount + ";" +
                status;
    }
    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }
    public static Transaction fromString(String line) {
        String[] parts = line.split(";", -1);

        if (parts.length != 6) {
            throw new IllegalArgumentException(
                    "Неверный формат транзакции"
            );
        }

        return new Transaction(
                parts[1],
                Integer.parseInt(parts[2]),
                Integer.parseInt(parts[3]),
                Long.parseLong(parts[4]),
                parts[5],
                LocalDateTime.parse(parts[0])
        );
    }
    public Transaction(String type, int fromAccount,
                       int toAccount, long amount,
                       String status, LocalDateTime time) {
        this.type = type;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.status = status;
        this.time = time;
    }
    public int getFromAccount() {
        return fromAccount;
    }

    public int getToAccount() {
        return toAccount;
    }
}