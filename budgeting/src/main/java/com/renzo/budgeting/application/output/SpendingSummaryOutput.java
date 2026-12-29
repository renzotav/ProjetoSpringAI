package com.renzo.budgeting.application.output;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SpendingSummaryOutput(String category, double totalValue, LocalDate startDate, LocalDate endDate) {

    public static SpendingSummaryOutput of(String category, long totalInCents, LocalDate start, LocalDate end) {
        return new SpendingSummaryOutput(
                category,
                BigDecimal.valueOf(totalInCents, 2).doubleValue(),
                start,
                end
        );
    }
}
