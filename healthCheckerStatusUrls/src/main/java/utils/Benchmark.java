package utils;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

public class Benchmark {

    @FunctionalInterface
    public interface Task {
        void run() throws Exception;
    }

    public static long measure(String label, Task task) throws Exception {
        Instant start = Instant.now();
        task.run();
        long ms = Duration.between(start, Instant.now()).toMillis();
        System.out.println(label + ": " + ms + "ms");
        return ms;
    }

    public static void compare(Map<String, Long> results) {
        long base = results.values().iterator().next();
        System.out.println("=== Comparativo ===");
        results.forEach((label, ms) ->
                System.out.printf("%-12s %8dms  %.2fx%n", label, ms, (double) base / ms));
    }
}
