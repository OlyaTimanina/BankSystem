package bank;

public class Account {
    private final int id;
    private long balance;

    public Account(int id, long initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException(
                    "Начальный баланс не может быть отрицательным"
            );
        }

        this.id = id;
        this.balance = initialBalance;
    }

    public int getId() {
        return id;
    }

    public synchronized long getBalance() {
        return balance;
    }

    public synchronized void deposit(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Сумма должна быть положительной"
            );
        }

        balance = Math.addExact(balance, amount);
    }

    public synchronized boolean withdraw(long amount) {
        if (amount <= 0 || balance < amount) {
            return false;
        }

        balance -= amount;
        return true;
    }
    @Override
    public String toString() {
        return "Счёт №" + id +
                " | Баланс: " + getBalance();
    }
}