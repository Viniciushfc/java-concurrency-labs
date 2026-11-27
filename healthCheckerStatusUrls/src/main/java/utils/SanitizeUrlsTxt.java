package utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class SanitizeUrlsTxt {

    static List<String> sanitizeUrlsTxt() {
        try (InputStream inputStream = SanitizeUrlsTxt.class.getResourceAsStream("urls.txt")) {
            return new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))
                    .lines()
                    .map(line -> line.replace(",", "").trim())
                    .filter(line -> !line.isEmpty())
                    .toList();

        } catch (IOException e) {
            throw new RuntimeException("Failed to sanitize URLs", e);
        }
    }
}
