package utils;

import model.AccountBankNoThreadSafe;
import model.AccountBankThreadSafe;

import java.math.BigDecimal;
import java.util.*;

public class RandomTransfers {

    public static void randomTransfersNoThreadSafe(Set<AccountBankNoThreadSafe> accounts) {
        if (accounts == null || accounts.size() < 2) {
            throw new IllegalArgumentException("list < 2");

        }
        List<AccountBankNoThreadSafe> accountsWithBalance = accounts.stream()
                .filter(acc -> acc.getBalance().compareTo(BigDecimal.ZERO) > 0)
                .toList();

        if (accountsWithBalance.isEmpty()) {
            throw new IllegalArgumentException("accounts insufficient balances.");
        }

        Random random = new Random();
        AccountBankNoThreadSafe origin = accountsWithBalance.get(random.nextInt(accountsWithBalance.size()));

        List<AccountBankNoThreadSafe> possibleDestinations = accounts.stream()
                .filter(acc -> !acc.equals(origin))
                .toList();

        AccountBankNoThreadSafe destination = possibleDestinations.get(random.nextInt(possibleDestinations.size()));

        origin.transfer(destination, BigDecimal.valueOf(1000));
    }

    public static void randomTransfersThreadSafe(Set<AccountBankThreadSafe> accounts) {
        if (accounts == null || accounts.size() < 2) {
            throw new IllegalArgumentException("list < 2");

        }
        List<AccountBankThreadSafe> accountsWithBalance = accounts.stream()
                .filter(acc -> acc.getBalance().compareTo(BigDecimal.ZERO) > 0)
                .toList();

        if (accountsWithBalance.isEmpty()) {
            throw new IllegalArgumentException("accounts insufficient balances.");
        }

        Random random = new Random();
        AccountBankThreadSafe origin = accountsWithBalance.get(random.nextInt(accountsWithBalance.size()));

        List<AccountBankThreadSafe> possibleDestinations = accounts.stream()
                .filter(acc -> !acc.equals(origin))
                .toList();

        AccountBankThreadSafe destination = possibleDestinations.get(random.nextInt(possibleDestinations.size()));

        origin.transfer(destination, BigDecimal.valueOf(1000));
    }

    public static Set<AccountBankNoThreadSafe> generatedAccountsNoThreadSafe() {
        Set<AccountBankNoThreadSafe> accounts = new HashSet<>();
        for (int i = 1; i <= 10; i++) {
            AccountBankNoThreadSafe accountBankNoThreadSafe = new AccountBankNoThreadSafe(UUID.randomUUID(), new BigDecimal(1000));

            accounts.add(accountBankNoThreadSafe);
        }

        return accounts;
    }

    public static Set<AccountBankThreadSafe> generatedAccountsThreadSafe() {
        Set<AccountBankThreadSafe> accounts = new HashSet<>();
        for (int i = 1; i <= 10; i++) {
            AccountBankThreadSafe accountBankThreadSafe = new AccountBankThreadSafe(UUID.randomUUID(), new BigDecimal(1000));

            accounts.add(accountBankThreadSafe);
        }

        return accounts;
    }
}
