package org.example.salesprocessor;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Sale(LocalDate date, int productId, String productName, String category,
                   int quantity, BigDecimal unitPrice) {
    public BigDecimal revenue() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
