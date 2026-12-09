package org.example.salesprocessor;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class SalesLoader {

    private int loadedCount;
    private int skippedCount;

    public List<Sale> load(Path file) throws IOException {
        List<Sale> sales = new ArrayList<>();

        loadedCount = 0;
        skippedCount = 0;

        try (Stream<String> lines = Files.lines(file)) {
            Iterator<String> iterator = lines.iterator();

            if (iterator.hasNext()) {
                iterator.next();
            }

            int lineNumber = 1;

            while (iterator.hasNext()) {
                String line = iterator.next();
                lineNumber++;

                Optional<Sale> sale = parseLine(line, lineNumber);

                if (sale.isPresent()) {
                    sales.add(sale.get());
                    loadedCount++;
                } else {
                    skippedCount++;
                }
            }
        }

        return List.copyOf(sales);
    }

    private Optional<Sale> parseLine(String line, int lineNumber) {

        if (line.isBlank()) {
            return invalidLine(lineNumber, "Pusta linia");
        }

        String[] fields = line.split(",", -1);

        if (fields.length != 6) {
            return invalidLine(lineNumber, "Nieprawidłowa liczba pól");
        }

        LocalDate date;

        try {
            date = LocalDate.parse(fields[0].trim());
        } catch (DateTimeParseException e) {
            return invalidLine(lineNumber, "Nieprawidłowa data");
        }

        int productId;

        try {
            productId = Integer.parseInt(fields[1].trim());
        } catch (NumberFormatException e) {
            return invalidLine(lineNumber, "Nieprawidłowe product_id");
        }

        int quantity;

        try {
            quantity = Integer.parseInt(fields[4].trim());
        } catch (NumberFormatException e) {
            return invalidLine(lineNumber, "Nieprawidłowe quantity");
        }

        BigDecimal unitPrice;

        try {
            unitPrice = new BigDecimal(fields[5].trim());
        } catch (NumberFormatException e) {
            return invalidLine(lineNumber, "Nieprawidłowe unit_price");
        }

        return Optional.of(new Sale(date, productId, fields[2].trim(), fields[3].trim(), quantity, unitPrice));
    }

    private Optional<Sale> invalidLine(int lineNumber, String reason) {
        System.err.printf("Wiersz %d: %s%n", lineNumber, reason);
        return Optional.empty();
    }

    public int getLoadedCount() {
        return loadedCount;
    }

    public int getSkippedCount() {
        return skippedCount;
    }
}