package mapper;

import model.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class TransactionMapper {

    public static List<Transaction> mapperLinesCsvByTransaction(List<String> lines) {
        return lines.stream()
                .map(TransactionMapper::mapperLineCsvByTransaction)
                .toList();
    }

    public static Transaction mapperLineCsvByTransaction(String line) {
        String[] columns = line.split(",");
        if (columns.length != 5) {
            throw new IllegalArgumentException("Invalid CSV line: " + line);
        }
        return new Transaction(
                UUID.fromString(columns[0]),
                UUID.fromString(columns[1]),
                UUID.fromString(columns[2]),
                new BigDecimal(columns[3]),
                columns[4]);
    }
}
