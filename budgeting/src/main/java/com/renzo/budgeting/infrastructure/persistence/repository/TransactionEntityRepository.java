package com.renzo.budgeting.infrastructure.persistence.repository;

import com.renzo.budgeting.domain.Category;
import com.renzo.budgeting.infrastructure.persistence.entity.TransactionEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface TransactionEntityRepository extends CrudRepository<TransactionEntity, UUID> {

    List<TransactionEntity> findAllByCategory(Category category);

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0)
            FROM TransactionEntity t
            WHERE (:category IS NULL OR t.category = :category)
              AND t.createdAt BETWEEN :start AND :end
            """)

    long sumAmountByCategoryAndPeriod(
            @Param("category") Category category,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

}
