package com.renzo.budgeting.application;

import com.renzo.budgeting.application.input.PersistTransactionInput;
import com.renzo.budgeting.application.output.TransactionOutput;
import com.renzo.budgeting.domain.Category;
import com.renzo.budgeting.domain.Transaction;
import com.renzo.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

@Service
public class PersistTransactionUseCase {

    private final TransactionRepository transactionRepository;

    public PersistTransactionUseCase(TransactionRepository transactionRepository){
        this.transactionRepository = transactionRepository;
    }
    @Tool(name = "persist-transaction", description = "Persiste uma nova transação financeira")
    public TransactionOutput execute(PersistTransactionInput input){
        var transaction = transactionRepository.save(new Transaction(input.description(), input.amount(), input.category()));

        return TransactionOutput.from(transaction);
    }
}
