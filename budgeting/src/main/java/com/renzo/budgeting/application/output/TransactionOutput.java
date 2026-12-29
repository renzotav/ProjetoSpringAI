package com.renzo.budgeting.application.output;

import com.renzo.budgeting.domain.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionOutput(String id, String description, String category, double value, LocalDateTime createdAt) {
    public static TransactionOutput from(Transaction transaction) {
        return new TransactionOutput(
                transaction.getId().uuid().toString(),
                transaction.getDescription(),
                transaction.getCategory().name(),
                BigDecimal.valueOf(transaction.getAmount(), 2).doubleValue(),
                transaction.getCreatedAt());
    }
}
