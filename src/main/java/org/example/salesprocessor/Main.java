package org.example.salesprocessor;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) throws IOException {

        List<String> lines = new ArrayList<>();

        lines.add("date,product_id,product_name,category,quantity,unit_price");

        String[] dates = {"2026-01-10", "2026-01-11", "2026-01-12"};
        String[] categories = {"ELEKTRONIKA", "AKCESORIA", "SPOŻYWCZE", "DOM", "SPORT"};
        String[] products = {"Laptop", "Mysz", "Chleb", "Kubek", "Piłka"};
        String[] prices = {"3500.00", "100.00", "8.00", "25.00", "60.00"};

        for (int i = 0; i < 30; i++) {
            int index = i % 5;

            lines.add(dates[i % 3] + "," + (100 + i) + "," + products[index] + "," + categories[index] + "," +
                    ((i % 5) + 1) + "," + prices[index]);

            if (i == 7) {
                lines.add("2026-01-10,999,Laptop");
            }

            if (i == 14) {
                lines.add("2026-01-10,998,Mysz,AKCESORIA,dużo,100.00");
            }

            if (i == 20) {
                lines.add("niepoprawna-data,997,Chleb,SPOŻYWCZE,2,8.00");
            }

            if (i == 25) {
                lines.add("");
            }
        }

        Path file = Path.of("sales.csv");
        Files.write(file, lines);
        System.out.println("Utworzono plik sales.csv");

        SalesLoader loader = new SalesLoader();
        List<Sale> sales = loader.load(file);

        System.out.println("Poprawnie wczytane: " + loader.getLoadedCount());
        System.out.println("Pominięte wiersze: " + loader.getSkippedCount());

        SalesAnalyzer analyzer = new SalesAnalyzer();
        ReportExporter exporter = new ReportExporter();

        BigDecimal totalRevenue = analyzer.totalRevenue(sales);

        System.out.println("Całkowity przychód: " + totalRevenue);

        List<Sale> topProducts = analyzer.topByRevenue(sales, 5);
        System.out.println("Top 5 produktów:");
        topProducts.forEach(System.out::println);

        var revenueByCategory = analyzer.revenueByCategory(sales);

        System.out.println("Przychód według kategorii:");
        revenueByCategory.forEach((category, revenue) -> System.out.println(category + ": " + revenue));

        var averagePriceByCategory = analyzer.averagePriceByCategory(sales);

        System.out.println("Średnia cena według kategorii:");
        averagePriceByCategory.forEach((category, averagePrice) -> System.out.println(category + ": " +
                averagePrice));

        var bestSellingDay = analyzer.bestSellingDay(sales);

        System.out.println("Najlepszy dzień sprzedaży: " + bestSellingDay.orElse(null));

        var categorySummaries = analyzer.categorySummaries(sales);

        System.out.println("Podsumowania kategorii:");
        categorySummaries.forEach(System.out::println);

        Report report = new Report(LocalDate.now(), loader.getLoadedCount(), loader.getSkippedCount(), totalRevenue,
                topProducts, categorySummaries);

        Path jsonFile = Path.of("report.json");
        Path csvFile = Path.of("category-summary.csv");

        exporter.exportJson(report, jsonFile);
        exporter.exportCsv(categorySummaries, csvFile);

        System.out.println("Zapisano raport JSON i CSV.");

        Report loadedReport = exporter.loadReport(jsonFile);

        System.out.println("Przychód przed zapisem: " + totalRevenue);
        System.out.println("Przychód po odczycie: " + loadedReport.totalRevenue());

        System.out.println("Czy przychody są zgodne: " + (totalRevenue.
                compareTo(loadedReport.totalRevenue()) == 0));

        List<Sale> apiSales = exporter.readFromApiResponse(Path.of("api-response.json"));

        System.out.println("Liczba rekordów odczytanych z API: " + apiSales.size());
        apiSales.forEach(System.out::println);
    }
}
