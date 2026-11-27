package model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class AccountBankThreadSafe {

    // final: the lock order depends on the id, so the id must never change.
    private final UUID id;
    private BigDecimal balance;
    private final Lock lock = new ReentrantLock();

    public AccountBankThreadSafe(UUID id, BigDecimal balance) {
        this.id = Objects.requireNonNull(id, "The account id cannot be null");
        this.balance = Objects.requireNonNull(balance, "The account balance cannot be null");
    }

    public void transfer(AccountBankThreadSafe destiniAccountBankThreadSafe, BigDecimal amount) {
        Objects.requireNonNull(destiniAccountBankThreadSafe.getId(), "The destini accountBank id cannot be null");
        Objects.requireNonNull(destiniAccountBankThreadSafe.getBalance(), "The destini accountBank balance cannot be null");
        Objects.requireNonNull(amount, "The amount cannot be null");

        AccountBankThreadSafe firstLock = this.id.compareTo(destiniAccountBankThreadSafe.id) < 0 ? this : destiniAccountBankThreadSafe;
        AccountBankThreadSafe secondLock = this.id.compareTo(destiniAccountBankThreadSafe.id) < 0 ? destiniAccountBankThreadSafe : this;

        firstLock.lock.lock();
        try {
            secondLock.lock.lock();
            try {
                boolean temSaldoSuficiente = this.balance.compareTo(amount) >= 0;

                if (!temSaldoSuficiente) {
                    throw new IllegalArgumentException("Balance origin account insufficient for transfer");
                }

                this.balance = this.balance.subtract(amount);
                destiniAccountBankThreadSafe.setBalance(destiniAccountBankThreadSafe.getBalance().add(amount));
            } finally {
                secondLock.lock.unlock();
            }
        } finally {
            firstLock.lock.unlock();
        }
    }

    public UUID getId() {
        return id;
    }

    public BigDecimal getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    // private: only transfer() changes the balance, and it always holds both locks.
    private void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
