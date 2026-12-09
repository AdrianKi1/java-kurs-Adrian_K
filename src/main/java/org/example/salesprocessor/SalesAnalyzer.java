package org.example.salesprocessor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import com.fasterxml.jackson.databind.ObjectMapper;

public class SalesAnalyzer {

    public BigDecimal totalRevenue(List<Sale> sales) {
        return sales.stream()
                .map(Sale::revenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<Sale> topByRevenue(List<Sale> sales, int limit) {
        return sales.stream()
                .sorted((s1, s2) -> s2.revenue().compareTo(s1.revenue()))
                .limit(limit)
                .toList();
    }

    public Map<String, BigDecimal> revenueByCategory(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(Sale::category,
                        Collectors.mapping(Sale::revenue,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))))
                .entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a,
                        LinkedHashMap::new));
    }

    public Map<String, BigDecimal> averagePriceByCategory(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(Sale::category,
                        Collectors.collectingAndThen(Collectors.toList(), categorySales -> {
                            BigDecimal sum = categorySales.stream()
                                    .map(Sale::unitPrice)
                                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                            return  sum.divide(BigDecimal.valueOf(categorySales.size()), 2, RoundingMode.HALF_UP);})));
    }

    public Optional<LocalDate> bestSellingDay(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(Sale::date,
                        Collectors.mapping(Sale::revenue,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }

    public List<CategorySummary> categorySummaries(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(Sale::category))
                .entrySet().stream()
                .map(entry -> {
                    String category = entry.getKey();
                    List<Sale> categorySales = entry.getValue();
                    long itemCount = categorySales.stream().mapToLong(Sale::quantity).sum();
                    BigDecimal revenue = categorySales.stream()
                            .map(Sale::revenue)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal averagePrice = categorySales.stream()
                            .map(Sale::unitPrice)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .divide(BigDecimal.valueOf(categorySales.size()), 2, RoundingMode.HALF_UP);

                    return new CategorySummary(category, itemCount, revenue, averagePrice);})
                .sorted((a, b) -> b.revenue().compareTo(a.revenue())).toList();
    }
}
