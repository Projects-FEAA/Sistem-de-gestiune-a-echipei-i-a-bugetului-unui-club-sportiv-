package org.sportsclub.dam.sports_club_manager.application.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;

import java.util.UUID;

public record UserRequest(
        @NotBlank String username,
        String password,
        @NotNull UserRole role,
        UUID playerId) {
}
