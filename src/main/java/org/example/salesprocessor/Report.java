package org.example.salesprocessor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record Report(LocalDate generatedAt, int rowsRead, int rowsSkipped, BigDecimal totalRevenue,
                     List<Sale> topProducts, List<CategorySummary> categories) {
}
