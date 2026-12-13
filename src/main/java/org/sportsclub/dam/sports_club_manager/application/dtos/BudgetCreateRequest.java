package org.sportsclub.dam.sports_club_manager.application.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record BudgetCreateRequest(
        @Positive int startYear,
        @Positive int endYear,
        @NotNull @Positive BigDecimal totalAmount) {
}
