import model.Transaction;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

import static mapper.TransactionMapper.mapperLineCsvByTransaction;

public class Main {

    private static final List<String> END_CSV_POISON_PILL = List.of();

    public static void main(String[] args) throws Exception {
        long inicio = System.nanoTime();
        AtomicLong invalidas = new AtomicLong();
        int numConsumer = 4;
        int lotSize = 1000;

        BlockingQueue<List<String>> queueLot = new ArrayBlockingQueue<>(1);

        ExecutorService producer = Executors.newFixedThreadPool(1);
        ExecutorService consumers = Executors.newFixedThreadPool(numConsumer);

        List<Future<BigDecimal>> tarefas = new ArrayList<>();
        for (int i = 0; i < numConsumer; i++) {
            tarefas.add(consumers.submit(() -> {
                BigDecimal soma = BigDecimal.ZERO;
                while (true) {
                    List<String> lote = queueLot.take();
                    if (lote == END_CSV_POISON_PILL) {
                        return soma;
                    }
                    for (String linha : lote) {
                        try {
                            Transaction t = mapperLineCsvByTransaction(linha);
                            soma = soma.add(t.amount());
                        } catch (IllegalArgumentException e) {
                            invalidas.incrementAndGet();
                        }
                    }
                }
            }));
        }

        Future<Long> tarefaProducer = producer.submit(() -> {
            long linhasLidas = 0;

            InputStream is = Main.class.getClassLoader().getResourceAsStream("transactions.csv");
            if (is == null) {
                throw new FileNotFoundException("Arquivo não encontrado em resources");
            }

            try (Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8);
                 BufferedReader br = new BufferedReader(reader)) {

                List<String> loteAtual = new ArrayList<>(lotSize);
                String linha;
                br.readLine();

                while ((linha = br.readLine()) != null) {
                    linhasLidas++;
                    loteAtual.add(linha);
                    if (loteAtual.size() == lotSize) {
                        queueLot.put(loteAtual);
                        loteAtual = new ArrayList<>(lotSize);
                    }
                }
                if (!loteAtual.isEmpty()) {
                    queueLot.put(loteAtual);
                }
            } finally {
                for (int i = 0; i < numConsumer; i++) {
                    queueLot.put(END_CSV_POISON_PILL);
                }
            }

            return linhasLidas;
        });

        long totalLines = tarefaProducer.get();

        BigDecimal somaTotal = BigDecimal.ZERO;
        for (Future<BigDecimal> f : tarefas) {
            somaTotal = somaTotal.add(f.get());
        }

        producer.shutdown();
        consumers.shutdown();

        long tempoMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - inicio);
        System.out.println("Total de linhas processadas: " + totalLines);
        System.out.println("Transações inválidas ignoradas: " + invalidas.get());
        System.out.println("Soma financeira total: " + somaTotal);
        System.out.println("Tempo gasto: " + tempoMs + " ms");
    }
}