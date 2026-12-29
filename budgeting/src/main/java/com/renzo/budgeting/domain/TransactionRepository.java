package com.renzo.budgeting.domain;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository {
    Transaction save(Transaction transaction);
    List<Transaction> findAllByCategory(Category category);
    long sumAmountByCategoryAndPeriod(Category category, LocalDateTime start, LocalDateTime end);

}
