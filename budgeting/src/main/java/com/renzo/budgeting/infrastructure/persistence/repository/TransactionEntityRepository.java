package com.renzo.budgeting.infrastructure.persistence.repository;

import com.renzo.budgeting.domain.Category;
import com.renzo.budgeting.infrastructure.persistence.entity.TransactionEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface TransactionEntityRepository extends CrudRepository<TransactionEntity, UUID> {

    List<TransactionEntity> findAllByCategory(Category category);

}
