package org.sportsclub.dam.sports_club_manager.application.dtos;

import org.sportsclub.dam.sports_club_manager.domain.user.UserRole;

import java.util.UUID;

public record UserView(UUID id, String username, UserRole role, UUID playerId) { }
