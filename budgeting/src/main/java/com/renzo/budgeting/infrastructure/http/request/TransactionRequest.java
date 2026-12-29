package com.renzo.budgeting.infrastructure.http.request;

import com.renzo.budgeting.application.input.PersistTransactionInput;
import com.renzo.budgeting.domain.Category;

public record TransactionRequest(String description, Category category, long amount) {
    public PersistTransactionInput toInput() {
        return new PersistTransactionInput(description, amount, category);
    }
}
