package org.sportsclub.dam.sports_club_manager.application.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PlayerExpenseTransactionRequest(
        @Positive int startYear,
        @Positive int endYear,
        @NotNull UUID playerId,
        @NotNull @Positive BigDecimal amount,
        @NotNull LocalDate date,
        String description) {
}
