package org.example.salesprocessor;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public class ReportExporter {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules()
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .setSerializationInclusion(JsonInclude.Include.NON_NULL);

    public void exportJson(Report report, Path file) throws IOException {
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), report);
    }

    public void exportCsv(List<CategorySummary> summaries, Path file) throws IOException {
        String csv = summaries.stream()
                .map(summary -> summary.category() + "," + summary.itemCount() + "," +
                        summary.revenue() + "," + summary.averagePrice())
                .collect(Collectors.joining("\n", "category,item_count,revenue,average_price\n",""));

        Files.writeString(file, csv);
    }

    public Report loadReport(Path file) throws IOException {
        return objectMapper.readValue(file.toFile(), Report.class);
    }

    public List<Sale> readFromApiResponse(Path file) throws IOException {
        JsonNode root = objectMapper.readTree(file.toFile());

        if (!"ok".equals(root.path("status").asText())) {
            throw new IOException(("Nieprawidłowy status odpowiedzi API"));
        }

        JsonNode salesNode = root.path("data").path("sales");

        return objectMapper.readerForListOf(Sale.class).readValue(salesNode);
    }
}
