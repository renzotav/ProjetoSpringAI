package com.renzo.budgeting.application;

import com.renzo.budgeting.application.output.SpendingSummaryOutput;
import com.renzo.budgeting.domain.Category;
import com.renzo.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class GetSpendingSummaryUseCase {

    private final TransactionRepository transactionRepository;

    public GetSpendingSummaryUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "get-spending-summary",
            description = "Calcula o valor total gasto em reais em um período," +
                    " podendo filtrar por categoria ou somar todas")
    public SpendingSummaryOutput execute(
            @ToolParam(description = "Categoria do gasto (opcional; deixe nulo para somar todas)", required = false) Category category,
            @ToolParam(description = "Data inicial no formato YYYY-MM-DD (opcional; padrão é o primeiro dia do mês atual)", required = false) LocalDate startDate,
            @ToolParam(description = "Data final no formato YYYY-MM-DD (opcional; padrão é hoje)", required = false) LocalDate endDate
    ) {
        LocalDate start = (startDate != null) ? startDate : LocalDate.now().withDayOfMonth(1);
        LocalDate end = (endDate != null) ? endDate : LocalDate.now();

        long totalInCents = transactionRepository.sumAmountByCategoryAndPeriod(
                category,
                start.atStartOfDay(),
                end.atTime(LocalTime.MAX)
        );

        String categoryLabel = (category != null) ? category.name() : "ALL";
        return SpendingSummaryOutput.of(categoryLabel, totalInCents, start, end);
    }
}