import service.contract.AirlineService;
import service.impl.American;
import service.impl.Azul;
import service.impl.Delta;
import service.impl.Gol;
import service.impl.Latam;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class PriceAggregator {

    private static final long SLA_MS = 1500;

    record Quote(String airline, BigDecimal amount) {
    }

    public static void main(String[] args) {
        List<AirlineService> airlines = List.of(new Gol(), new Latam(), new Azul(), new American(), new Delta());

        long start = System.nanoTime();
        try (ExecutorService executor = Executors.newFixedThreadPool(airlines.size())) {
            List<CompletableFuture<Optional<Quote>>> futures = airlines.stream()
                    .map(airline -> query(airline, executor))
                    .toList();

            List<Quote> quotes = futures.stream()
                    .map(CompletableFuture::join)
                    .flatMap(Optional::stream)
                    .sorted(Comparator.comparing(Quote::amount))
                    .toList();

            long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            System.out.println("Offers (lowest to highest):");
            quotes.forEach(quote -> System.out.println("  " + quote.airline() + " -> R$ " + quote.amount()));
            System.out.println("Total time: " + elapsedMs + " ms");

            executor.shutdownNow();
        }
    }

    private static CompletableFuture<Optional<Quote>> query(AirlineService airline, Executor executor) {
        return CompletableFuture.supplyAsync(() -> new Quote(airline.getName(), airline.getAmount()), executor)
                .orTimeout(SLA_MS, TimeUnit.MILLISECONDS)
                .handle((quote, error) -> {
                    if (error == null) {
                        return Optional.of(quote);
                    }
                    Throwable cause = error instanceof CompletionException ? error.getCause() : error;
                    if (cause instanceof TimeoutException) {
                        System.out.println("[TIMEOUT] " + airline.getName() + " exceeded " + SLA_MS + " ms");
                    } else {
                        System.out.println("[FAILURE] " + airline.getName() + ": " + cause.getMessage());
                    }
                    return Optional.empty();
                });
    }
}
