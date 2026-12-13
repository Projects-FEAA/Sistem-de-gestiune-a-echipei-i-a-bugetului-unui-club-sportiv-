package org.sportsclub.dam.sports_club_manager.application.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.sportsclub.dam.sports_club_manager.domain.budget.ExpenseCategory;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseTransactionRequest(
        @Positive int startYear,
        @Positive int endYear,
        @NotNull ExpenseCategory category,
        @NotNull @Positive BigDecimal amount,
        @NotNull LocalDate date,
        String description) {
}
