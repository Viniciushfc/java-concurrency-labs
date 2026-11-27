package model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public class AccountBankNoThreadSafe {

    private UUID id;
    private BigDecimal balance;

    public AccountBankNoThreadSafe(UUID id, BigDecimal balance) {
        this.id = Objects.requireNonNull(id, "The account id cannot be null");
        this.balance = Objects.requireNonNull(balance, "The account balance cannot be null");
    }

    public void transfer(AccountBankNoThreadSafe destiniAccountBankNoThreadSafe, BigDecimal amount) {
        Objects.requireNonNull(destiniAccountBankNoThreadSafe.getId(), "The destini accountBank id cannot be null");
        Objects.requireNonNull(destiniAccountBankNoThreadSafe.getBalance(), "The destini accountBank balance cannot be null");
        Objects.requireNonNull(amount, "The amount cannot be null");

        boolean temSaldoSuficiente = this.balance.compareTo(amount) >= 0;

        if (!temSaldoSuficiente) {
            throw new IllegalArgumentException("Balance origin account insufficient for transfer");
        }

        this.balance = this.balance.subtract(amount);
        destiniAccountBankNoThreadSafe.setBalance(destiniAccountBankNoThreadSafe.getBalance().add(amount));
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
