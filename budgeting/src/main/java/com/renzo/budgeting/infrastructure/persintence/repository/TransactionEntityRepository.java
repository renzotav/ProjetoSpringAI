package com.renzo.budgeting.infrastructure.persintence.repository;

import com.renzo.budgeting.domain.Category;
import com.renzo.budgeting.infrastructure.persintence.entity.TransactionEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface TransactionEntityRepository extends CrudRepository<TransactionEntity, UUID> {

    List<TransactionEntity> findAllByCategory(Category category);

}
