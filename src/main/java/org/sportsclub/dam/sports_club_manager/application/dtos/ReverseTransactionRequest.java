package org.sportsclub.dam.sports_club_manager.application.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record ReverseTransactionRequest(
        @Positive int startYear,
        @Positive int endYear,
        @NotNull UUID transactionId) {
}
