package org.sportsclub.dam.sports_club_manager.application.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PlayerRequest(
        @NotBlank String name,
        @NotNull LocalDate birthDate,
        @NotBlank String position,
        Integer jerseyNumber) {
}
