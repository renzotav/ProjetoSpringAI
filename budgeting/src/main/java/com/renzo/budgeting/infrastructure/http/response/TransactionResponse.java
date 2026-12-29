package com.renzo.budgeting.infrastructure.http.response;

import com.renzo.budgeting.application.output.TransactionOutput;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(String id, String category, String description, double amount, LocalDateTime createdAt) {
    public static TransactionResponse from(TransactionOutput output) {
        return new TransactionResponse(output.id(), output.category(), output.description(), output.value(), output.createdAt());
    }
}
