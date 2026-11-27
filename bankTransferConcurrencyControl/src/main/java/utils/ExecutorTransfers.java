package utils;

import model.AccountBankNoThreadSafe;
import model.AccountBankThreadSafe;

import java.math.BigDecimal;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class ExecutorTransfers {

    public static void executorNotThreadSafe() {
        Set<AccountBankNoThreadSafe> accounts = RandomTransfers.generatedAccountsNoThreadSafe();

        BigDecimal sum = BigDecimal.valueOf(0);
        for (AccountBankNoThreadSafe accountBankNoThreadSafe : accounts) {
            sum = sum.add(accountBankNoThreadSafe.getBalance());
        }
        System.out.println("=== No Thread Safe ===");
        System.out.printf("%-36s %10s%n", "Total before:", sum);

        AtomicInteger succeeded = new AtomicInteger();
        AtomicInteger failed = new AtomicInteger();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 2000; i++) {
                executor.submit(() -> {
                    try {
                        RandomTransfers.randomTransfersNoThreadSafe(accounts);
                        succeeded.incrementAndGet();
                    } catch (RuntimeException e) {
                        failed.incrementAndGet();
                    }
                });
            }
        }
        System.out.printf("%-36s %10d%n", "Transfers succeeded:", succeeded.get());
        System.out.printf("%-36s %10d%n", "Transfers failed:", failed.get());
        System.out.printf("%n%-36s %10s%n", "Account", "Balance");

        sum = BigDecimal.ZERO;
        for (AccountBankNoThreadSafe accountBankNoThreadSafe : accounts) {
            System.out.printf("%-36s %10s%n", accountBankNoThreadSafe.getId(), accountBankNoThreadSafe.getBalance());

            sum = sum.add(accountBankNoThreadSafe.getBalance());
        }
        System.out.println();
        System.out.printf("%-36s %10s%n", "Total after:", sum);
    }

    public static void executorThreadSafe() {
        Set<AccountBankThreadSafe> accounts = RandomTransfers.generatedAccountsThreadSafe();

        BigDecimal sum = BigDecimal.valueOf(0);
        for (AccountBankThreadSafe accountBankThreadSafe : accounts) {
            sum = sum.add(accountBankThreadSafe.getBalance());
        }
        System.out.println("=== Thread Safe ===");
        System.out.printf("%-36s %10s%n", "Total before:", sum);

        AtomicInteger succeeded = new AtomicInteger();
        AtomicInteger failed = new AtomicInteger();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 2000; i++) {
                executor.submit(() -> {
                    try {
                        RandomTransfers.randomTransfersThreadSafe(accounts);
                        succeeded.incrementAndGet();
                    } catch (RuntimeException e) {
                        failed.incrementAndGet();
                    }
                });
            }
        }
        System.out.printf("%-36s %10d%n", "Transfers succeeded:", succeeded.get());
        System.out.printf("%-36s %10d%n", "Transfers failed:", failed.get());
        System.out.printf("%n%-36s %10s%n", "Account", "Balance");

        sum = BigDecimal.ZERO;
        for (AccountBankThreadSafe accountBankNoThreadSafe : accounts) {
            System.out.printf("%-36s %10s%n", accountBankNoThreadSafe.getId(), accountBankNoThreadSafe.getBalance());

            sum = sum.add(accountBankNoThreadSafe.getBalance());
        }
        System.out.println();
        System.out.printf("%-36s %10s%n", "Total after:", sum);
    }
}
