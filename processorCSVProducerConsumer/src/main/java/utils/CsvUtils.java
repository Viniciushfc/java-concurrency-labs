package utils;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CsvUtils {

    public static void gerarCsvTransacoes() {
        List<String[]> dataLines = new ArrayList<>();
        dataLines.add(new String[]
                {"ID_TRANSACAO", "CONTA_ORIGEM", "CONTA_DESTINO", "VALOR", "STATUS"});

        Map<Integer, String> status = new HashMap<>();
        status.put(0, "PAGO");
        status.put(1, "PENDENTE_PAGAMENTO");

        Random random = new Random();
        for (int i = 0; i < 500000; i++) {
            dataLines.add(new String[]
                    {String.valueOf(UUID.randomUUID()), String.valueOf(UUID.randomUUID()), String.valueOf(UUID.randomUUID()), String.valueOf(random.nextInt(60000)), status.get(random.nextInt(status.size()))});
        }

        Path outputPath = Path.of("processorCSVProducerConsumer", "src", "main", "resources", "transactions.csv");

        try {
            Files.createDirectories(outputPath.getParent());
            File csvOutputFile = outputPath.toFile();

            try (PrintWriter pw = new PrintWriter(csvOutputFile, StandardCharsets.UTF_8)) {
                dataLines.stream()
                        .map(CsvUtils::convertToCSV)
                        .forEach(pw::println);
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public static String convertToCSV(String[] data) {
        return Stream.of(data)
                .map(CsvUtils::escapeSpecialCharacters)
                .collect(Collectors.joining(","));
    }

    public static String escapeSpecialCharacters(String data) {
        if (data == null) {
            throw new IllegalArgumentException("Input data cannot be null");
        }
        String escapedData = data.replaceAll("\\R", " ");
        if (escapedData.contains(",") || escapedData.contains("\"") || escapedData.contains("'")) {
            escapedData = escapedData.replace("\"", "\"\"");
            escapedData = "\"" + escapedData + "\"";
        }
        return escapedData;
    }
}
