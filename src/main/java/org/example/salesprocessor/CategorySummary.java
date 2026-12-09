package org.example.salesprocessor;

import java.math.BigDecimal;

public record CategorySummary(String category, long itemCount, BigDecimal revenue, BigDecimal averagePrice) {

}
